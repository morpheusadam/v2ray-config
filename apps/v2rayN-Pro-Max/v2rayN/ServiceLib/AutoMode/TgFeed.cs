namespace ServiceLib.AutoMode;

/// <summary>The published list of Telegram proxies (`app/telegram.json`, shared with the phone app), and the ones that answered here last.</summary>
public static class TgFeed
{
    private const string Name = "telegram.json";
    private const string CacheKey = "telegram.cache";
    private const string GoodKey = "telegram.good";

    public sealed record Good(TgProxy Proxy, int Ms, long At);

    public sealed record Parsed(string UpdatedAt, List<TgProxy> List);

    public static Parsed? Load() =>
        new[] { Parse(ConnectState.Kv.Get(CacheKey)), Parse(EmbedUtils.GetEmbedText("ServiceLib.Sample.telegram_json")) }
            .Where(p => p is not null).MaxBy(p => p!.UpdatedAt, StringComparer.Ordinal);

    /// <summary>A newer list from the net, or null when there is none to be had.</summary>
    public static async Task<List<TgProxy>?> RefreshAsync(Func<string, Task<string?>> get)
    {
        var have = Load()?.UpdatedAt ?? "";
        var limit = DateTime.UtcNow.AddDays(1).ToString("s"); // a list with a wrong date would stay the newest for ever
        var body = await NationalFeed.FirstGood(NationalFeed.Routes(Name), get,
            b => Parse(b) is { } p && string.CompareOrdinal(p.UpdatedAt, have) > 0 && string.CompareOrdinal(p.UpdatedAt, limit) < 0, TimeSpan.FromSeconds(20));
        if (body is null)
        {
            return null;
        }
        ConnectState.Kv.Put(CacheKey, body);
        return Parse(body)!.List;
    }

    public static void SaveGood(IEnumerable<Good> list) =>
        ConnectState.Kv.Put(GoodKey, string.Join('\n', list.Select(g => $"{g.At} {g.Ms} {g.Proxy.Link}")));

    public static List<Good> LoadGood() => ParseGood(ConnectState.Kv.Get(GoodKey));

    public static List<Good> ParseGood(string? text) => (text ?? "").Split('\n')
        .Select(l => l.Split(' ', 3))
        .Where(f => f.Length == 3 && long.TryParse(f[0], out _) && int.TryParse(f[1], out _) && TgProxy.Parse(f[2]) is not null)
        .Select(f => new Good(TgProxy.Parse(f[2])!, int.Parse(f[1]), long.Parse(f[0]))).ToList();

    /// <summary>`{"v":1,"updatedAt":"2027-01-02T03:04:05Z","top":["tg://proxy?…"]}`; the UTC stamps sort as text.</summary>
    public static Parsed? Parse(string? json)
    {
        try
        {
            var o = JsonNode.Parse(json ?? "");
            var list = o!["top"]!.AsArray().Select(n => TgProxy.Parse(n?.GetValue<string>())).OfType<TgProxy>().Distinct().ToList();
            return list.Count > 0 ? new Parsed(o["updatedAt"]!.GetValue<string>(), list) : null;
        }
        catch (Exception)
        {
            return null;
        }
    }
}
