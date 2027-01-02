using System.Net;

namespace ServiceLib.AutoMode;

/// <summary>One MTProto proxy, as published in `tg://proxy?server=…&amp;port=…&amp;secret=…`. Same rules as the phone app.</summary>
public sealed record TgProxy(string Host, int Port, string Secret)
{
    public byte[] Key { get; private init; } = [];

    /// <summary>Padded frames ("dd" and "ee" secrets).</summary>
    public bool Padded { get; private init; }

    /// <summary>The site an "ee" proxy pretends to be; null for the others.</summary>
    public byte[]? Domain { get; private init; }

    /// <summary>Goes straight to the Telegram app.</summary>
    public string Link => $"tg://proxy?server={Host}&port={Port}&secret={Secret}";

    public bool Equals(TgProxy? other) => other is not null && other.Host == Host && other.Port == Port;

    public override int GetHashCode() => HashCode.Combine(Host, Port);

    public static TgProxy? Parse(string? link)
    {
        try
        {
            if (!Uri.TryCreate(link?.Trim(), UriKind.Absolute, out var uri)
                || !((uri.Scheme == "tg" && uri.Host == "proxy") || (uri.Scheme == "https" && uri.Host == "t.me" && uri.AbsolutePath == "/proxy")))
            {
                return null;
            }
            var q = uri.Query.TrimStart('?').Split('&').Select(p => p.Split('=', 2)).Where(p => p.Length == 2)
                .ToDictionary(p => p[0], p => Uri.UnescapeDataString(p[1]));
            var host = q["server"].Trim().TrimEnd('.').ToLowerInvariant();
            var secret = q["secret"].Replace(' ', '-').Replace('+', '-').Replace('/', '_');
            if (!Regex.IsMatch(host, @"\A[a-z0-9.-]{4,253}\z") || !int.TryParse(q["port"], out var port) || port is < 1 or > 65535
                || !Regex.IsMatch(secret, @"\A[A-Za-z0-9_=-]{22,512}\z"))
            {
                return null;
            }
            var b = Regex.IsMatch(secret, @"\A([0-9a-fA-F]{2})+\z")
                ? Convert.FromHexString(secret)
                : Convert.FromBase64String(Pad(secret.TrimEnd('=').Replace('-', '+').Replace('_', '/')));
            var p = new TgProxy(host, port, secret);
            return b switch
            {
                { Length: 16 } => p with { Key = b },
                { Length: 17 } when b[0] == 0xdd => p with { Key = b[1..], Padded = true },
                { Length: >= 18 and < 200 } when b[0] == 0xee => p with { Key = b[1..17], Padded = true, Domain = b[17..] },
                _ => null,
            };
        }
        catch (Exception)
        {
            return null;
        }
    }

    private static string Pad(string s) => s.PadRight((s.Length + 3) / 4 * 4, '=');

    /// <summary>Filtered names resolve to addresses inside the operator's own network.</summary>
    public static bool IsPublic(IPAddress a)
    {
        if (a.IsIPv4MappedToIPv6)
        {
            a = a.MapToIPv4();
        }
        var b = a.GetAddressBytes();
        return b.Length == 4
            ? !(b[0] is 0 or 10 or 127 or >= 224 || (b[0] == 172 && b[1] is >= 16 and < 32) || (b[0] == 192 && b[1] == 168) || (b[0] == 169 && b[1] == 254))
            : !(IPAddress.IsLoopback(a) || a.Equals(IPAddress.IPv6Any) || a.IsIPv6LinkLocal || a.IsIPv6Multicast || a.IsIPv6SiteLocal || a.IsIPv6UniqueLocal);
    }
}
