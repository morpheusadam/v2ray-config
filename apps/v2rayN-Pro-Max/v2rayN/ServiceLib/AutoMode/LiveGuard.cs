using System.Text.Json;

namespace ServiceLib.AutoMode;

/// <summary>JSON-file backed store for the learning layers (bounded by the layers' own caps).</summary>
public sealed class FileKv : IKv
{
    private readonly string _path;
    private readonly Dictionary<string, string> _d;
    private readonly object _lock = new();

    public FileKv(string path)
    {
        _path = path;
        try { _d = File.Exists(path) ? JsonSerializer.Deserialize<Dictionary<string, string>>(File.ReadAllText(path)) ?? new() : new(); }
        catch { _d = new(); }
    }

    public string? Get(string key) { lock (_lock) return _d.TryGetValue(key, out var v) ? v : null; }
    public void Put(string key, string value) { lock (_lock) { _d[key] = value; Save(); } }
    public void Remove(string key) { lock (_lock) { if (_d.Remove(key)) Save(); } }

    private void Save()
    {
        try
        {
            Directory.CreateDirectory(Path.GetDirectoryName(_path)!);
            var tmp = _path + ".tmp";
            File.WriteAllText(tmp, JsonSerializer.Serialize(_d));
            File.Move(tmp, _path, true);
        }
        catch { /* learning is best effort */ }
    }
}

/// <summary>Settings for the Auto Mode live guard; everything defaults on.</summary>
public sealed class LiveGuardSettings
{
    public bool Enabled { get; set; } = true;
    public bool ConnectFirst { get; set; } = true;
    public bool UseFeed { get; set; } = true;
    public bool TrashZombies { get; set; } = true;
    public bool UpdateNotice { get; set; } = true;
    public int PoolSize { get; set; } = 6;
    public int ConnectBudgetSec { get; set; } = 20;
    public bool NationalMode { get; set; }
    public bool CleanIpScan { get; set; } = true;
    public BrainSwitches Brain { get; set; } = new();

    public int ClampedPool => Math.Clamp(PoolSize, 3, 10);
}

/// <summary>
/// Live guard loop with injected probes (so it is testable without a core): health probe every 30 s (6 s after a failure),
/// two strikes switch, a speed sample every 5 min against the learned gate, optional prefer-better switch.
/// </summary>
public sealed class LiveGuardLoop(HealthHysteresis hyst, SwitchGovernor governor, Func<long> clock)
{
    public const long SpeedMs = 300_000;
    private long _nextHealth, _nextSpeed;

    public enum Action { None, SwitchDead, SwitchSlow, Deferred }

    /// <summary>Pull the next health probe forward (network change, failing-host burst); never before <paramref name="holdUntil"/>.</summary>
    public void Nudge(long holdUntil = 0) => _nextHealth = LiveTiming.NudgedHealthAt(_nextHealth, clock(), holdUntil);

    /// <summary>Restart the schedule after a switch or reconnect (first probe after one health period).</summary>
    public void Rearm()
    {
        var now = clock();
        _nextHealth = now + LiveTiming.HealthMs;
        _nextSpeed = now + SpeedMs;
    }

    public Action Tick(Func<bool> healthProbe, Func<double?> speedSampleKBps, double gateKBps)
    {
        var now = clock();
        if (now >= _nextHealth)
        {
            var ok = healthProbe();
            var dead = hyst.OnHealth(ok);
            _nextHealth = now + LiveTiming.NextHealthDelay(hyst.ConsecutiveFails);
            if (dead) return Gate(now, Action.SwitchDead);
        }
        if (now >= _nextSpeed)
        {
            _nextSpeed = now + SpeedMs;
            var s = speedSampleKBps();
            if (s is double k && HealthHysteresis.OnSpeed(k, gateKBps)) return Gate(now, Action.SwitchSlow);
        }
        return Action.None;
    }

    private Action Gate(long now, Action a)
    {
        var d = governor.Decide(false, now);
        if (d != SwitchGovernor.Result.Allow) return Action.Deferred;
        governor.RecordSwitch(false, now);
        hyst.RecordSwitch(now);
        return a;
    }
}
