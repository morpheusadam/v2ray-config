namespace ServiceLib.AutoMode;

/// <summary>
/// Runs <see cref="StableLine"/> for the app: a helper core gives every server its own local port, and the line
/// shows up as one ordinary SOCKS server. It is on exactly while that server is the selected one, so the main
/// core, the system proxy and TUN need no special case.
/// </summary>
public sealed class StableLineHost
{
    public const string ProfileId = "stable-line";
    private const string Remarks = "⚡ Stable line";
    private const int MaxServers = 24;
    public static StableLineHost Instance { get; } = new();

    private readonly SemaphoreSlim _gate = new(1, 1);
    private StableLine? _line;
    private List<ProcessService> _cores = [];
    private HashSet<string> _keys = [];
    private readonly List<List<ProcessService>> _retiring = []; // old cores that still carry open connections

    public bool IsOn => _line is not null;

    /// <summary>Server names the helper cores look up; TUN must not send those lookups through the line itself.</summary>
    public HashSet<string> Names { get; private set; } = [];

    public static bool IsSelected(Config config) => config.IndexId == ProfileId;

    /// <summary>Call before the main core loads: starts the line when it is the selected server, stops it when not.</summary>
    public async Task SyncAsync(Config config)
    {
        if (!IsSelected(config))
        {
            await StopAsync();
        }
        else if (_line is null)
        {
            await StartAsync(config);
        }
    }

    /// <summary>Starts the line or gives it the current servers. False when there is no server to use.</summary>
    public async Task<bool> StartAsync(Config config)
    {
        await _gate.WaitAsync();
        try
        {
            var servers = await PickAsync();
            var keys = servers.Select(KeyOf).ToHashSet();
            if (servers.Count == 0 || (_line is not null && keys.SetEquals(_keys)))
            {
                return servers.Count > 0;
            }

            // The new core comes up first, then new connections move; open ones finish on the old core.
            var (cores, ports) = await StartCoresAsync(servers);
            if (ports.Count == 0)
            {
                await StopCoresAsync(cores);
                return false;
            }
            var oldCores = _cores;
            var oldPorts = _line?.Servers.Select(s => s.Port).ToHashSet() ?? [];
            (_cores, _keys) = (cores, keys);
            Names = servers.Select(p => p.Address).Where(Utils.IsDomain).ToHashSet();
            if (_line is null)
            {
                _line = new StableLine();
                _line.SetServers(ports);
                await SaveProfileAsync(config, _line.Start());
                _ = WatchAsync(_line);
            }
            else
            {
                _line.SetServers(ports);
                lock (_retiring)
                {
                    _retiring.Add(oldCores);
                }
                _ = RetireAsync(_line, oldCores, oldPorts);
            }
            NoticeManager.Instance.SendMessageEx($"Stable line: {ports.Count} servers behind one local port.");
            return true;
        }
        finally
        {
            _gate.Release();
        }
    }

    public async Task StopAsync()
    {
        await _gate.WaitAsync();
        try
        {
            _line?.Dispose();
            _line = null;
            _keys = [];
            await StopCoresAsync(_cores);
            _cores = [];
            List<List<ProcessService>> old;
            lock (_retiring)
            {
                old = [.. _retiring];
                _retiring.Clear();
            }
            foreach (var cores in old)
            {
                await StopCoresAsync(cores);
            }
        }
        finally
        {
            _gate.Release();
        }
    }

    /// <summary>The line probes its servers itself; the live guard, which reports for a single server, rests meanwhile.</summary>
    private async Task WatchAsync(StableLine line)
    {
        while (ReferenceEquals(_line, line))
        {
            await Task.Delay(10_000);
            var all = line.Servers;
            if (!ReferenceEquals(_line, line))
            {
                return;
            }
            if (!CoreManager.Instance.IsCoreAlive)
            {
                LinkStatus.Set(LinkState.NoAnswer);
            }
            else if (all.Any(s => s.Alive))
            {
                LinkStatus.Report((int)(1000 * all.Where(s => s.Alive).Min(s => s.Seconds)));
            }
            else if (all.All(s => s.Fails > 0))
            {
                LinkStatus.Set(LinkState.NoAnswer);
            }
        }
    }

    /// <summary>The last good servers and the verified ones first, then the national list; the same server under two names counts once.</summary>
    private static async Task<List<ProfileItem>> PickAsync()
    {
        var top = await AppManager.Instance.ProfileItems(AutoModeService.TopGroupId) ?? [];
        var national = await AppManager.Instance.ProfileItems(NationalFeed.GroupId) ?? [];
        var good = ConnectState.Pool((await AutoModeSourceManager.Instance.GetStore()).Guard).Snapshot().Select(t => t.Guid).ToList();
        var saved = await AppManager.Instance.GetProfileItemsByIndexIdsAsMap(good);
        return good.Where(saved.ContainsKey).Select(id => saved[id]).Concat(top).Concat(national)
            .Where(p => p.ConfigType != EConfigType.Custom && !p.ConfigType.IsComplexType() && p.Port > 0)
            .DistinctBy(KeyOf).Take(MaxServers).ToList();
    }

    private static string KeyOf(ProfileItem p) => $"{p.ConfigType}|{p.Address}|{p.Port}|{p.Password}";

    private static async Task<(List<ProcessService>, List<(string, int)>)> StartCoresAsync(List<ProfileItem> servers)
    {
        var cores = new List<ProcessService>();
        var ports = new List<(string, int)>();
        var items = servers.Select((p, i) => new ServerTestItem
        {
            IndexId = p.IndexId,
            Address = p.Address,
            Port = p.Port,
            ConfigType = p.ConfigType,
            QueueNum = i,
            Profile = p,
            CoreType = AppManager.Instance.GetCoreType(p, p.ConfigType),
        }).ToList();
        foreach (var group in items.GroupBy(t => t.CoreType == ECoreType.sing_box))
        {
            var list = group.ToList();
            var core = await CoreManager.Instance.LoadCoreConfigSpeedtest(list);
            if (core is null)
            {
                continue;
            }
            cores.Add(core);
            ports.AddRange(list.Where(t => t.AllowTest).Select(t => (KeyOf(t.Profile), t.Port)));
            await Task.Delay(1000); // the wait the speed test gives a fresh core; the next core then sees these ports as taken
        }
        return (cores, ports);
    }

    private async Task RetireAsync(StableLine line, List<ProcessService> cores, HashSet<int> ports)
    {
        for (var i = 0; i < 600 && line.Uses(ports); i++)
        {
            await Task.Delay(1000);
        }
        lock (_retiring)
        {
            if (!_retiring.Remove(cores))
            {
                return; // StopAsync took them
            }
        }
        await StopCoresAsync(cores);
    }

    private static async Task StopCoresAsync(List<ProcessService> cores)
    {
        foreach (var core in cores)
        {
            try
            {
                await core.StopAsync();
                core.Dispose();
            }
            catch (Exception ex)
            {
                Logging.SaveLog("StableLine", ex);
            }
        }
    }

    private static async Task SaveProfileAsync(Config config, int port)
    {
        var p = await AppManager.Instance.GetProfileItem(ProfileId)
                ?? new ProfileItem { IndexId = ProfileId, Subid = string.Empty };
        (p.ConfigType, p.Remarks, p.Address, p.Port) = (EConfigType.SOCKS, Remarks, Global.Loopback, port);
        await SQLiteHelper.Instance.ReplaceAsync(p);
    }
}
