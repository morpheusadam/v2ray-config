using System.Threading.Channels;
using System.Net;
using System.Reactive.Concurrency;
using ServiceLib.AutoMode;

namespace ServiceLib.ViewModels;

/// <summary>A proxy that answered: how fast, and when that was.</summary>
public sealed record TgRow(TgFeed.Good Good, bool Now)
{
    public string Server => $"{Good.Proxy.Host}:{Good.Proxy.Port}";
    public string Detail => $"{Good.Ms} ms, {(Now ? "tested" : "last answer")} {DateTimeOffset.FromUnixTimeMilliseconds(Good.At).ToLocalTime():dd MMM HH:mm}";
    public string Link => Good.Proxy.Link;
}

/// <summary>Telegram proxies that answer from this line, tested without the VPN because Telegram will use them without it.</summary>
public class TelegramProxyViewModel : MyReactiveObject
{
    private const int AtOnce = 12;
    private const int Enough = 40;
    private readonly object _lock = new();
    private CancellationTokenSource _run = new();
    private List<TgRow> _rows = [];
    private int _tested;
    private int _total;

    [Reactive] public IReadOnlyList<TgRow> Rows { get; set; } = [];
    [Reactive] public string Summary { get; set; } = string.Empty;
    public ReactiveCommand<Unit, Unit> TestCmd { get; }

    public TelegramProxyViewModel()
    {
        TestCmd = ReactiveCommand.Create(() => { _ = StartAsync(); });
    }

    public void Stop() => _run.Cancel();

    /// <summary>A new press replaces the old run. What answered last time stays on top until it has been asked again.</summary>
    public async Task StartAsync()
    {
        _run.Cancel();
        var run = _run = new CancellationTokenSource();
        var saved = TgFeed.LoadGood();
        lock (_lock)
        {
            _rows = saved.Select(g => new TgRow(g, false)).ToList();
            (_tested, _total) = (0, 0);
        }
        try
        {
            await Task.Run(() => RunAsync(saved.Select(g => g.Proxy), run.Token));
        }
        catch (OperationCanceledException)
        {
        }
        catch (Exception ex)
        {
            Logging.SaveLog(nameof(TelegramProxyViewModel), ex);
        }
        if (run == _run)
        {
            Show(run.Token, "done");
        }
    }

    private async Task RunAsync(IEnumerable<TgProxy> first, CancellationToken ct)
    {
        var queue = Channel.CreateUnbounded<TgProxy>();
        var seen = new HashSet<TgProxy>();
        void Add(IEnumerable<TgProxy> list)
        {
            foreach (var p in list.Where(seen.Add))
            {
                Interlocked.Increment(ref _total);
                queue.Writer.TryWrite(p);
            }
        }
        Add(first);
        Add(TgFeed.Load()?.List ?? []);
        Show(ct);
        var newer = Task.Run(async () =>
        {
            Add(await TgFeed.RefreshAsync(async u => await new DownloadService().TryDownloadString(u, false, string.Empty)
                ?? (CoreManager.Instance.IsCoreRunning ? await new DownloadService().TryDownloadString(u, true, string.Empty) : null)) ?? []);
        }, ct).ContinueWith(_ => queue.Writer.TryComplete(), TaskScheduler.Default);

        await Task.WhenAll(Enumerable.Range(0, AtOnce).Select(async _ =>
        {
            await foreach (var p in queue.Reader.ReadAllAsync(ct))
            {
                if (_rows.Count(r => r.Now) >= Enough)
                {
                    return;
                }
                var ms = await TestAsync(p, ct);
                ct.ThrowIfCancellationRequested();
                lock (_lock)
                {
                    _tested++;
                    var rest = _rows.Where(r => r.Good.Proxy != p);
                    _rows = (ms is { } v ? rest.Append(new TgRow(new(p, v, ConnectState.NowMs), true)) : rest)
                        .OrderBy(r => r.Now ? 0 : 1).ThenBy(r => r.Good.Ms).ToList();
                    if (ms is not null)
                    {
                        TgFeed.SaveGood(_rows.Select(r => r.Good));
                    }
                }
                Show(ct);
            }
        }));
    }

    private void Show(CancellationToken ct, string state = "testing")
    {
        List<TgRow> rows;
        string text;
        lock (_lock)
        {
            rows = _rows;
            var now = rows.Count(r => r.Now);
            text = state == "done" && now == 0
                ? $"None of {_tested} proxies answers from this line right now."
                : $"{now} answer, {_tested} of {_total} tested{(state == "done" ? "." : "...")}";
        }
        RxSchedulers.MainThreadScheduler.Schedule(() =>
        {
            if (!ct.IsCancellationRequested)
            {
                (Rows, Summary) = (rows, text);
            }
        });
    }

    private static async Task<int?> TestAsync(TgProxy p, CancellationToken ct)
    {
        try
        {
            var address = (await Dns.GetHostAddressesAsync(p.Host, ct).WaitAsync(TimeSpan.FromSeconds(5), ct)).FirstOrDefault();
            return address is not null && TgProxy.IsPublic(address) ? await TgProbe.PingAsync(p, address, TimeSpan.FromSeconds(8), ct) : null;
        }
        catch (Exception) when (!ct.IsCancellationRequested)
        {
            return null;
        }
    }
}
