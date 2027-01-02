namespace ServiceLib.AutoMode;

/// <summary>
/// The published list for a national-internet day (`app/national.json`). A copy ships with the app and every
/// newer one is kept, because on the day it is needed GitHub is the first thing to go.
/// </summary>
public static class NationalFeed
{
    public const string GroupId = "automode-national";
    public const string GroupRemarks = "National list";
    private const string Name = "national.json";
    private const string Raw = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/app/";
    private const string Cdn = "https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/app/";
    private const string CacheKey = "national.cache";
    private const string MirrorsKey = "national.mirrors";

    /// <summary>The newest copy on this PC: the last download or the one shipped with the app.</summary>
    public static RemoteFeed.Parsed? Load() =>
        Newest(Dated(ConnectState.Kv.Get(CacheKey)), EmbedUtils.GetEmbedText("ServiceLib.Sample.national_json"));

    /// <summary>A stored copy dated in the future is dropped; the shipped one always counts, whatever the clock says.</summary>
    public static string? Dated(string? body, long? now = null) =>
        RemoteFeed.Parse(body) is { } f && FromTheFuture(f, now) ? null : body;

    public static RemoteFeed.Parsed? Newest(params string?[] copies) =>
        copies.Select(RemoteFeed.Parse).Where(f => f?.Top.Count > 0).MaxBy(f => f!.UpdatedMs);

    /// <summary>Downloads a newer copy when one is due. <paramref name="get"/> never has to succeed.</summary>
    public static async Task<RemoteFeed.Parsed?> RefreshAsync(Func<string, Task<string?>> get)
    {
        var have = Load();
        if (!RemoteFeed.ShouldRefetch(have, ConnectState.NowMs))
        {
            return have;
        }
        var body = await FirstGood(Routes(ConnectState.Kv.Get(MirrorsKey), BuiltInMirror), get, b => IsNewer(b, have), TimeSpan.FromSeconds(5));
        if (body is null)
        {
            return have;
        }
        ConnectState.Kv.Put(CacheKey, body);
        if (await FirstGood([Raw + "mirrors.json"], get, b => ParseMirrors(b).Count > 0, TimeSpan.FromSeconds(5)) is { } mirrors)
        {
            ConnectState.Kv.Put(MirrorsKey, mirrors);
        }
        return RemoteFeed.Parse(body);
    }

    /// <summary>A mirror that stopped updating must not replace a newer copy.</summary>
    public static bool IsNewer(string? body, RemoteFeed.Parsed? have, long? now = null) =>
        RemoteFeed.Parse(body) is { Top.Count: > 0 } f && f.UpdatedMs > (have?.UpdatedMs ?? 0) && !FromTheFuture(f, now);

    /// <summary>A list with a wrong date would stay the newest for ever.</summary>
    private static bool FromTheFuture(RemoteFeed.Parsed f, long? now = null) => f.UpdatedMs > (now ?? ConnectState.NowMs) + 86_400_000;

    /// <summary>The same places for another published file.</summary>
    public static List<string> Routes(string name) => Routes(ConnectState.Kv.Get(MirrorsKey), BuiltInMirror, name);

    public static List<string> Routes(string? mirrorsJson, string? builtIn, string name = Name) =>
        new[] { Raw }.Concat(ParseMirrors(mirrorsJson)).Append(builtIn).Append(Cdn)
            .Where(u => u?.StartsWith("https://", StringComparison.Ordinal) == true)
            .Select(u => u!.TrimEnd('/') + "/" + name).Distinct().ToList();

    /// <summary>`{"v":1,"national":["https://host/dir/"]}`; https only.</summary>
    public static List<string> ParseMirrors(string? json)
    {
        try
        {
            return JsonNode.Parse(json ?? "")?["national"]?.AsArray()
                .Select(n => n!.GetValue<string>().Trim())
                .Where(u => u.StartsWith("https://", StringComparison.Ordinal)).Distinct().ToList() ?? [];
        }
        catch (Exception)
        {
            return [];
        }
    }

    /// <summary>Asks the routes a moment apart; the first good answer wins.</summary>
    public static async Task<string?> FirstGood(List<string> routes, Func<string, Task<string?>> get, Func<string, bool> good, TimeSpan limit)
    {
        async Task<string?> One(string url, int i)
        {
            await Task.Delay(250 * i);
            try
            {
                var body = await get(url);
                return body is not null && good(body) ? body : null;
            }
            catch (Exception)
            {
                return null;
            }
        }
        var open = routes.Select(One).ToList();
        var end = Task.Delay(limit);
        while (open.Count > 0)
        {
            var done = await Task.WhenAny(open.Append<Task>(end));
            if (done == end)
            {
                return null;
            }
            open.Remove((Task<string?>)done);
            if (((Task<string?>)done).Result is { } body)
            {
                return body;
            }
        }
        return null;
    }

    /// <summary>The mirror inside Iran: given at release time (`-p:NationalMirror=`), never written in the public repo.</summary>
    private static string? BuiltInMirror => typeof(NationalFeed).Assembly
        .GetCustomAttributes(typeof(System.Reflection.AssemblyMetadataAttribute), false)
        .Cast<System.Reflection.AssemblyMetadataAttribute>().FirstOrDefault(a => a.Key == "NationalMirror")?.Value;
}
