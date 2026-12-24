using System.Globalization;
using System.Net;
using System.Text.RegularExpressions;

namespace ServiceLib.AutoMode;

public enum GateVerdict { Pass, Soft, Fail }

/// <summary>National-internet gate: real download/upload bytes decide, DoH fallback when system DNS is poisoned.</summary>
public static partial class NationalGateLogic
{
    public const long CapMs = 10_000, PassBytes = 64 * 1024, UploadBytes = 16 * 1024, UploadMinOk = 8 * 1024, DnsRetryMinLeftMs = 2500;

    public static GateVerdict Verdict(bool g1, long down, long up, bool needUpload, bool viaDnsFallback)
    {
        if (!g1) return GateVerdict.Fail;
        var b = down >= PassBytes ? GateVerdict.Pass : down > 0 ? GateVerdict.Soft : GateVerdict.Fail;
        if (b == GateVerdict.Pass && needUpload && up < UploadMinOk) return GateVerdict.Soft;
        if (b == GateVerdict.Pass && viaDnsFallback) return GateVerdict.Soft;
        return b;
    }

    public static int Pick(IReadOnlyList<long> bytes, IReadOnlyList<GateVerdict> verdicts)
    {
        var p = verdicts.ToList().IndexOf(GateVerdict.Pass);
        if (p >= 0) return p;
        var best = -1;
        for (var i = 0; i < verdicts.Count; i++)
            if (verdicts[i] == GateVerdict.Soft && (best < 0 || bytes[i] > bytes[best])) best = i;
        return best;
    }

    public static bool ShouldRetryViaDoh(bool g1Ok, bool alreadyRetried, long leftMs) => !g1Ok && !alreadyRetried && leftMs >= DnsRetryMinLeftMs;

    [GeneratedRegex("\"data\"\\s*:\\s*\"(\\d+\\.\\d+\\.\\d+\\.\\d+)\"")]
    private static partial Regex DataRe();

    public static string? FirstPublicA(string dohJson)
    {
        foreach (Match m in DataRe().Matches(dohJson))
            if (DnsWire.IsPlausiblePublicIp(m.Groups[1].Value)) return m.Groups[1].Value;
        return null;
    }
}

public static class DnsWire
{
    /// <summary>Filters usual poisoning answers (0.0.0.0, 127/8, 10.10.34.x block page, RFC1918, multicast).</summary>
    public static bool IsPlausiblePublicIp(string ip)
    {
        var p = ip.Split('.').Select(x => int.TryParse(x, out var v) ? v : -1).Where(v => v >= 0).ToArray();
        if (p.Length != 4) return false;
        int a = p[0], b = p[1];
        return !(a == 0 || a == 127 || a == 10 || (a == 172 && b is >= 16 and <= 31) || (a == 192 && b == 168) || a >= 224);
    }
}

public static class CfRanges
{
    public static readonly string[] Cidrs =
    [
        "173.245.48.0/20", "103.21.244.0/22", "103.22.200.0/22", "103.31.4.0/22", "141.101.64.0/18", "108.162.192.0/18",
        "190.93.240.0/20", "188.114.96.0/20", "197.234.240.0/22", "198.41.128.0/17", "162.158.0.0/15", "104.16.0.0/13",
        "104.24.0.0/14", "172.64.0.0/13", "131.0.72.0/22",
    ];

    private static (uint Net, uint Mask, uint Size) Parse(string c)
    {
        var s = c.Split('/');
        var ip = ToU(s[0]);
        var bits = int.Parse(s[1], CultureInfo.InvariantCulture);
        var mask = bits == 0 ? 0u : uint.MaxValue << (32 - bits);
        return (ip & mask, mask, bits == 32 ? 1u : 1u << (32 - bits));
    }

    public static uint ToU(string ip)
    {
        var b = IPAddress.Parse(ip).GetAddressBytes();
        return ((uint)b[0] << 24) | ((uint)b[1] << 16) | ((uint)b[2] << 8) | b[3];
    }

    public static string ToIp(uint v) => $"{v >> 24}.{(v >> 16) & 255}.{(v >> 8) & 255}.{v & 255}";

    public static bool Contains(string ip)
    {
        if (!IPAddress.TryParse(ip, out var a) || a.AddressFamily != System.Net.Sockets.AddressFamily.InterNetwork) return false;
        var u = ToU(ip);
        return Cidrs.Select(Parse).Any(r => (u & r.Mask) == r.Net);
    }

    /// <summary>Weighted sample by range size; skips last octet 0/255.</summary>
    public static List<string> Sample(int n, int seed)
    {
        var rnd = new Random(seed);
        var ranges = Cidrs.Select(Parse).ToArray();
        var total = ranges.Sum(r => (long)r.Size);
        var res = new List<string>();
        var guard = n * 20;
        while (res.Count < n && guard-- > 0)
        {
            var pick = rnd.NextInt64(total);
            foreach (var r in ranges)
            {
                if (pick < r.Size)
                {
                    var ip = r.Net + (uint)pick;
                    var last = ip & 255;
                    var s = ToIp(ip);
                    if (last != 0 && last != 255 && !res.Contains(s)) res.Add(s);
                    break;
                }
                pick -= r.Size;
            }
        }
        return res;
    }
}

public sealed class CleanIpCache
{
    public const int Top = 3, MaxKeys = 10;
    public const long TtlMs = 6L * 3600 * 1000;
    public sealed record Entry(string Ip, long Ms, long At);
    private readonly Dictionary<string, List<Entry>> _m = new();
    private readonly List<string> _lru = [];

    public List<Entry> Get(string key, long now) =>
        _m.TryGetValue(key, out var l) ? l.Where(e => now - e.At is >= 0 and <= TtlMs).OrderBy(e => e.Ms).ToList() : [];

    public void Put(string key, IEnumerable<(string Ip, long Ms)> found, long now)
    {
        var top = found.OrderBy(f => f.Ms).DistinctBy(f => f.Ip).Take(Top).Select(f => new Entry(f.Ip, f.Ms, now)).ToList();
        _m[key] = top;
        _lru.Remove(key);
        _lru.Add(key);
        while (_lru.Count > MaxKeys) { _m.Remove(_lru[0]); _lru.RemoveAt(0); }
    }

    public string Serialize() => string.Join("\n", _lru.Where(_m.ContainsKey).Select(k => $"{k}\t{string.Join(";", _m[k].Select(e => $"{e.Ip},{e.Ms},{e.At}"))}"));

    public static CleanIpCache Parse(string text)
    {
        var c = new CleanIpCache();
        foreach (var line in text.Split('\n', StringSplitOptions.RemoveEmptyEntries))
        {
            var t = line.Split('\t');
            if (t.Length != 2) continue;
            var l = new List<Entry>();
            foreach (var e in t[1].Split(';', StringSplitOptions.RemoveEmptyEntries))
            {
                var p = e.Split(',');
                if (p.Length == 3 && long.TryParse(p[1], out var ms) && long.TryParse(p[2], out var at)) l.Add(new Entry(p[0], ms, at));
            }
            c._m[t[0]] = l;
            c._lru.Add(t[0]);
        }
        return c;
    }
}

public static class CleanIpPolicy
{
    public const long NormalRaceQuietMs = 10_000;
    public static bool MayRun(bool national, bool raceHasLive, long raceAgeMs) => national || (!raceHasLive && raceAgeMs >= NormalRaceQuietMs);
}

/// <summary>TLS-handshake scan of Cloudflare ranges: 30 IPs, 1.5 s each, 8 parallel, 6 s cap, top 3.</summary>
public static class CleanIpScanner
{
    public const int Sample = 30, Parallel = 8;
    public const long PerIpMs = 1500, TotalMs = 6000;

    public static async Task<List<(string Ip, long Ms)>> ScanAsync(string sni, Func<string, string, int, CancellationToken, Task<long>> probe, int seed, CancellationToken ct = default)
    {
        var ips = CfRanges.Sample(Sample, seed);
        var found = new System.Collections.Concurrent.ConcurrentBag<(string, long)>();
        using var cts = CancellationTokenSource.CreateLinkedTokenSource(ct);
        cts.CancelAfter((int)TotalMs);
        using var gate = new SemaphoreSlim(Parallel);
        var tasks = ips.Select(async ip =>
        {
            try
            {
                await gate.WaitAsync(cts.Token);
                try
                {
                    var ms = await probe(ip, sni, (int)PerIpMs, cts.Token);
                    if (ms >= 0 && ms <= 2 * PerIpMs) found.Add((ip, ms));
                }
                finally { gate.Release(); }
            }
            catch (OperationCanceledException) { }
            catch { }
        });
        await Task.WhenAll(tasks);
        return found.OrderBy(f => f.Item2).Take(CleanIpCache.Top).Select(f => (f.Item1, f.Item2)).ToList();
    }

    public static async Task<List<CleanIpCache.Entry>> FindAsync(CleanIpCache cache, string key, string sni, Func<string, string, int, CancellationToken, Task<long>> probe, long now, CancellationToken ct = default)
    {
        var c = cache.Get(key, now);
        if (c.Count >= CleanIpCache.Top) return c;
        var r = await ScanAsync(sni, probe, (int)(now / 60000 % int.MaxValue), ct);
        if (r.Count > 0) cache.Put(key, r, now);
        var g = cache.Get(key, now);
        return g.Count > 0 ? g : c;
    }
}

/// <summary>Golden-config book: configs that passed in at least 3 sessions across 24 h or more.</summary>
public sealed class GoldenEntry
{
    public string Key = "", Label = "", Config = "";
    public long FirstSeen, LastOk, LastCheck, LastSession;
    public int Sessions = 1;
    public double Alpha = 2.0, Beta = 1.0;
    public List<double> Speeds = [];
    public bool Golden;
    public int FailDays;
    public long LastFailDay = -1;
    public int Zombies;

    public double PosteriorMean => Alpha / (Alpha + Beta);
    public double MedianSpeed { get { if (Speeds.Count == 0) return 0; var s = Speeds.OrderBy(x => x).ToList(); return s[s.Count / 2]; } }
    public bool Qualifies => Sessions >= GoldenLogic.MinSessions && LastSession - FirstSeen >= GoldenLogic.MinSpanMs;
}

public static class GoldenLogic
{
    public const long DayMs = 24L * 3600 * 1000, MinSpanMs = DayMs, SessionGapMs = 30 * 60 * 1000, CandidateTtlMs = 14 * DayMs, ReverifyMs = DayMs;
    public const int MinSessions = 3, Cap = 20, CandidateCap = 60, DropFailDays = 3, DropZombies = 2, SpeedKeep = 7;

    public static double Rank(GoldenEntry e, long now)
    {
        var ageDays = Math.Max(now - e.LastOk, 0) / (double)DayMs;
        return e.PosteriorMean * Math.Max(e.MedianSpeed / (e.MedianSpeed + 500), 0.05) * Math.Exp(-Math.Log(2) * ageDays / 14);
    }

    public static List<GoldenEntry> OnPass(List<GoldenEntry> book, string key, string label, string config, double kbps, long now)
    {
        var e = book.FirstOrDefault(x => x.Key == key);
        if (e == null)
        {
            e = new GoldenEntry { Key = key, Label = label, Config = config, FirstSeen = now, LastSession = now };
            book.Add(e);
        }
        else
        {
            if (now - e.LastSession > SessionGapMs) e.Sessions++;
            e.LastSession = now;
            e.Alpha += 1;
            e.Label = label; e.Config = config;
        }
        e.LastOk = now; e.LastCheck = now; e.FailDays = 0; e.Zombies = 0;
        e.Speeds.Add(kbps);
        if (e.Speeds.Count > SpeedKeep) e.Speeds.RemoveAt(0);
        e.Golden = e.Golden || e.Qualifies;
        return Prune(book, now);
    }

    public static List<GoldenEntry> OnFail(List<GoldenEntry> book, string key, long now)
    {
        var e = book.FirstOrDefault(x => x.Key == key);
        if (e == null) return book;
        var day = now / DayMs;
        if (e.LastFailDay != day) { e.FailDays++; e.LastFailDay = day; }
        e.LastCheck = now;
        if (e.FailDays >= DropFailDays) { book.Remove(e); return book; }
        e.Beta += 1;
        return book;
    }

    public static List<GoldenEntry> OnZombie(List<GoldenEntry> book, string key)
    {
        var e = book.FirstOrDefault(x => x.Key == key);
        if (e == null) return book;
        e.Zombies++;
        if (e.Zombies >= DropZombies) book.Remove(e);
        return book;
    }

    public static List<GoldenEntry> Prune(List<GoldenEntry> book, long now)
    {
        var g = book.Where(x => x.Golden).OrderByDescending(x => Rank(x, now)).Take(Cap);
        var c = book.Where(x => !x.Golden && now - x.LastOk <= CandidateTtlMs).OrderByDescending(x => Rank(x, now)).Take(CandidateCap);
        return g.Concat(c).ToList();
    }

    public static List<GoldenEntry> DueForReverify(List<GoldenEntry> book, long now) =>
        book.Where(x => x.Golden && now - x.LastCheck > ReverifyMs).OrderBy(x => x.LastCheck).ToList();
}

/// <summary>Subscription validity: 42 h plus 24 h grace.</summary>
public static class SubscriptionValidity
{
    public const long ValidMs = 42L * 3600 * 1000, GraceMs = 24L * 3600 * 1000;
    public static bool IsFresh(long fetchedAt, long now) => now - fetchedAt <= ValidMs;
    public static bool IsUsable(long fetchedAt, long now) => now - fetchedAt <= ValidMs + GraceMs;
}
