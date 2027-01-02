using System.Buffers.Binary;
using System.Net;
using System.Net.Sockets;
using System.Security.Cryptography;
using System.Text;
using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class TgProxyTests
{
    private const string Key = "00112233445566778899aabbccddeeff";
    private static readonly byte[] _key = Convert.FromHexString(Key);
    private static readonly string _site = Convert.ToHexStringLower(Encoding.ASCII.GetBytes("example.com"));

    private static string Link(int port, string secret) => $"tg://proxy?server=127.0.0.1&port={port}&secret={secret}";

    [Fact]
    public void LinksOfEveryKindAreReadAndWrittenBack()
    {
        foreach (var s in new[] { Key, "dd" + Key, "ee" + Key + _site })
        {
            TgProxy.Parse(Link(443, s))!.Link.Should().Be(Link(443, s));
            TgProxy.Parse($"https://t.me/proxy?server=127.0.0.1&port=443&secret={s}").Should().Be(TgProxy.Parse(Link(443, s)));
        }
        var p = TgProxy.Parse("https://t.me/proxy?server=A.Example.com.&port=443&secret=7gARIjNEVWZ3iJmqu8zd7v9leGFtcGxlLmNvbQ%3D%3D")!;
        p.Host.Should().Be("a.example.com");
        p.Key.Should().Equal(_key);
        Encoding.ASCII.GetString(p.Domain!).Should().Be("example.com");
    }

    [Theory]
    [InlineData("")]
    [InlineData("https://t.me/durov")]
    [InlineData("tg://socks?server=1.2.3.4&port=1")]
    [InlineData("tg://proxy?server=127.0.0.1&port=0&secret=" + Key)]
    [InlineData("tg://proxy?server=127.0.0.1&port=70000&secret=" + Key)]
    [InlineData("tg://proxy?server=127.0.0.1&port=443&secret=abc")]
    [InlineData("tg://proxy?server=127.0.0.1&port=443&secret=dd" + Key + "00")]
    [InlineData("tg://proxy?server=a%0Ab.com&port=443&secret=" + Key)]
    [InlineData("https://evil.com/proxy?server=1.2.3.4&port=443&secret=" + Key)]
    public void BrokenLinksAreRefused(string link) => TgProxy.Parse(link).Should().BeNull();

    [Fact]
    public void AddressesInsideTheOperatorsNetworkAreNotServers()
    {
        TgProxy.IsPublic(IPAddress.Parse("10.10.34.36")).Should().BeFalse();
        TgProxy.IsPublic(IPAddress.Parse("149.154.167.51")).Should().BeTrue();
    }

    [Fact]
    public void TheListKeepsGoodLinesAndOrder()
    {
        TgFeed.Parse($$"""{"v":1,"updatedAt":"2027-01-02T00:00:00Z","top":["{{Link(1, Key)}}","junk","{{Link(2, Key)}}","{{Link(1, Key)}}"]}""")!
            .List.Select(p => p.Port).Should().Equal(1, 2);
        TgFeed.Parse("""{"updatedAt":"x","top":[]}""").Should().BeNull();
        TgFeed.Parse("<html>").Should().BeNull();
        TgFeed.Parse(ServiceLib.Common.EmbedUtils.GetEmbedText("ServiceLib.Sample.telegram_json"))!.List.Count.Should().BeGreaterThan(100);
        TgFeed.ParseGood($"1700 320 {Link(5, Key)}\nbroken line here\n").Should().ContainSingle().Which.Should().Match<TgFeed.Good>(g => g.At == 1700 && g.Ms == 320 && g.Proxy.Port == 5);
    }

    [Fact]
    public void CounterModeCarriesOver()
    {
        // NIST SP 800-38A F.5.5: the last counter byte goes from ff to 00 after the first block
        var c = new TgProbe.Ctr(Convert.FromHexString("603deb1015ca71be2b73aef0857d77811f352c073b6108d72d9810a30914dff4"), Convert.FromHexString("f0f1f2f3f4f5f6f7f8f9fafbfcfdfeff"));
        Convert.ToHexStringLower(c.Update(Convert.FromHexString("6bc1bee22e409f96e93d7e117393172aae2d8a571e03ac9c9eb76fac45af8e51")))
            .Should().Be("601ec313775789a5b7a7f504bbf3d228f443e3ca4d62b59aca84e990cacaf5c5");
    }

    [Fact]
    public async Task OnlyTelegramsOwnAnswerCounts()
    {
        foreach (var s in new[] { Key, "dd" + Key, "ee" + Key + _site })
        {
            (await Ask(s, Server.Good)).Should().NotBeNull(s);
            (await Ask(s, Server.WrongNonce)).Should().BeNull(s);
            (await Ask(s, Server.Silent)).Should().BeNull(s);
        }
        (await Ask("ee" + Key + _site, Server.WrongKey)).Should().BeNull("the real site answered");
    }

    private enum Server { Good, WrongNonce, Silent, WrongKey }

    /// <summary>A proxy with Telegram behind it, on this machine.</summary>
    private static async Task<int?> Ask(string secret, Server how)
    {
        using var listener = new TcpListener(IPAddress.Loopback, 0);
        listener.Start();
        var server = Serve(listener, secret, how);
        var port = ((IPEndPoint)listener.LocalEndpoint).Port;
        var ms = await TgProbe.PingAsync(TgProxy.Parse(Link(port, secret))!, IPAddress.Loopback, TimeSpan.FromSeconds(1));
        if (how == Server.Good)
        {
            await server; // a failed check in the server shows up here
        }
        return ms;
    }

    private static async Task Serve(TcpListener listener, string secret, Server how)
    {
        using var c = await listener.AcceptTcpClientAsync();
        var s = c.GetStream();
        if (how == Server.Silent)
        {
            await Task.Delay(1500);
            return;
        }
        async Task<byte[]> Read(int n)
        {
            var b = new byte[n];
            await s.ReadExactlyAsync(b);
            return b;
        }
        async Task<byte[]> Rec()
        {
            var h = await Read(5);
            return [.. h, .. await Read((h[3] << 8) | h[4])];
        }
        var tls = secret.StartsWith("ee", StringComparison.Ordinal);
        if (tls)
        {
            var hello = await Rec();
            hello.Length.Should().Be(517);
            var mac = hello[11..43];
            hello.AsSpan(11, 32).Clear();
            HMACSHA256.HashData(_key, hello)[..28].Should().Equal(mac[..28]);
            static byte[] R(byte t, int n) => [t, 3, 3, (byte)(n >> 8), (byte)(n & 0xff), .. new byte[n]];
            byte[] reply = [.. R(0x16, 122), .. R(0x14, 1), .. R(0x17, 900)];
            HMACSHA256.HashData(how == Server.WrongKey ? new byte[16] : _key, (byte[])[.. mac, .. reply]).CopyTo(reply, 11);
            await s.WriteAsync(reply);
            await Rec(); // change cipher
        }
        var first = tls ? (await Rec())[5..] : await Read(64 + 44);
        var dec = new TgProbe.Ctr(SHA256.HashData([.. first[8..40], .. _key]), first[40..56]);
        var back = first[8..56];
        Array.Reverse(back);
        var enc = new TgProbe.Ctr(SHA256.HashData([.. back[..32], .. _key]), back[32..48]);
        var plain = dec.Update(first);
        plain[56].Should().Be((byte)(secret == Key ? 0xee : 0xdd));
        var nonce = plain[92..108];
        if (how == Server.WrongNonce)
        {
            nonce[0] ^= 1;
        }
        var body = new byte[88];
        BinaryPrimitives.WriteInt32LittleEndian(body, 84);
        BinaryPrimitives.WriteUInt32LittleEndian(body.AsSpan(24), 0x05162463);
        nonce.CopyTo(body, 28);
        var e = enc.Update(body);
        foreach (var part in new[] { e[..30], e[30..] }) // in two pieces, as a real line delivers it
        {
            await s.WriteAsync(tls ? [0x17, 3, 3, 0, (byte)part.Length, .. part] : part);
        }
        await Task.Delay(300);
    }
}
