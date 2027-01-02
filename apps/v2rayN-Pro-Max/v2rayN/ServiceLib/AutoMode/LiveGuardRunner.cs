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
    /// <summary>A longer look at a server that failed its probes; true = it still carries data.</summary>
    public Func<bool>? Confirm { get; init; }
    /// <summary>A real request through a candidate before moving to it.</summary>
    public Func<string, bool>? Verify { get; init; }
    public Func<LineState> Line { get; init; } = () => LineState.Open;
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
    private readonly HashSet<string> _failed = []; // did not answer in this search for a new server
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
            if (cur != _guid) { _guid = cur; _failed.Clear(); _connectedAt = _h.Clock(); _baseline = 0; _loop.Rearm(); }
        }

        // probes run outside the lock (they block on the network)
        double? sample = null;
        // Everything that excuses the server is asked before the governor counts a switch.
        var act = _loop.Tick(
            () => _h.HealthProbe() || (_hyst.ConsecutiveFails > 0 && Excused()),
            () => (sample = Sample()) < Gate && _h.Line() != LineState.Open ? null : sample,
            Gate);
        if (act == LiveGuardLoop.Action.None) { Learn(sample); return act; }
        if (act == LiveGuardLoop.Action.Deferred) { Say("switch deferred by governor"); return act; }

        var leaving = _guid;
        var tries = _h.Candidates().Where(g => g != leaving && !Avoided(g) && !_failed.Contains(g)).Take(3).ToList();
        var next = tries.FirstOrDefault(g => _h.Verify?.Invoke(g) ?? true);
        // The next round goes on with the candidates after these; at the end of the list it starts over.
        if (next is null && tries.Count == 3) _failed.UnionWith(tries);
        else _failed.Clear();

        lock (_lock)
        {
            var now = _h.Clock();
            var from = _guid!;
            if (from != leaving || _h.CurrentGuid() != from) return LiveGuardLoop.Action.None; // the user moved meanwhile
            if (next is null) { Say("no candidate to switch to"); return act; }
            _avoid.RemoveAll(a => now - a.At > AvoidMs);
            _avoid.Add((from, now));
            // On a cut most failures are the line's: rest the server, do not put it in the trash book.
            if (_h.Line() == LineState.Open) _h.OnDrop?.Invoke(from, act == LiveGuardLoop.Action.SwitchDead, now - _connectedAt);
            if (_h.SwitchTo(next))
            {
                Say($"{(act == LiveGuardLoop.Action.SwitchDead ? "dead" : "slow")}: switched");
                _guid = next; _connectedAt = now; _baseline = 0; _loop.Rearm();
            }
            return act;
        }
    }

    /// <summary>A dead line kills every server alike, and a server that still carries data is not dead.</summary>
    private bool Excused()
    {
        if (_h.Line() == LineState.Offline)
        {
            Say("no internet: waiting");
            LinkStatus.Set(LinkState.NoAnswer);
            return true;
        }
        if (_h.Confirm?.Invoke() != true) return false;
        Say("slow answer, still working");
        return true;
    }

    private bool Avoided(string guid)
    {
        lock (_lock) return _avoid.Any(a => a.Guid == guid && _h.Clock() - a.At <= AvoidMs);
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
