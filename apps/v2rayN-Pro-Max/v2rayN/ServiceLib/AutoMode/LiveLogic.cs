using System.Text.RegularExpressions;

namespace ServiceLib.AutoMode;

/// <summary>Minimal view of a config used by the pure logic.</summary>
public sealed record PoolItem(string Guid, string Protocol, string Network, string Security);

public static class PoolDiversity
{
    public const long DropWindowMs = 30_000, DropTtlMs = 24L * 3600 * 1000;
    public const int DemoteAfter = 2, MaxDropKeys = 64;

    public static bool IsUdp(PoolItem p)
    {
        var pr = p.Protocol.ToLowerInvariant();
        var n = p.Network.ToLowerInvariant();
        return pr is "wireguard" or "hysteria" or "hysteria2" || n is "kcp" or "mkcp" or "quic";
    }

    public static bool IsRealityOrCdn(PoolItem p)
    {
        var s = p.Security.ToLowerInvariant();
        var n = p.Network.ToLowerInvariant();
        if (s == "reality") return true;
        return s == "tls" && n is "ws" or "xhttp" or "splithttp" or "grpc" or "httpupgrade" && !IsUdp(p);
    }

    private static bool IsTcp(PoolItem p) => !IsUdp(p);

    public static int EvictIndex(IReadOnlyList<PoolItem> items, ISet<string> demoted)
    {
        if (items.Count < 2) return 0;
        var order = Enumerable.Range(0, items.Count).ToList();
        var candidates = order.Where(i => demoted.Contains(items[i].Guid)).Concat(order.Where(i => !demoted.Contains(items[i].Guid))).ToList();
        foreach (var i in candidates)
        {
            if (i == items.Count - 1) continue;
            var it = items[i];
            if (IsRealityOrCdn(it) && items.Count(IsRealityOrCdn) == 1) continue;
            if (IsTcp(it) && items.Count(IsTcp) == 1) continue;
            return i;
        }
        return 0;
    }

    /// <summary>Records early drops; returns the guids that should be demoted (>= 2 drops inside 30 s).</summary>
    public sealed class DropTracker
    {
        private readonly Dictionary<string, List<long>> _d = new();
        public bool Record(string guid, long now)
        {
            if (!_d.TryGetValue(guid, out var l)) _d[guid] = l = [];
            l.RemoveAll(t => now - t > DropWindowMs);
            l.Add(now);
            if (_d.Count > MaxDropKeys)
            {
                var old = _d.OrderBy(kv => kv.Value.Count == 0 ? 0 : kv.Value[^1]).First().Key;
                if (old != guid) _d.Remove(old);
            }
            return l.Count >= DemoteAfter;
        }
    }
}

public enum LiveVerdict { Ok, Slow, Zombie }
public enum HardStopAction { Wait, UsePool, Search }

public static class HardStop
{
    public static HardStopAction Decide(long elapsedMs, long hardStopMs, bool anyVerified, int poolFresh, bool poolTried)
    {
        if (anyVerified || elapsedMs < hardStopMs) return HardStopAction.Wait;
        if (poolFresh > 0 && !poolTried) return HardStopAction.UsePool;
        return HardStopAction.Search;
    }
}

public static class LiveCheck
{
    public const int MinTargets = 2;
    public const long MinBytes = 256 * 1024;

    public static LiveVerdict Judge(int targetsOk, long bytes, double kbps, double gateKBps)
    {
        if (targetsOk < MinTargets || bytes < MinBytes) return LiveVerdict.Zombie;
        if (kbps < gateKBps) return LiveVerdict.Slow;
        return LiveVerdict.Ok;
    }
}

public sealed class HealthHysteresis(int failLimit = 2, long holdMs = 30_000, int maxPerHour = 6, double preferRatio = 1.2)
{
    private int _fails;
    private string? _badGuid;
    private int _badStreak;
    private readonly List<long> _switches = [];
    public double PreferRatio { get; } = preferRatio;

    public bool OnHealthVerdict(string guid, bool bad, int badLimit = 2)
    {
        if (!bad) { _badGuid = null; _badStreak = 0; return false; }
        if (_badGuid != guid) { _badGuid = guid; _badStreak = 0; }
        _badStreak++;
        return _badStreak >= badLimit;
    }

    public int ConsecutiveFails => _fails;
    public bool RecheckPending(string guid, int badLimit = 2) => _badGuid == guid && _badStreak >= 1 && _badStreak < badLimit;

    public bool OnHealth(bool ok)
    {
        if (ok) { _fails = 0; return false; }
        _fails++;
        return _fails >= failLimit;
    }

    public static bool OnSpeed(double kbps, double gate) => kbps < gate;

    public bool MayPrefer(double live, double other, long now, double? ratio = null)
    {
        var r = ratio ?? PreferRatio;
        if (other < live * r || other <= 0) return false;
        if (_switches.Count > 0 && now - _switches[^1] < holdMs) return false;
        _switches.RemoveAll(t => now - t > 3_600_000);
        return _switches.Count < maxPerHour;
    }

    public void RecordSwitch(long now)
    {
        _switches.RemoveAll(t => now - t > 3_600_000);
        _switches.Add(now);
        _fails = 0; _badGuid = null; _badStreak = 0;
    }
}

public static class FirstWave
{
    public static List<string> Order(IEnumerable<string> manual, IEnumerable<string> lastGood, IEnumerable<string> rest) =>
        manual.Concat(lastGood).Concat(rest).Distinct().ToList();
}

public static class LiveTiming
{
    public const long HealthMs = 30_000, HardRecheckMs = 6_000, BadRecheckMs = 45_000, NudgeMinGapMs = 10_000;
    public static bool MayNudge(long lastNudgeAt, long now) => now - lastNudgeAt >= NudgeMinGapMs;
    public static long NudgedHealthAt(long nextHealthAt, long now, long holdUntil) => Math.Max(Math.Min(nextHealthAt, now), holdUntil);
    public static bool CountsAsEarlyDrop(LiveVerdict v) => v != LiveVerdict.Slow;
    public static long NextHealthDelay(int consecutiveFails) => consecutiveFails > 0 ? HardRecheckMs : HealthMs;
    public static long HardFailBudgetMs(long probeCapMs) => HealthMs + probeCapMs + HardRecheckMs + probeCapMs;
}

/// <summary>Hiddify-style failing-host burst detector: 5 distinct hosts failing within 30 s triggers a recheck.</summary>
public sealed class FailureWindow
{
    public const long WindowMs = 30_000, CooldownMs = 60_000;
    public const int MinHosts = 5, MaxTracked = 32;
    private readonly List<(string Host, long At)> _e = [];
    private long _lastTrigger = long.MinValue / 2;

    public bool OnFailure(string host, long now)
    {
        var h = host.Trim().ToLowerInvariant();
        if (h.Length == 0) return false;
        _e.RemoveAll(x => now - x.At > WindowMs);
        _e.Add((h, now));
        while (_e.Count > MaxTracked) _e.RemoveAt(0);
        if (_e.Select(x => x.Host).Distinct().Count() < MinHosts) return false;
        if (now - _lastTrigger < CooldownMs) return false;
        _lastTrigger = now;
        _e.Clear();
        return true;
    }

    public void OnSuccess() => _e.Clear();
}

public static partial class FailureLog
{
    [GeneratedRegex(@"failed.*?(?:tcp|udp):(\[[0-9a-fA-F:]+\]|[^\s:\]>]+):\d+", RegexOptions.IgnoreCase)]
    private static partial Regex FailedRe();

    [GeneratedRegex(@"\baccepted\s+(?:tcp|udp):", RegexOptions.IgnoreCase)]
    private static partial Regex AcceptedRe();

    public static string? FailedHost(string line)
    {
        if (!line.Contains("failed", StringComparison.OrdinalIgnoreCase)) return null;
        var m = FailedRe().Match(line);
        return m.Success ? m.Groups[1].Value : null;
    }

    public static bool IsAccepted(string line) => AcceptedRe().IsMatch(line);
}

public enum SwitchKind { Stay, Switch }

/// <summary>Traffic-based smart switch: sustained stall or slow-vs-reference for 8 samples.</summary>
public sealed class SmartSwitch(double slowFraction = 0.25)
{
    public const double RequestFloorBps = 2000, StallFloorBps = 4000;
    public const int BadSamplesToSwitch = 8, MaxSwitchesPerHour = 4;
    public const long CooldownMs = 45_000;
    private int _bad;
    private long _lastSwitch = long.MinValue / 2;
    private readonly List<long> _sw = [];

    public double ReferenceMbps { get; set; }
    public double SlowFloorMbps => ReferenceMbps <= 0 ? 0 : ReferenceMbps * slowFraction;

    private bool CanSwitch(long now)
    {
        if (now - _lastSwitch < CooldownMs) return false;
        _sw.RemoveAll(t => now - t > 3_600_000);
        return _sw.Count < MaxSwitchesPerHour;
    }

    public SwitchKind OnSample(double upBps, double downBps, long now)
    {
        if (!CanSwitch(now)) { _bad = 0; return SwitchKind.Stay; }
        if (upBps < RequestFloorBps) { _bad = 0; return SwitchKind.Stay; }
        var stalled = downBps < StallFloorBps;
        var slow = SlowFloorMbps > 0 && downBps / 1048576.0 < SlowFloorMbps;
        if (!stalled && !slow) { _bad = 0; return SwitchKind.Stay; }
        _bad++;
        if (_bad >= BadSamplesToSwitch)
        {
            _bad = 0;
            _lastSwitch = now;
            _sw.Add(now);
            return SwitchKind.Switch;
        }
        return SwitchKind.Stay;
    }

    public void Reset(long now) { _bad = 0; _lastSwitch = now; }
}

/// <summary>At most one automatic switch per 20 s; 3 automatic switches in 2 min pause automatic switching for 2 min.</summary>
public sealed class SwitchGovernor(long minGapMs = 20_000, int burstN = 3, long burstWindowMs = 120_000, long pauseMs = 120_000)
{
    private long _lastAt = -1, _pausedUntil;
    private readonly List<long> _auto = [];
    public enum Result { Allow, Defer, Paused }

    public Result Decide(bool manual, long now)
    {
        if (manual) return Result.Allow;
        if (now < _pausedUntil) return Result.Paused;
        if (_lastAt >= 0 && now - _lastAt < minGapMs) return Result.Defer;
        return Result.Allow;
    }

    public void RecordSwitch(bool manual, long now)
    {
        _lastAt = now;
        if (manual) { _auto.Clear(); _pausedUntil = 0; return; }
        _auto.RemoveAll(t => now - t > burstWindowMs);
        _auto.Add(now);
        if (_auto.Count >= burstN) { _pausedUntil = now + pauseMs; _auto.Clear(); }
    }
}
