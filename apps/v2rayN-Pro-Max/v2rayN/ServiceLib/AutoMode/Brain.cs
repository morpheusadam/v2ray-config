using System.Globalization;

namespace ServiceLib.AutoMode;

/// <summary>Key/value store used by the learning layers (ported from the Android brain).</summary>
public interface IKv
{
    string? Get(string key);
    void Put(string key, string value);
    void Remove(string key);
}

public sealed class MemKv : IKv
{
    private readonly Dictionary<string, string> _d = new();
    public string? Get(string key) => _d.TryGetValue(key, out var v) ? v : null;
    public void Put(string key, string value) => _d[key] = value;
    public void Remove(string key) => _d.Remove(key);
}

/// <summary>Kill switches for the learning layers. All default on.</summary>
public sealed class BrainSwitches
{
    public bool Timeouts { get; set; } = true;
    public bool Switch { get; set; } = true;
    public bool Context { get; set; } = true;
    public bool Fragment { get; set; } = true;
    public bool PreWarm { get; set; } = true;
}

public static class Brain
{
    public static long Clamp(long v, long b, double lo, double hi)
    {
        var l = (long)Math.Round(b * lo);
        var h = (long)Math.Round(b * hi);
        return Math.Min(Math.Max(v, l), h);
    }
}

public static class NetCtx
{
    public static string Kind(string networkKey) => networkKey.StartsWith("op:") ? "CELL" : networkKey.StartsWith("wifi:") ? "WIFI" : "OTHER";
    public static int HourBucket(int hour) => Math.Clamp(hour, 0, 23) / 6;
    public static string ContextKey(string networkKey, int hour) => $"{networkKey}|h{HourBucket(hour)}";
}

public static class Quantiles
{
    public static long Of(IReadOnlyList<long> values, double q)
    {
        if (values.Count == 0) return 0;
        var s = values.OrderBy(x => x).ToList();
        var idx = Math.Clamp((int)Math.Ceiling(q * s.Count), 1, s.Count) - 1;
        return s[idx];
    }

    public static double OfD(IReadOnlyList<double> values, double q)
    {
        if (values.Count == 0) return 0;
        var s = values.OrderBy(x => x).ToList();
        var idx = Math.Clamp((int)Math.Ceiling(q * s.Count), 1, s.Count) - 1;
        return s[idx];
    }
}

internal static class KvList
{
    public static List<string> ReadIdx(IKv kv, string key) =>
        (kv.Get(key) ?? "").Split('\n', StringSplitOptions.RemoveEmptyEntries).ToList();

    public static void Touch(IKv kv, string idxKey, string item, int max, Action<string> evict)
    {
        var l = ReadIdx(kv, idxKey);
        l.Remove(item);
        l.Add(item);
        while (l.Count > max)
        {
            evict(l[0]);
            l.RemoveAt(0);
        }
        kv.Put(idxKey, string.Join("\n", l));
    }
}

/// <summary>Adaptive timeouts per network: p90 * 1.5 clamped to 0.6..1.5 x base; reverts to base after a race with 0 successes.</summary>
public sealed class AdaptiveTimeouts(IKv kv, Func<long>? clock = null)
{
    public const int Window = 30, MinSamples = 8, MaxNets = 12;
    public const long StaleMs = 3L * 24 * 3600 * 1000;
    public const double Lo = 0.6, Hi = 1.5, P90Factor = 1.5;
    private readonly Func<long> _now = clock ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());

    public static long Timeout(long baseMs, IReadOnlyList<long> samples, int lastRaceSuccesses)
    {
        if (lastRaceSuccesses == 0 || samples.Count < MinSamples) return baseMs;
        var v = (long)Math.Round(Quantiles.Of(samples, 0.9) * P90Factor);
        return Brain.Clamp(v, baseMs, Lo, Hi);
    }

    private static string K(string net, string series) => $"q|{net}|{series}";

    public void Record(string net, string series, long valueMs)
    {
        if (net == "unknown" || valueMs <= 0) return;
        var key = K(net, series);
        var list = Samples(net, series, includeStale: false).ToList();
        list.Add(valueMs);
        if (list.Count > Window) list = list.Skip(list.Count - Window).ToList();
        kv.Put(key, $"{_now()}|{string.Join(",", list)}");
        KvList.Touch(kv, "qidx", net, MaxNets, n => { foreach (var s in new[] { "tcp", "probe", "race" }) kv.Remove(K(n, s)); });
    }

    public IReadOnlyList<long> Samples(string net, string series, bool includeStale = false)
    {
        var raw = kv.Get(K(net, series));
        if (raw == null) return [];
        var p = raw.Split('|');
        if (p.Length < 2 || !long.TryParse(p[0], out var ts)) return [];
        if (!includeStale && _now() - ts > StaleMs) return [];
        return p[1].Split(',', StringSplitOptions.RemoveEmptyEntries).Select(x => long.TryParse(x, out var v) ? v : 0).Where(v => v > 0).ToList();
    }

    public void RecordRace(string net, int successes)
    {
        if (net == "unknown") return;
        kv.Put(K(net, "racelast"), $"{_now()}|{successes}");
    }

    public int LastRaceSuccesses(string net)
    {
        var raw = kv.Get(K(net, "racelast"));
        if (raw == null) return -1;
        var p = raw.Split('|');
        return p.Length == 2 && int.TryParse(p[1], out var s) ? s : -1;
    }

    public long For(string net, string series, long baseMs, bool enabled = true)
    {
        if (!enabled) return baseMs;
        var last = LastRaceSuccesses(net);
        return Timeout(baseMs, Samples(net, series), last < 0 ? 1 : last);
    }
}

public readonly record struct SwitchFactors(double Gate, double SlowFraction, double PreferRatio);

/// <summary>Per-network speed history that nudges the slow gate (0.7..1.0x), slow fraction and prefer ratio inside bounded bands.</summary>
public sealed class SwitchLearner(IKv kv, Func<long>? clock = null)
{
    public const double BaseSlowFraction = 0.25, BasePreferRatio = 1.2, Band = 0.30, MinPrefer = 1.05;
    public const int Window = 40, MinSamples = 12, MaxNets = 12;
    public const long StaleMs = 7L * 24 * 3600 * 1000;
    public static readonly SwitchFactors Default = new(1.0, BaseSlowFraction, BasePreferRatio);
    private readonly Func<long> _now = clock ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());

    public static SwitchFactors Factors(IReadOnlyList<double> kbps)
    {
        if (kbps.Count < MinSamples) return Default;
        var p25 = Quantiles.OfD(kbps, 0.25);
        var p50 = Quantiles.OfD(kbps, 0.5);
        var p75 = Quantiles.OfD(kbps, 0.75);
        if (p50 <= 0) return Default;
        var v = (p75 - p25) / p50;
        var t = Math.Clamp((v - 0.5) / 0.5, -1.0, 1.0);
        var gate = Math.Clamp(1 - Band * t, 0.7, 1.0);
        var slow = Math.Clamp(BaseSlowFraction * (1 - Band * t), BaseSlowFraction * 0.7, BaseSlowFraction * 1.3);
        var prefer = Math.Clamp(BasePreferRatio * (1 + Band * t), MinPrefer, BasePreferRatio * 1.3);
        return new SwitchFactors(gate, slow, prefer);
    }

    public static long GateKBps(long baseKBps, SwitchFactors f)
    {
        if (baseKBps <= 0) return baseKBps;
        var v = (long)Math.Round(baseKBps * f.Gate);
        return Math.Clamp(v, (long)Math.Round(baseKBps * 0.7), baseKBps);
    }

    public void Record(string net, double kbps)
    {
        if (net == "unknown" || kbps <= 0) return;
        var l = Read(net).ToList();
        l.Add(Math.Round(kbps));
        if (l.Count > Window) l = l.Skip(l.Count - Window).ToList();
        kv.Put($"s|{net}", $"{_now()}|{string.Join(",", l.Select(x => ((long)x).ToString(CultureInfo.InvariantCulture)))}");
        KvList.Touch(kv, "sidx", net, MaxNets, n => kv.Remove($"s|{n}"));
    }

    public IReadOnlyList<double> Read(string net)
    {
        var raw = kv.Get($"s|{net}");
        if (raw == null) return [];
        var p = raw.Split('|');
        if (p.Length < 2 || !long.TryParse(p[0], out var ts) || _now() - ts > StaleMs) return [];
        return p[1].Split(',', StringSplitOptions.RemoveEmptyEntries).Select(x => double.TryParse(x, CultureInfo.InvariantCulture, out var v) ? v : 0).Where(v => v > 0).ToList();
    }

    public SwitchFactors For(string net, bool enabled = true) => enabled ? Factors(Read(net)) : Default;
}

/// <summary>Beta-posterior blend of a per-network-context record into a config's global score.</summary>
public sealed class ContextBook(IKv kv, Func<long>? clock = null)
{
    public const double MinN = 6.0, MaxW = 0.5;
    public const long HalfLifeMs = 72L * 3600 * 1000;
    public const int Keep = 40, MaxCtx = 24;
    private readonly Func<long> _now = clock ?? (() => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());

    public sealed record Rec(string Guid, double A, double B, long At);

    public static double Evidence(double a, double b) => Math.Max(a + b - 2, 0);
    public static double Weight(double n) => n < MinN ? 0 : Math.Clamp((n - MinN) / 12.0, 0, 1) * MaxW;

    public static (double A, double B) Blend(double a, double b, double ca, double cb)
    {
        var w = Weight(Evidence(ca, cb));
        if (w <= 0) return (a, b);
        return ((1 - w) * a + w * ca, (1 - w) * b + w * cb);
    }

    public static double Decay(long at, long now) => at <= 0 ? 1.0 : Math.Pow(0.5, Math.Max(now - at, 0) / (double)HalfLifeMs);

    public static (double A, double B) Posterior(Rec r, long now)
    {
        var d = Decay(r.At, now);
        return (1 + (r.A - 1) * d, 1 + (r.B - 1) * d);
    }

    public void Record(string ctx, string guid, bool ok)
    {
        if (ctx.StartsWith("unknown")) return;
        var now = _now();
        var recs = Load(ctx);
        var i = recs.FindIndex(r => r.Guid == guid);
        var cur = i >= 0 ? recs[i] : new Rec(guid, 1, 1, 0);
        var d = Decay(cur.At, now);
        var a = 1 + (cur.A - 1) * d + (ok ? 1 : 0);
        var b = 1 + (cur.B - 1) * d + (ok ? 0 : 1);
        var nr = new Rec(guid, a, b, now);
        if (i >= 0) recs[i] = nr; else recs.Add(nr);
        if (recs.Count > Keep) recs = recs.OrderByDescending(r => r.A / (r.A + r.B)).Take(Keep).ToList();
        Save(ctx, recs);
        KvList.Touch(kv, "cidx", ctx, MaxCtx, c => kv.Remove($"c|{c}"));
    }

    /// <summary>Adjusted (alpha, beta) for a config given its global alpha/beta.</summary>
    public (double A, double B) Adjust(string ctx, string guid, double a, double b)
    {
        var r = Load(ctx).FirstOrDefault(x => x.Guid == guid);
        if (r == null) return (a, b);
        var (ca, cb) = Posterior(r, _now());
        return Blend(a, b, ca, cb);
    }

    private List<Rec> Load(string ctx)
    {
        var raw = kv.Get($"c|{ctx}");
        var l = new List<Rec>();
        if (string.IsNullOrEmpty(raw)) return l;
        foreach (var e in raw.Split(';', StringSplitOptions.RemoveEmptyEntries))
        {
            var p = e.Split(',');
            if (p.Length != 4) continue;
            if (double.TryParse(p[1], CultureInfo.InvariantCulture, out var a) && double.TryParse(p[2], CultureInfo.InvariantCulture, out var b) && long.TryParse(p[3], out var at))
                l.Add(new Rec(p[0], a, b, at));
        }
        return l;
    }

    private void Save(string ctx, List<Rec> recs) =>
        kv.Put($"c|{ctx}", string.Join(";", recs.Select(r => string.Create(CultureInfo.InvariantCulture, $"{r.Guid},{r.A:0.000},{r.B:0.000},{r.At}"))));
}

public static class PreWarmPlan
{
    public const int Top = 2;
    public const long MinGapMs = 60_000, TotalMs = 4000, StepMs = 2000;

    public sealed record Cand(string Guid, string Host, int Port, double Mean);

    public static List<Cand> Pick(IEnumerable<Cand> all) =>
        all.Where(c => !string.IsNullOrWhiteSpace(c.Host) && c.Port is >= 1 and <= 65535)
           .OrderByDescending(c => c.Mean).DistinctBy(c => c.Guid).Take(Top).ToList();

    public static bool MayRun(long last, long now, long minGap = MinGapMs) => last <= 0 || now - last >= minGap || now < last;

    public static bool IsIp(string h) => System.Text.RegularExpressions.Regex.IsMatch(h, @"^\d{1,3}(\.\d{1,3}){3}$") || h.Contains(':');
}
