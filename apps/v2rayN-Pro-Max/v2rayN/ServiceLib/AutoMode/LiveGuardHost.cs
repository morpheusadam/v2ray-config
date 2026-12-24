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
            Enabled = () => _g.Enabled && CoreManager.Instance.IsCoreRunning,
            HealthProbe = Probe,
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
            OnDrop = (guid, dead, ms) => Drop(pool, zombies, guid, dead, ms),
            Status = _status,
        });
        _runner.OnConnected();
        _cts = new CancellationTokenSource();
        _net = (_, _) => _runner?.OnNetworkChanged();
        NetworkChange.NetworkAddressChanged += _net;
        _ = _runner.RunAsync(_cts.Token);
    }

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

    private static bool Probe() =>
        ConnectionHandler.GetRealPingTime(LocalProxy(), 6).GetAwaiter().GetResult() > 0;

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
