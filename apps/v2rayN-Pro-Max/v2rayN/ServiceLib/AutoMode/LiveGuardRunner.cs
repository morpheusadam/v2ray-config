namespace ServiceLib.AutoMode;

/// <summary>Everything the runner needs from the outside; all injectable so the logic is testable without a core.</summary>
public sealed class LiveGuardHooks
{
    public required Func<bool> Enabled { get; init; }
    public required Func<bool> HealthProbe { get; init; }
    public required Func<double?> SpeedSample { get; init; }
    public required Func<string?> CurrentGuid { get; init; }
    /// <summary>Candidate profile ids, best first (last-good pool minus zombies); the runner skips the current and recently left ones.</summary>
    public required Func<IReadOnlyList<string>> Candidates { get; init; }
    public required Func<string, bool> SwitchTo { get; init; }
    /// <summary>Called when the live server is judged dead or slow (feeds early-drop demotion and the trash book).</summary>
    public Action<string, bool, long>? OnDrop { get; init; }
    public Action<string>? Status { get; init; }
    public Func<long> Clock { get; init; } = () => Environment.TickCount64;
}

/// <summary>
/// Drives <see cref="LiveGuardLoop"/> against the live core: switches on a dead link (2 strikes) or a big speed drop,
/// gated by <see cref="SwitchGovernor"/>, re-tests right after a network change or a burst of failing hosts.
/// </summary>
public sealed class LiveGuardRunner
{
    public const long AvoidMs = 300_000;
    private readonly LiveGuardHooks _h;
    private readonly HealthHysteresis _hyst = new();
    private readonly SwitchGovernor _gov = new();
    private readonly FailureWindow _fail = new();
    private readonly LiveGuardLoop _loop;
    private readonly List<(string Guid, long At)> _avoid = [];
    private long _lastNudge = long.MinValue / 2, _connectedAt;
    private string? _guid;
    private double _baseline;
    private readonly object _lock = new();

    public LiveGuardRunner(LiveGuardHooks hooks)
    {
        _h = hooks;
        _loop = new LiveGuardLoop(_hyst, _gov, hooks.Clock);
        _connectedAt = hooks.Clock();
        _loop.Rearm();
    }

    public double Gate => _baseline <= 0 ? 0 : Math.Max(30, _baseline * 0.3);
    public string LastStatus { get; private set; } = "";

    /// <summary>Call after every (re)load of the core: a new connection starts a fresh schedule.</summary>
    public void OnConnected()
    {
        lock (_lock)
        {
            _guid = _h.CurrentGuid();
            _connectedAt = _h.Clock();
            _baseline = 0;
            _loop.Rearm();
        }
    }

    /// <summary>Network address changed (Wi-Fi to cable, VPN up/down): test the link now, at most once per 10 s.</summary>
    public bool OnNetworkChanged()
    {
        lock (_lock)
        {
            var now = _h.Clock();
            if (!LiveTiming.MayNudge(_lastNudge, now)) return false;
            _lastNudge = now;
            _loop.Nudge();
            Say("network changed: retesting");
            return true;
        }
    }

    /// <summary>Feed core log lines: 5 distinct hosts failing within 30 s pulls the health probe forward.</summary>
    public bool OnCoreLogLine(string line)
    {
        lock (_lock)
        {
            if (FailureLog.IsAccepted(line)) { _fail.OnSuccess(); return false; }
            var host = FailureLog.FailedHost(line);
            if (host is null) return false;
            var now = _h.Clock();
            if (!_fail.OnFailure(host, now)) return false;
            _loop.Nudge();
            Say("many hosts failing: retesting");
            return true;
        }
    }

    /// <summary>One scheduler step. Returns the action taken (None when idle or disabled).</summary>
    public LiveGuardLoop.Action Step()
    {
        lock (_lock)
        {
            if (!_h.Enabled()) return LiveGuardLoop.Action.None;
            var cur = _h.CurrentGuid();
            if (cur is null) return LiveGuardLoop.Action.None;
            if (cur != _guid) { _guid = cur; _connectedAt = _h.Clock(); _baseline = 0; _loop.Rearm(); }
        }

        // probes run outside the lock (they block on the network)
        double? sample = null;
        var act = _loop.Tick(_h.HealthProbe, () => sample = Sample(), Gate);
        if (act == LiveGuardLoop.Action.None) { Learn(sample); return act; }
        if (act == LiveGuardLoop.Action.Deferred) { Say("switch deferred by governor"); return act; }

        lock (_lock)
        {
            var now = _h.Clock();
            var from = _guid!;
            _avoid.RemoveAll(a => now - a.At > AvoidMs);
            _avoid.Add((from, now));
            _h.OnDrop?.Invoke(from, act == LiveGuardLoop.Action.SwitchDead, now - _connectedAt);
            var next = _h.Candidates().FirstOrDefault(g => g != from && _avoid.All(a => a.Guid != g));
            if (next is null) { Say("no candidate to switch to"); return act; }
            if (_h.SwitchTo(next))
            {
                Say($"{(act == LiveGuardLoop.Action.SwitchDead ? "dead" : "slow")}: switched");
                _guid = next; _connectedAt = now; _baseline = 0; _loop.Rearm();
            }
            return act;
        }
    }

    private double? Sample()
    {
        var s = _h.SpeedSample();
        return s;
    }

    private void Learn(double? s)
    {
        if (s is not double k || k <= 0) return;
        _baseline = _baseline <= 0 ? k : (_baseline * 0.7) + (k * 0.3);
    }

    private void Say(string m)
    {
        LastStatus = m;
        _h.Status?.Invoke(m);
    }

    public async Task RunAsync(CancellationToken ct)
    {
        while (!ct.IsCancellationRequested)
        {
            try { await Task.Run(Step, ct); }
            catch (OperationCanceledException) { break; }
            catch { /* the guard must never take the app down */ }
            try { await Task.Delay(1000, ct); } catch (OperationCanceledException) { break; }
        }
    }
}
