using System.Net.NetworkInformation;

namespace ServiceLib.AutoMode;

public enum LineState { Open, Cut, Offline }

/// <summary>Tells a national-internet day from a dead line, so that a good server is not blamed for either.</summary>
public static class LineLook
{
    private static readonly string[] _abroad = ["https://www.debian.org/", "https://example.com/", "https://www.kernel.org/"];
    private static readonly string[] _home = ["https://www.aparat.com/", "https://www.digikala.com/", "https://soft98.ir/"];
    private static (LineState State, long At)? _last;

    /// <summary>Direct requests only; the answer is kept for a minute, "offline" for a moment only: the line may be back at the next press. In TUN mode "direct" still goes through the tunnel, so: Open.</summary>
    public static async Task<LineState> LookAsync(Config config)
    {
        if (!NetworkInterface.GetIsNetworkAvailable())
        {
            return LineState.Offline;
        }
        if (config.TunModeItem.EnableTun)
        {
            return LineState.Open;
        }
        if (_last is { } l && Environment.TickCount64 - l.At < (l.State == LineState.Offline ? 3_000 : 60_000))
        {
            return l.State;
        }
        var state = await JudgeAsync(Answers);
        _last = (state, Environment.TickCount64);
        return state;
    }

    public static async Task<LineState> JudgeAsync(Func<string, Task<bool>> answers)
    {
        async Task<bool> Any(string[] urls)
        {
            var open = urls.Select(answers).ToList();
            while (open.Count > 0)
            {
                var done = await Task.WhenAny(open);
                if (await done)
                {
                    return true;
                }
                open.Remove(done);
            }
            return false;
        }
        var home = Any(_home);
        return await Any(_abroad) ? LineState.Open : await home ? LineState.Cut : LineState.Offline;
    }

    private static async Task<bool> Answers(string url)
    {
        try
        {
            using var client = new HttpClient(new SocketsHttpHandler { UseProxy = false }) { Timeout = TimeSpan.FromSeconds(3) };
            using var r = await client.GetAsync(url, HttpCompletionOption.ResponseHeadersRead);
            return true;
        }
        catch (Exception)
        {
            return false;
        }
    }
}
