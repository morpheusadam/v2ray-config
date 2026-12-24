using System.Text.Json.Nodes;

namespace ServiceLib.AutoMode;

public enum FragVariant { None, Frag, Noise }
public enum FailReason { TlsHandshakeFailure, ConnRefused, DeadAfterConnect, Other }

/// <summary>Remembers which anti-DPI variant (fragment / noise) rescued a server on a network; bounded rescue budget.</summary>
public sealed class FragmentTuner(IKv kv, Func<long>? clock = null)
{
    public const int MaxExtra = 2, MaxEntries = 60, RescueBudget = 6;
    public const long TtlMs = 24L * 3600 * 1000, RescueProbeMs = 3000;
    public static readonly FragVariant[] Extra = [FragVariant.Frag, FragVariant.Noise];
    private readonly Func<long> _now = clock ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());

    public static string ProfileKey(string server, int port, string sni, string security) =>
        $"{server}:{port}|{sni.ToLowerInvariant()}|{security.ToLowerInvariant()}";

    public static bool MayRescue(bool on, bool tcpReachable, int used, int budget = RescueBudget) => on && tcpReachable && used < budget;

    public static bool Rescuable(FailReason r) => r is FailReason.TlsHandshakeFailure or FailReason.ConnRefused or FailReason.DeadAfterConnect;

    public FragVariant? Winner(string net, string pk)
    {
        var raw = kv.Get($"f|{net}|{pk}");
        if (raw == null) return null;
        var p = raw.Split('|');
        if (p.Length != 2 || !long.TryParse(p[1], out var at) || !Enum.TryParse<FragVariant>(p[0], true, out var v)) return null;
        var d = _now() - at;
        if (d > TtlMs || d < -60_000) return null;
        return v;
    }

    public void Remember(string net, string pk, FragVariant v)
    {
        if (net == "unknown") return;
        kv.Put($"f|{net}|{pk}", $"{v}|{_now()}");
        KvList.Touch(kv, "fidx", $"{net}|{pk}", MaxEntries, e => { var i = e.IndexOf('|'); if (i > 0) kv.Remove($"f|{e[..i]}|{e[(i + 1)..]}"); });
    }

    /// <summary>Injects a fragment (or noise) mask into the first TLS/Reality outbound; null when not applicable.</summary>
    public static string? ApplyVariant(string json, FragVariant v)
    {
        if (v == FragVariant.None) return json;
        JsonNode? root;
        try { root = JsonNode.Parse(json); } catch { return null; }
        var outs = root?["outbounds"] as JsonArray;
        var ob = outs?.FirstOrDefault(o =>
        {
            var sec = o?["streamSettings"]?["security"]?.GetValue<string>();
            return sec is "tls" or "reality";
        });
        if (ob == null) return null;
        var ss = ob["streamSettings"]!;
        if (ss["sockopt"]?["dialerProxy"] != null) return null;
        if (ss["finalmask"] is not JsonObject) ss["finalmask"] = new JsonObject();
        var fm = (JsonObject)ss["finalmask"]!;
        if (fm["tcp"] is not JsonArray) fm["tcp"] = new JsonArray();
        var tcp = (JsonArray)fm["tcp"]!;
        if (tcp.Count > 0 && tcp[0]?["type"]?.GetValue<string>() != "fragment") return null;
        var reality = ss["security"]!.GetValue<string>() == "reality";
        var (len, delay, pkt) = v == FragVariant.Frag ? ("10-30", "10-20", "tlshello") : ("1-5", "5-10", "tlshello");
        if (reality && pkt == "tlshello") pkt = "1-3";
        var mask = new JsonObject
        {
            ["type"] = "fragment",
            ["settings"] = new JsonObject { ["packets"] = pkt, ["length"] = len, ["delay"] = delay, ["maxSplit"] = "10" },
        };
        if (tcp.Count > 0) tcp.RemoveAt(0);
        tcp.Insert(0, mask);
        if (v == FragVariant.Noise && (fm["udp"] as JsonArray)?.Count is null or 0)
        {
            fm["udp"] = new JsonArray(new JsonObject
            {
                ["type"] = "noise",
                ["settings"] = new JsonObject { ["noise"] = new JsonArray(new JsonObject { ["rand"] = "10-20", ["delay"] = "10-16" }) },
            });
        }
        return root!.ToJsonString();
    }
}
