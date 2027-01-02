using System.Text;
using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class StableLineTests
{
    /// <summary>A local SOCKS port that answers with its own name, stays silent or hangs up.</summary>
    public sealed class Fake : IDisposable
    {
        public enum Mode { Answer, Silent, HangUp }

        public volatile Mode Now;
        public int Asked;
        public int Needs; // bytes it wants before it answers
        public int Port { get; }
        private readonly TcpListener _l = new(IPAddress.Loopback, 0);
        private readonly string _name;

        public Fake(string name, Mode mode)
        {
            (_name, Now) = (name, mode);
            _l.Start();
            Port = ((IPEndPoint)_l.LocalEndpoint).Port;
            _ = Task.Run(async () =>
            {
                while (true)
                {
                    _ = One(await _l.AcceptTcpClientAsync());
                }
            });
        }

        private async Task One(TcpClient c)
        {
            using var _ = c;
            try
            {
                var s = c.GetStream();
                var b = new byte[4096];
                await s.ReadExactlyAsync(b.AsMemory(0, 3));
                await s.WriteAsync(new byte[] { 5, 0 });
                await s.ReadExactlyAsync(b.AsMemory(0, 5));
                await s.ReadExactlyAsync(b.AsMemory(5, b[4] + 2));
                await s.WriteAsync(new byte[] { 5, 0, 0, 1, 0, 0, 0, 0, 0, 0 });
                var n = await s.ReadAsync(b);
                for (var got = n; n > 0 && got < Needs; got += n)
                {
                    n = await s.ReadAsync(b);
                }
                Interlocked.Increment(ref Asked);
                if (Now == Mode.HangUp)
                {
                    return;
                }
                if (Now == Mode.Answer)
                {
                    await s.WriteAsync(Encoding.ASCII.GetBytes(_name));
                    while ((n = await s.ReadAsync(b)) > 0)
                    {
                        await s.WriteAsync(b.AsMemory(0, n));
                    }
                    return;
                }
                while (await s.ReadAsync(b) > 0)
                {
                }
            }
            catch (Exception)
            {
                // the other side left
            }
        }

        public void Dispose() => _l.Stop();
    }

    private static StableLine Line(params Fake[] servers)
    {
        var line = new StableLine { GiveUp = TimeSpan.FromSeconds(6), Probe = (_, _) => Task.FromResult(false) };
        line.SetServers(servers.Select((s, i) => ($"s{i}", s.Port)));
        line.Start();
        return line;
    }

    private static async Task<(TcpClient, NetworkStream)> Connect(StableLine line)
    {
        var c = new TcpClient();
        await c.ConnectAsync(IPAddress.Loopback, line.Port);
        var s = c.GetStream();
        await s.WriteAsync(new byte[] { 5, 1, 0 });
        var b = new byte[16];
        await s.ReadExactlyAsync(b.AsMemory(0, 2));
        await s.WriteAsync(new byte[] { 5, 1, 0, 3, 1, (byte)'x', 0, 80 });
        await s.ReadExactlyAsync(b.AsMemory(0, 10));
        b[1].Should().Be(0);
        return (c, s);
    }

    private static async Task<string> Ask(StableLine line, string first)
    {
        var (c, s) = await Connect(line);
        using var _ = c;
        await s.WriteAsync(Encoding.ASCII.GetBytes(first));
        var b = new byte[64];
        var n = await s.ReadAsync(b).AsTask().WaitAsync(TimeSpan.FromSeconds(15));
        return Encoding.ASCII.GetString(b, 0, n);
    }

    [Theory]
    [InlineData(Fake.Mode.Silent)]
    [InlineData(Fake.Mode.HangUp)]
    public async Task A_dead_server_costs_a_moment_not_the_connection(Fake.Mode dead)
    {
        using var a = new Fake("a", dead);
        using var b = new Fake("b", Fake.Mode.Answer);
        using var line = Line(a, b);
        (await Ask(line, "GET / HTTP/1.1\r\n\r\n")).Should().Be("b");
        a.Asked.Should().Be(1);
        line.Servers[1].Alive.Should().BeTrue();
    }

    [Fact]
    public async Task Waits_for_a_server_that_comes_back()
    {
        using var a = new Fake("a", Fake.Mode.HangUp);
        using var line = Line(a);
        var ask = Ask(line, "GET / HTTP/1.1\r\n\r\n");
        await Task.Delay(1000);
        a.Now = Fake.Mode.Answer;
        (await ask).Should().Be("a");
    }

    [Fact]
    public async Task Sends_an_unsafe_request_to_one_server_only()
    {
        using var a = new Fake("a", Fake.Mode.HangUp);
        using var b = new Fake("b", Fake.Mode.Answer);
        using var line = Line(a, b);
        (await Ask(line, "POST /pay HTTP/1.1\r\n\r\n")).Should().Be("");
        (a.Asked + b.Asked).Should().Be(1);
        for (var i = 0; i < 50 && line.Lost == 0; i++)
        {
            await Task.Delay(100);
        }
        line.Lost.Should().Be(1);
    }

    [Fact]
    public async Task The_rest_of_an_unsafe_request_follows_at_once()
    {
        using var a = new Fake("a", Fake.Mode.Answer) { Needs = 100_000 };
        using var line = Line(a);
        var (c, s) = await Connect(line);
        using var _ = c;
        await s.WriteAsync("POST /up HTTP/1.1\r\n\r\n"u8.ToArray());
        await Task.Delay(300);
        await s.WriteAsync(new byte[100_000]);
        (await s.ReadAsync(new byte[1]).AsTask().WaitAsync(TimeSpan.FromSeconds(5))).Should().Be(1);
    }

    [Fact]
    public async Task A_program_that_starts_late_is_still_served()
    {
        using var a = new Fake("a", Fake.Mode.Answer);
        using var line = Line(a);
        var (c, s) = await Connect(line);
        using var _ = c;
        await Task.Delay(1500);
        a.Asked.Should().Be(0);
        await s.WriteAsync("GET / HTTP/1.1\r\n\r\n"u8.ToArray());
        (await s.ReadAsync(new byte[1]).AsTask().WaitAsync(TimeSpan.FromSeconds(5))).Should().Be(1);
    }

    [Fact]
    public async Task Carries_data_both_ways_and_survives_a_new_list()
    {
        using var a = new Fake("a", Fake.Mode.Answer);
        using var b = new Fake("b", Fake.Mode.Answer);
        using var line = Line(a);
        var (c, s) = await Connect(line);
        using var _ = c;
        await s.WriteAsync("GET /"u8.ToArray());
        var buf = new byte[200_000];
        (await s.ReadAsync(buf)).Should().Be(1);
        line.SetServers([("s9", b.Port)]);
        var big = new byte[200_000];
        Random.Shared.NextBytes(big);
        var send = s.WriteAsync(big).AsTask();
        await s.ReadExactlyAsync(buf).AsTask().WaitAsync(TimeSpan.FromSeconds(10));
        await send;
        buf.Should().Equal(big);
        (await Ask(line, "GET / HTTP/1.1\r\n\r\n")).Should().Be("b");
    }

    [Fact]
    public void A_new_list_keeps_what_was_learned()
    {
        using var line = new StableLine();
        line.SetServers([("a", 1), ("b", 2)]);
        line.Servers[1].Good(1, 50);
        line.SetServers([("b", 7), ("c", 8), ("b", 9)]);
        line.Servers.Select(s => s.Port).Should().Equal(7, 8);
        line.Servers[0].Alive.Should().BeTrue();
    }

    [Fact]
    public void Ranks_alive_then_quick_then_last_seen()
    {
        var s = Enumerable.Range(0, 5).Select(i => new StableLine.Server(i.ToString(), i)).ToList();
        s[1].Good(9, 100);
        s[2].Good(.5, 100);
        s[3].Good(1, 90);
        s[3].Bad();
        for (var i = 0; i < 4; i++)
        {
            s[4].Bad();
        }
        StableLine.Rank(s).Select(x => x.Port).Should().Equal(2, 1, 3, 0, 4);
    }

    [Fact]
    public void Fewer_offers_when_many_wait_and_dead_servers_are_still_probed()
    {
        new[] { 0, 24, 60 }.Select(StableLine.MaxOffers).Should().Equal(4, 2, 1);
        var s = new StableLine.Server("a", 1);
        StableLine.ProbeDue(s, 5).Should().BeTrue();
        s.Good(1, 1000);
        StableLine.ProbeDue(s, 9000).Should().BeFalse();
        s.Bad();
        StableLine.ProbeDue(s, 17_000).Should().BeTrue();
    }

    [Theory]
    [InlineData("GET / HTTP/1.1", true)]
    [InlineData("HEAD / HTTP/1.1", true)]
    [InlineData("\u0016\u0003\u0001", true)]
    [InlineData("POST / HTTP/1.1", false)]
    public void Knows_what_may_be_repeated(string first, bool may) =>
        StableLine.MayRepeat(Encoding.ASCII.GetBytes(first)).Should().Be(may);
}
