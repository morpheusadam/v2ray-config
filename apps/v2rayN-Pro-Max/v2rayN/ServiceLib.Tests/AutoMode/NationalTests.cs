using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class NationalTests
{
    private static string Feed(string at, int servers = 1) =>
        $$"""{"v":1,"updatedAt":"{{at}}","ttlHours":12,"top":[{{string.Join(",", Enumerable.Range(0, servers).Select(i => $$"""{"u":"vless://x@h{{i}}:443","k":"h{{i}}:443","s":1,"tier":1}"""))}}]}""";

    [Fact]
    public void The_app_ships_a_list_with_servers()
    {
        RemoteFeed.Parse(ServiceLib.Common.EmbedUtils.GetEmbedText("ServiceLib.Sample.national_json"))!.Top.Should().NotBeEmpty();
    }

    [Fact]
    public void Only_a_newer_list_with_servers_replaces_the_kept_one()
    {
        var have = NationalFeed.Newest(Feed("2027-01-01T00:00:00Z"), Feed("2027-01-02T00:00:00Z", 2), Feed("2027-01-03T00:00:00Z", 0), null, "<html>");
        have!.Top.Should().HaveCount(2);
        NationalFeed.IsNewer(Feed("2027-01-01T12:00:00Z"), have).Should().BeFalse();
        NationalFeed.IsNewer(Feed("2027-01-03T00:00:00Z", 0), have).Should().BeFalse();
        NationalFeed.IsNewer("blocked page", have).Should().BeFalse();
        var today = DateTimeOffset.Parse("2027-01-03T00:00:00Z").ToUnixTimeMilliseconds();
        NationalFeed.IsNewer(Feed("2036-01-01T00:00:00Z"), have, today).Should().BeFalse(); // would stay the newest for ever
        NationalFeed.Dated(Feed("2036-01-01T00:00:00Z"), today).Should().BeNull();
        NationalFeed.Dated(Feed("2027-01-03T12:00:00Z"), today).Should().NotBeNull();
        NationalFeed.IsNewer(Feed("2027-01-03T00:00:00Z"), have).Should().BeTrue();
        NationalFeed.IsNewer(Feed("2020-01-01T00:00:00Z"), null).Should().BeTrue();
    }

    [Fact]
    public void Routes_hold_github_mirrors_and_the_built_in_one_over_https_once()
    {
        var r = NationalFeed.Routes("""{"v":1,"national":["https://a.example/x/","http://plain.example/","https://a.example/x"]}""", "https://b.example");
        r.Should().HaveCount(4).And.Contain("https://a.example/x/national.json").And.Contain("https://b.example/national.json");
        r[0].Should().StartWith("https://raw.githubusercontent.com/");
        NationalFeed.Routes("garbage", null).Should().HaveCount(2);
    }

    [Fact]
    public async Task First_good_answer_wins_and_silence_ends_at_the_limit()
    {
        async Task<string?> Get(string u)
        {
            await Task.Delay(u == "silent" ? 60_000 : 1);
            return u == "throws" ? throw new IOException() : u;
        }
        (await NationalFeed.FirstGood(["silent", "throws", "bad", "ok"], Get, b => b == "ok", TimeSpan.FromSeconds(5))).Should().Be("ok");
        (await NationalFeed.FirstGood(["silent"], Get, _ => true, TimeSpan.FromMilliseconds(200))).Should().BeNull();
        (await NationalFeed.FirstGood(["bad"], Get, b => b == "ok", TimeSpan.FromSeconds(5))).Should().BeNull();
    }

    [Theory]
    [InlineData("kernel", LineState.Open)]
    [InlineData("kernel digikala", LineState.Open)]
    [InlineData("digikala", LineState.Cut)]
    [InlineData("", LineState.Offline)]
    public async Task Tells_a_cut_from_a_dead_line(string up, LineState expected)
    {
        var ok = up.Split(' ', StringSplitOptions.RemoveEmptyEntries);
        (await LineLook.JudgeAsync(u => Task.FromResult(ok.Any(u.Contains)))).Should().Be(expected);
    }
}
