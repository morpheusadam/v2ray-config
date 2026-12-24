using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using System.Text.Json.Nodes;

namespace ServiceLib.AutoMode;

/// <summary>
/// The published app/feed.json (v = 1): a ranked, already verified list from the Actions check.
/// A prior and a hint, never a verdict: the feed is measured from outside the user's network, so
/// own probes outweigh it as soon as they exist. Absent, stale or broken = no change in behaviour.
/// </summary>
public static class RemoteFeed
{
    public const string FeedUrl = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/app/feed.json";
    public const double FeedCap = 0.6, FamilyCap = 0.2, StaleFactor = 0.3;
    public const long RecentOkMs = 3_600_000L;

    public sealed record Entry(string Uri, string Key, double Score, int Tier);

    public sealed class Parsed(long updatedMs, long nextMs, long ttlMs, List<Entry> top, Dictionary<string, double> families, HashSet<string> dead)
    {
        private readonly Dictionary<string, Entry> _byKey = top.GroupBy(e => e.Key).ToDictionary(g => g.Key, g => g.First());
        public long UpdatedMs { get; } = updatedMs;
        public long NextMs { get; } = nextMs;
        public long TtlMs { get; } = ttlMs;
        public List<Entry> Top { get; } = top;
        public Dictionary<string, double> Families { get; } = families;
        public HashSet<string> Dead { get; } = dead;
        public bool IsStale(long nowMs) => nowMs - UpdatedMs > TtlMs;
        public Entry? EntryOf(string key) => _byKey.GetValueOrDefault(key);
    }

    public static volatile Parsed? Current;
    private static readonly Dictionary<string, long> RecentOk = new();

    public static Parsed? Parse(string? json)
    {
        try
        {
            if (JsonNode.Parse((json ?? "").Trim()) is not JsonObject root) return null;
            if (Int(root["v"]) != 1) return null;
            var updated = Time(root, "updatedAt");
            if (updated is null) return null;
            var ttlH = Dbl(root["ttlHours"]);
            if (ttlH is not > 0) ttlH = 12.0;
            var top = new List<Entry>();
            if (root["top"] is JsonArray arr)
            {
                foreach (var n in arr)
                {
                    if (n is not JsonObject o) continue;
                    var u = Str(o, "u");
                    var k = Str(o, "k")?.ToLowerInvariant();
                    if (u is null || k is null) continue;
                    var s = Dbl(o["s"]) ?? 0.0;
                    top.Add(new Entry(u, k, Math.Clamp(s, 0, 100), Int(o["tier"]) ?? 3));
                }
            }
            var fam = new Dictionary<string, double>();
            if (root["families"] is JsonObject fo)
            {
                foreach (var kv in fo)
                {
                    if (kv.Value is JsonObject v && Dbl(v["rate"]) is { } r) fam[kv.Key] = Math.Clamp(r, 0, 1);
                }
            }
            var dead = new HashSet<string>();
            if (root["dead"] is JsonArray da)
            {
                foreach (var d in da)
                {
                    var s = (d as JsonValue)?.TryGetValue<string>(out var str) == true ? str.Trim().ToLowerInvariant() : null;
                    if (!string.IsNullOrEmpty(s)) dead.Add(s);
                }
            }
            return new Parsed(updated.Value, Time(root, "nextAt") ?? updated.Value, (long)(ttlH.Value * 3_600_000), top, fam, dead);
        }
        catch { return null; }
    }

    private static string? Str(JsonObject o, string name) =>
        o[name] is JsonValue v && v.TryGetValue<string>(out var s) && !string.IsNullOrWhiteSpace(s) ? s.Trim() : null;

    private static double? Dbl(JsonNode? n)
    {
        if (n is not JsonValue v) return null;
        if (v.TryGetValue<double>(out var d) && double.IsFinite(d)) return d;
        if (v.TryGetValue<int>(out var i)) return i;
        if (v.TryGetValue<long>(out var l)) return l;
        return null;
    }

    private static int? Int(JsonNode? n) => Dbl(n) is { } d ? (int)d : null;

    private static long? Time(JsonObject o, string name) =>
        Str(o, name) is { } s && DateTimeOffset.TryParse(s, out var t) ? t.ToUnixTimeMilliseconds() : null;

    public static bool ShouldRefetch(Parsed? cached, long nowMs) =>
        cached is null || nowMs >= cached.NextMs || cached.IsStale(nowMs);

    public static string KeyOf(string? host, int port) => $"{(host ?? "").ToLowerInvariant()}:{port}";

    public static string FamilyKey(string proto, string? sec, string? net)
    {
        var n = string.IsNullOrWhiteSpace(net) ? "tcp" : net.ToLowerInvariant();
        var s = (sec ?? "").ToLowerInvariant();
        return proto.ToLowerInvariant() + "/" + (s switch { "reality" => "reality", "tls" => $"{n}-tls", _ => n });
    }

    /// <summary>Pre-probe probability with the feed folded in; weight = cap / (1 + localTests).</summary>
    public static double Blend(double p, string key, string family, double localTests, long nowMs, Parsed? feed)
    {
        if (feed is null) return p;
        var stale = feed.IsStale(nowMs) ? StaleFactor : 1.0;
        double prior, cap;
        var e = feed.EntryOf(key);
        if (e is not null) { prior = e.Score / 100.0; cap = FeedCap; }
        else if (feed.Families.TryGetValue(family, out var fr)) { prior = fr; cap = FamilyCap; }
        else return p;
        var w = cap * stale / (1.0 + Math.Max(0, localTests));
        return (1 - w) * p + w * prior;
    }

    public static void NoteOk(string key, long nowMs)
    {
        lock (RecentOk) RecentOk[key] = nowMs;
    }

    /// <summary>Listed dead by the last fresh feed and not connected through by this app in the last hour.</summary>
    public static bool IsDead(string key, long nowMs, long lastOkMs, Parsed? feed)
    {
        if (feed is null || feed.IsStale(nowMs) || !feed.Dead.Contains(key)) return false;
        long recent;
        lock (RecentOk) recent = RecentOk.GetValueOrDefault(key);
        return nowMs - Math.Max(lastOkMs, recent) > RecentOkMs;
    }
}

public enum ZombieReason { TlsHandshakeFailure, ConnRefused, NotTls, BadCert, Timeout, HttpFail, Flaky, DeadAfterConnect, DnsFail, Whitelist }

/// <summary>Trash book of configs that failed hard: TTL ladder, strikes, "slow" window for flaky ones, /24 and SNI blocking.</summary>
public sealed class ZombieBook(Func<long>? now = null)
{
    public const long H = 3_600_000L;
    public const long TtlZombie = 48 * H, TtlFlaky = 12 * H, TtlLong = 7 * 24 * H, TtlNet = 6 * H, SlowWindowMs = 24 * H, RepeatWindowMs = 14 * 24 * H;
    public const int MaxEntries = 4000, UuidMinHosts = 3;
    private static readonly long[] NetSteps = [2 * H, 12 * H, 48 * H];

    private readonly Func<long> _now = now ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());
    private readonly Dictionary<string, Entry> _byFp = new();
    private readonly Dictionary<string, long> _sniPort = new(), _secret = new(), _net = new();

    public sealed record Keys(string Fp, string SniPort, string Secret, string Net24, string Host = "");

    public sealed class Entry
    {
        public string Fp = "", SniPort = "", Secret = "", Net24 = "", Scope = "", Host = "";
        public ZombieReason Reason;
        public long Until;
        public int Strikes;
        public bool Tls, Slow;
    }

    public static string Sha1(string s) => Convert.ToHexString(SHA1.HashData(Encoding.UTF8.GetBytes(s))).ToLowerInvariant();

    public static string Net24(string? host)
    {
        var parts = (host ?? "").Split('.');
        return parts.Length == 4 && parts.All(p => p.Length is >= 1 and <= 3 && p.All(char.IsDigit)) ? $"{parts[0]}.{parts[1]}.{parts[2]}" : "";
    }

    public static Keys KeysOf(string? host, int port, string? sni, string? secret)
    {
        var h = (host ?? "").ToLowerInvariant();
        var n24 = Net24(h);
        var sn = (sni ?? "").ToLowerInvariant();
        var sec = string.IsNullOrEmpty(secret) ? "" : Sha1(secret);
        return new Keys(Sha1($"{h}:{port}|{sn}|{sec}|{n24}"), $"{sn}:{port}", sec, n24, h);
    }

    private static string KeyOf(string fp, string scope) => scope.Length == 0 ? fp : $"{fp}@{scope}";
    private static List<string> Scopes(string net) => net.Length == 0 ? [""] : ["", net];
    private static bool SniOk(string sp) => sp.Length > 1 && !sp.StartsWith(':');

    public static bool NetScoped(ZombieReason r) => r is ZombieReason.Timeout or ZombieReason.TlsHandshakeFailure or ZombieReason.NotTls or ZombieReason.BadCert;

    public bool IsBlocked(Keys k, string net = "")
    {
        var t = _now();
        foreach (var s in Scopes(net))
        {
            if (_byFp.TryGetValue(KeyOf(k.Fp, s), out var e) && !e.Slow && e.Until > t) return true;
            if (SniOk(k.SniPort) && _sniPort.GetValueOrDefault($"{s}|{k.SniPort}") > t) return true;
            if (k.Secret.Length > 0 && _secret.GetValueOrDefault($"{s}|{k.Secret}") > t) return true;
            if (k.Net24.Length > 0 && _net.GetValueOrDefault($"{s}|{k.Net24}") > t) return true;
        }
        return false;
    }

    public bool IsDemoted(Keys k) => _byFp.TryGetValue(k.Fp, out var e) && e.Slow && e.Until > _now();

    public void Mark(Keys k, ZombieReason reason, string net = "")
    {
        var t = _now();
        var flaky = reason == ZombieReason.Flaky;
        var laddered = NetScoped(reason);
        var scope = laddered ? net : "";
        var key = KeyOf(k.Fp, scope);
        _byFp.TryGetValue(key, out var old);
        if (flaky)
        {
            if (old is { Slow: false } && old.Until > t) return;
            var second = old is { Slow: true } && old.Until > t;
            _byFp[key] = new Entry
            {
                Fp = k.Fp, SniPort = k.SniPort, Secret = k.Secret, Net24 = k.Net24, Reason = reason,
                Until = t + (second ? TtlFlaky : SlowWindowMs), Strikes = second ? 2 : 1, Tls = false, Scope = "", Slow = !second, Host = k.Host,
            };
            Trim(); Rebuild();
            return;
        }
        var strikes = old is { Slow: false } && old.Until + RepeatWindowMs > t ? old.Strikes + 1 : 1;
        var ttl = reason == ZombieReason.Whitelist ? TtlLong
            : laddered ? NetSteps[Math.Min(strikes, NetSteps.Length) - 1]
            : strikes >= 2 ? TtlLong : TtlZombie;
        var tls = reason is ZombieReason.TlsHandshakeFailure or ZombieReason.NotTls or ZombieReason.BadCert;
        _byFp[key] = new Entry
        {
            Fp = k.Fp, SniPort = k.SniPort, Secret = k.Secret, Net24 = k.Net24, Reason = reason, Until = t + ttl,
            Strikes = strikes, Tls = tls, Scope = scope, Slow = false, Host = k.Host,
        };
        Trim(); Rebuild();
    }

    private void Trim()
    {
        if (_byFp.Count > MaxEntries) _byFp.Remove(_byFp.Keys.First());
    }

    private void Rebuild()
    {
        _sniPort.Clear(); _secret.Clear(); _net.Clear();
        var t = _now();
        var live = _byFp.Values.Where(e => e.Until > t && !e.Slow).ToList();
        foreach (var e in live.Where(e => e.Tls && SniOk(e.SniPort)))
        {
            var key = $"{e.Scope}|{e.SniPort}";
            _sniPort[key] = Math.Max(_sniPort.GetValueOrDefault(key), e.Until);
        }
        foreach (var g in live.Where(e => e.Tls && e.Secret.Length > 0).GroupBy(e => (e.Scope, e.Secret)))
        {
            if (g.Select(e => e.Host.Length > 0 ? e.Host : e.Fp).Distinct().Count() >= UuidMinHosts)
                _secret[$"{g.Key.Scope}|{g.Key.Secret}"] = g.Max(e => e.Until);
        }
        foreach (var g in live.Where(e => e.Net24.Length > 0).GroupBy(e => (e.Scope, e.Net24)))
        {
            if (g.Select(e => e.Fp).Distinct().Count() >= 3)
                _net[$"{g.Key.Scope}|{g.Key.Net24}"] = Math.Min(g.Max(e => e.Until), t + TtlNet);
        }
    }

    public int Count => _byFp.Values.Count(e => e.Until > _now() && !e.Slow);

    public int PurgeExpired()
    {
        var t = _now();
        var gone = _byFp.Where(kv => kv.Value.Until <= t).Select(kv => kv.Key).ToList();
        foreach (var g in gone) _byFp.Remove(g);
        if (gone.Count > 0) Rebuild();
        return gone.Count;
    }

    private static readonly JsonSerializerOptions Opt = new() { IncludeFields = true };

    public string Serialize() => JsonSerializer.Serialize(_byFp.Values.ToList(), Opt);

    public void Load(string? json)
    {
        try
        {
            _byFp.Clear();
            foreach (var e in JsonSerializer.Deserialize<List<Entry>>(json ?? "[]", Opt) ?? [])
            {
                _byFp[KeyOf(e.Fp, e.Scope)] = e;
            }
            Rebuild();
        }
        catch { _byFp.Clear(); }
    }

    public static ZombieReason? ReasonFromLog(string? log)
    {
        var l = log?.ToLowerInvariant();
        if (l is null) return null;
        if (l.Contains("first record does not look like a tls handshake")) return ZombieReason.NotTls;
        if (l.Contains("x509") || l.Contains("certificate")) return ZombieReason.BadCert;
        if (l.Contains("handshake failure")) return ZombieReason.TlsHandshakeFailure;
        if (l.Contains("timeout")) return ZombieReason.Timeout;
        return null;
    }
}

/// <summary>Persistent facade over <see cref="ZombieBook"/>; the kill-switch makes every check a no-op.</summary>
public sealed class ZombieGuard(IKv kv, Func<bool> enabled, Func<long>? now = null)
{
    private const string Key = "zombie.book";
    private readonly ZombieBook _book = Init(kv, now);
    private readonly object _lock = new();

    private static ZombieBook Init(IKv kv, Func<long>? now)
    {
        var b = new ZombieBook(now);
        b.Load(kv.Get(Key));
        return b;
    }

    public bool IsBlocked(string? host, int port, string? sni, string? secret)
    {
        if (!enabled()) return false;
        lock (_lock) return _book.IsBlocked(ZombieBook.KeysOf(host, port, sni, secret));
    }

    public void Mark(string? host, int port, string? sni, string? secret, ZombieReason reason)
    {
        if (!enabled()) return;
        lock (_lock)
        {
            _book.Mark(ZombieBook.KeysOf(host, port, sni, secret), reason);
            _book.PurgeExpired();
            kv.Put(Key, _book.Serialize());
        }
    }

    public int Count { get { lock (_lock) return _book.Count; } }

    public List<T> Prefilter<T>(IEnumerable<T> all, Func<T, (string? Host, int Port, string? Sni, string? Secret)> sel)
    {
        if (!enabled()) return all.ToList();
        lock (_lock)
        {
            return all.Where(x =>
            {
                var s = sel(x);
                return !_book.IsBlocked(ZombieBook.KeysOf(s.Host, s.Port, s.Sni, s.Secret));
            }).ToList();
        }
    }
}

/// <summary>Up to <see cref="Max"/> configs verified in the last 6 h; tried first. One failure drops a config.</summary>
public sealed class LastGoodPool(IKv kv, Func<int> poolSize, Func<long>? now = null)
{
    public const long TtlMs = 6L * 3600_000;
    private const string Key = "lastgood.book";
    private readonly Func<long> _now = now ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());
    private readonly object _lock = new();

    public sealed class Item
    {
        public string Guid { get; set; } = "";
        public string Key { get; set; } = "";
        public string Protocol { get; set; } = "";
        public string Network { get; set; } = "";
        public string Security { get; set; } = "";
        public string Remarks { get; set; } = "";
        public long At { get; set; }
    }

    public sealed class Drop { public int N { get; set; } public long At { get; set; } }

    public sealed class Book
    {
        public List<Item> Items { get; set; } = [];
        public Dictionary<string, Drop> Drops { get; set; } = new();
    }

    public int Max => Math.Clamp(poolSize(), 3, 10);

    private Book Load()
    {
        try { return JsonSerializer.Deserialize<Book>(kv.Get(Key) ?? "") ?? new Book(); } catch { return new Book(); }
    }

    private void Save(Book b) => kv.Put(Key, JsonSerializer.Serialize(b));

    private static HashSet<string> DemotedKeys(Book b, long now) =>
        b.Drops.Where(d => d.Value.N >= PoolDiversity.DemoteAfter && now - d.Value.At <= PoolDiversity.DropTtlMs).Select(d => d.Key).ToHashSet();

    public List<Item> Snapshot()
    {
        lock (_lock)
        {
            var t = _now();
            return Load().Items.Where(i => i.At + TtlMs >= t).OrderByDescending(i => i.At).ToList();
        }
    }

    /// <summary>Fresh members, demoted ones last (stable), for the race and the pool view.</summary>
    public List<Item> Fresh()
    {
        lock (_lock)
        {
            var t = _now();
            var b = Load();
            var d = DemotedKeys(b, t);
            return b.Items.Where(i => i.At + TtlMs >= t).OrderBy(i => d.Contains(i.Key) ? 1 : 0).ToList();
        }
    }

    public void Record(Item item)
    {
        lock (_lock)
        {
            var t = _now();
            var b = Load();
            b.Items.RemoveAll(i => i.Guid == item.Guid || i.At + TtlMs < t);
            item.At = t;
            b.Items.Add(item);
            var demoted = DemotedKeys(b, t);
            while (b.Items.Count > Max)
            {
                var view = b.Items.Select(i => new PoolItem(i.Guid, i.Protocol, i.Network, i.Security)).ToList();
                var dg = b.Items.Where(i => demoted.Contains(i.Key)).Select(i => i.Guid).ToHashSet();
                b.Items.RemoveAt(PoolDiversity.EvictIndex(view, dg));
            }
            Save(b);
        }
    }

    public void Drop_(string guid)
    {
        lock (_lock)
        {
            var b = Load();
            if (b.Items.RemoveAll(i => i.Guid == guid) > 0) Save(b);
        }
    }

    /// <summary>A UDP config that fails within 30 s of connecting counts as handshake-then-drop; two demote it.</summary>
    public void NoteEarlyDrop(string key, string protocol, string network, long connectedMs)
    {
        if (!PoolDiversity.IsUdp(new PoolItem("", protocol, network, "")) || connectedMs > PoolDiversity.DropWindowMs) return;
        lock (_lock)
        {
            var t = _now();
            var b = Load();
            foreach (var k in b.Drops.Where(d => t - d.Value.At > PoolDiversity.DropTtlMs).Select(d => d.Key).ToList()) b.Drops.Remove(k);
            if (!b.Drops.TryGetValue(key, out var d)) b.Drops[key] = d = new Drop();
            d.N++; d.At = t;
            while (b.Drops.Count > PoolDiversity.MaxDropKeys) b.Drops.Remove(b.Drops.Keys.First());
            Save(b);
        }
    }

    public Dictionary<string, long> LastOkByKey()
    {
        lock (_lock)
        {
            var m = new Dictionary<string, long>();
            foreach (var i in Load().Items) m[i.Key] = Math.Max(m.GetValueOrDefault(i.Key), i.At);
            return m;
        }
    }
}

/// <summary>
/// The connect-first race: the first working config in under the budget (20 s), verified through the real
/// tunnel (generate_204 real-ping), collected into a pool of 3-10 with diversity (>= 1 Reality/CDN, >= 1 TCP)
/// and at most <see cref="PerNet"/> configs from one /24. The probe is injected so the race is testable.
/// </summary>
public static class FastConnectRace
{
    public const int Workers = 12, PerNet = 2, WidenMs = 12_000;
    public const long HardStopMs = 19_000;

    public sealed record Cand(string Id, PoolItem Info, string Net24);

    public sealed record Result(List<(Cand Cand, long DelayMs)> Verified, bool TimedOut, long FirstMs);

    /// <param name="probeBatch">Returns delay in ms (> 0 = verified through the tunnel) per id; must honour the token.</param>
    public static async Task<Result> RunAsync(
        IReadOnlyList<Cand> ordered, Func<IReadOnlyList<Cand>, CancellationToken, Task<Dictionary<string, long>>> probeBatch,
        int poolTarget, int budgetSec, Func<long> clock, Func<bool>? stopped = null)
    {
        var target = Math.Clamp(poolTarget, 3, 10);
        var hard = Math.Min(HardStopMs, Math.Max(1, budgetSec) * 1000L - 1000);
        var start = clock();
        var verified = new List<(Cand, long)>();
        var perNet = new Dictionary<string, int>();
        long first = 0;
        var timedOut = false;
        var i = 0;
        while (i < ordered.Count && !(stopped?.Invoke() ?? false))
        {
            var elapsed = clock() - start;
            if (elapsed >= hard) { timedOut = verified.Count == 0; break; }
            if (verified.Count >= target && (Diverse(verified) || elapsed >= WidenMs)) break;
            var batch = ordered.Skip(i).Take(Workers).ToList();
            i += batch.Count;
            using var cts = new CancellationTokenSource(TimeSpan.FromMilliseconds(Math.Max(500, hard - elapsed)));
            Dictionary<string, long> res;
            try { res = await probeBatch(batch, cts.Token); }
            catch (OperationCanceledException) { res = new(); }
            foreach (var c in batch)
            {
                if (!res.TryGetValue(c.Id, out var d) || d <= 0) continue;
                if (c.Net24.Length > 0 && perNet.GetValueOrDefault(c.Net24) >= PerNet) continue;
                if (verified.Count >= target + 4) break;
                if (verified.Count == 0) first = clock() - start;
                if (c.Net24.Length > 0) perNet[c.Net24] = perNet.GetValueOrDefault(c.Net24) + 1;
                verified.Add((c, d));
            }
        }
        // Diversity: when the pool overflowed the target, trim by eviction rules so Reality/CDN and TCP survive.
        var list = verified.ToList();
        while (list.Count > target)
        {
            var idx = PoolDiversity.EvictIndex(list.Select(v => v.Item1.Info).ToList(), new HashSet<string>());
            list.RemoveAt(idx);
        }
        return new Result(list, timedOut, first);
    }

    public static bool Diverse(IEnumerable<(Cand Cand, long Delay)> v)
    {
        var l = v.Select(x => x.Cand.Info).ToList();
        return l.Any(PoolDiversity.IsRealityOrCdn) && l.Any(p => !PoolDiversity.IsUdp(p));
    }

    public static bool Diverse(IEnumerable<(Cand, long)> v, bool _) => Diverse(v.Select(x => (x.Item1, x.Item2)));
}

/// <summary>Shared persistent state (one file in the config folder) used by the service and the UI pool view.</summary>
public static class ConnectState
{
    private static FileKv? _kv;
    public static IKv Kv => _kv ??= new FileKv(Utils.GetConfigPath("automode-state.json"));

    public static long NowMs => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();

    public static LastGoodPool Pool(LiveGuardSettings g) => new(Kv, () => g.ClampedPool);

    public static ZombieGuard Zombies(LiveGuardSettings g) => new(Kv, () => g.Enabled && g.TrashZombies);

    /// <summary>Cached feed, refetched when due (4 s timeout, never throws).</summary>
    public static async Task<RemoteFeed.Parsed?> LoadFeedAsync(Func<string, Task<string?>> download)
    {
        var cached = RemoteFeed.Parse(Kv.Get("feed.cache"));
        if (RemoteFeed.ShouldRefetch(cached, NowMs))
        {
            try
            {
                var body = await download(RemoteFeed.FeedUrl).WaitAsync(TimeSpan.FromMilliseconds(4000));
                var p = RemoteFeed.Parse(body);
                if (p is not null) { Kv.Put("feed.cache", body!); cached = p; }
            }
            catch { /* offline or blocked: keep the cached copy */ }
        }
        RemoteFeed.Current = cached;
        return cached;
    }

    /// <summary>Probability-like priority: feed prior blended with local history, last-good first.</summary>
    public static double Priority(string host, int port, string proto, string? sec, string? net, bool lastGood, long now, RemoteFeed.Parsed? feed)
    {
        var key = RemoteFeed.KeyOf(host, port);
        var p = RemoteFeed.Blend(0.2, key, RemoteFeed.FamilyKey(proto, sec, net), lastGood ? 1 : 0, now, feed);
        return (lastGood ? 10.0 : 0.0) + p + Random.Shared.NextDouble() * 0.1;
    }
}
