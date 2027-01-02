using System.Net;
using System.Net.NetworkInformation;

namespace ServiceLib.AutoMode;

/// <summary>Binds <see cref="LiveGuardRunner"/> to the real core: local socks probe, last-good pool, default-server switch + reload.</summary>
public sealed class LiveGuardHost
{
    public const string SpeedUrl = "https://speed.cloudflare.com/__down?bytes=1500000";
    private readonly Config _config;
    private readonly Func<Task> _reload;
    private readonly Action<string> _status;
    private LiveGuardRunner? _runner;
    private CancellationTokenSource? _cts;
    private LiveGuardSettings _g = new();
    private NetworkAddressChangedEventHandler? _net;
    private static long _down;
    private SpeedtestService? _speedtest;

    public LiveGuardHost(Config config, Func<Task> reload, Action<string> status)
    {
        _config = config;
        _reload = reload;
        _status = status;
    }

    public bool IsRunning => _runner is not null;

    /// <summary>Start (or just re-arm) the guard after the core came up.</summary>
    public async Task OnCoreStarted()
    {
        _g = (await AutoModeSourceManager.Instance.GetStore()).Guard;
        if (_runner is not null) { _runner.OnConnected(); return; }
        var pool = ConnectState.Pool(_g);
        var zombies = ConnectState.Zombies(_g);
        _runner = new LiveGuardRunner(new LiveGuardHooks
        {
            Enabled = () => _g.Enabled && CoreManager.Instance.IsCoreRunning && !AutoModeService.IsRunning && !StableLineHost.IsSelected(_config),
            HealthProbe = () => Probe(),
            SpeedSample = SpeedSample,
            CurrentGuid = () => _config.IndexId.IsNullOrEmpty() ? null : _config.IndexId,
            Candidates = () => pool.Fresh().Select(i => i.Guid)
                .Where(g => g.IsNotEmpty() && !IsZombie(zombies, g)).ToList(),
            SwitchTo = g =>
            {
                if (ConfigHandler.SetDefaultServerIndex(_config, g).GetAwaiter().GetResult() != 0) return false;
                _ = _reload();
                return true;
            },
            Confirm = Confirm,
            Verify = Verify,
            Line = () => LineLook.LookAsync(_config).GetAwaiter().GetResult(),
            OnDrop = (guid, dead, ms) => Drop(pool, zombies, guid, dead, ms),
            Status = _status,
        });
        _runner.OnConnected();
        _cts = new CancellationTokenSource();
        _net = (_, _) => _runner?.OnNetworkChanged();
        NetworkChange.NetworkAddressChanged += _net;
        _ = _runner.RunAsync(_cts.Token);
    }

    /// <summary>Bytes the user's own traffic just received through the proxy (only when statistics are on).</summary>
    public void OnTraffic(long down) => Interlocked.Add(ref _down, down);

    public void OnCoreLog(string line) => _runner?.OnCoreLogLine(line);

    public void Stop()
    {
        if (_net is not null) NetworkChange.NetworkAddressChanged -= _net;
        _net = null;
        _cts?.Cancel();
        _cts = null;
        _runner = null;
    }

    private static WebProxy LocalProxy() =>
        new($"socks5://{Global.Loopback}:{AppManager.Instance.GetLocalPort(EInboundProtocol.socks)}");

    /// <summary>On a cut a working server may need many seconds for its first answer.</summary>
    public static bool IsAlive()
    {
        var cut = LineLook.LookAsync(AppManager.Instance.Config).GetAwaiter().GetResult() == LineState.Cut;
        return cut ? Probe(15, 12) || Probe(15, 12) : Probe() || Probe();
    }

    /// <summary>Bytes that came in through the server in use since the program started.</summary>
    public static long Received => Interlocked.Read(ref _down);

    /// <summary>One short look, for a moment when a working server is already at hand.</summary>
    public static bool AnswersNow() => Probe(6, 5);

    private static bool Probe(int total = 6, int connect = 3)
    {
        var ms = ConnectionHandler.GetRealPingTime(LocalProxy(), total, connect).GetAwaiter().GetResult();
        if (ms > 0)
        {
            LinkStatus.Report(ms);
        }
        return ms > 0;
    }

    /// <summary>Two failed probes are not death: data that still arrives, for the user or for a test download, is life.</summary>
    private bool Confirm()
    {
        var cut = LineLook.LookAsync(_config).GetAwaiter().GetResult() == LineState.Cut;
        var before = Interlocked.Read(ref _down);
        var got = Receives(SpeedUrl, 32 * 1024, TimeSpan.FromSeconds(cut ? 20 : 4)).GetAwaiter().GetResult();
        var alive = got || (cut && Interlocked.Read(ref _down) - before >= 96 * 1024);
        LinkStatus.Set(alive ? LinkState.Slow : LinkState.NoAnswer);
        return alive;
    }

    private static async Task<bool> Receives(string url, int bytes, TimeSpan limit)
    {
        try
        {
            using var cts = new CancellationTokenSource(limit);
            using var client = new HttpClient(new SocketsHttpHandler { Proxy = LocalProxy(), UseProxy = true });
            using var r = await client.GetAsync(url, HttpCompletionOption.ResponseHeadersRead, cts.Token);
            await using var s = await r.Content.ReadAsStreamAsync(cts.Token);
            var buf = new byte[8192];
            int n;
            while (r.IsSuccessStatusCode && bytes > 0 && (n = await s.ReadAsync(buf, cts.Token)) > 0)
            {
                bytes -= n;
            }
            return bytes <= 0;
        }
        catch (Exception)
        {
            return false;
        }
    }

    private bool Verify(string guid)
    {
        var p = AppManager.Instance.GetProfileItem(guid).GetAwaiter().GetResult();
        if (p is null)
        {
            return false;
        }
        _speedtest ??= new SpeedtestService(_config, _ => Task.CompletedTask);
        _speedtest.Patient = LineLook.LookAsync(_config).GetAwaiter().GetResult() == LineState.Cut;
        _speedtest.RunAwaitableAsync(ESpeedActionType.Realping, [p]).GetAwaiter().GetResult();
        return ProfileExManager.Instance.GetProfileExs().GetAwaiter().GetResult().Any(t => t.IndexId == guid && t.Delay > 0);
    }

    private static double? SpeedSample()
    {
        try
        {
            using var cts = new CancellationTokenSource(TimeSpan.FromSeconds(15));
            using var client = new HttpClient(new SocketsHttpHandler { Proxy = LocalProxy(), UseProxy = true, ConnectTimeout = TimeSpan.FromSeconds(4) });
            var sw = System.Diagnostics.Stopwatch.StartNew();
            var bytes = client.GetByteArrayAsync(SpeedUrl, cts.Token).GetAwaiter().GetResult();
            sw.Stop();
            return bytes.Length < LiveCheck.MinBytes ? null : bytes.Length / 1024.0 / Math.Max(0.05, sw.Elapsed.TotalSeconds);
        }
        catch { return null; }
    }

    private static bool IsZombie(ZombieGuard z, string guid)
    {
        var p = AppManager.Instance.GetProfileItem(guid).GetAwaiter().GetResult();
        return p is null || p.Port <= 0 || z.IsBlocked(p.Address, p.Port, p.Sni, p.Password);
    }

    private static void Drop(LastGoodPool pool, ZombieGuard zombies, string guid, bool dead, long connectedMs)
    {
        if (!dead) return;
        var it = pool.Snapshot().FirstOrDefault(i => i.Guid == guid);
        if (it is not null) pool.NoteEarlyDrop(it.Key, it.Protocol, it.Network, connectedMs);
        var p = AppManager.Instance.GetProfileItem(guid).GetAwaiter().GetResult();
        if (p is not null) zombies.Mark(p.Address, p.Port, p.Sni, p.Password, ZombieReason.DeadAfterConnect);
    }
}
