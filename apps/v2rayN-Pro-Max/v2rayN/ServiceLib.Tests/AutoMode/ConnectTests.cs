using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class ConnectTests
{
    private const string FeedJson = """
    {"v":1,"updatedAt":"2026-12-24T00:00:00Z","ttlHours":12,
     "top":[{"u":"vless://x","k":"A.com:443","s":80,"tier":1}],
     "families":{"vless/reality":{"rate":0.5}},"dead":[" Dead.com:1 "]}
    """;

    [Fact]
    public void Feed_parses_and_rejects_bad_version()
    {
        var p = RemoteFeed.Parse(FeedJson)!;
        p.EntryOf("a.com:443")!.Score.Should().Be(80);
        p.Dead.Should().Contain("dead.com:1");
        RemoteFeed.Parse("{\"v\":2,\"updatedAt\":\"2026-12-24T00:00:00Z\"}").Should().BeNull();
        RemoteFeed.Parse("garbage").Should().BeNull();
    }

    [Fact]
    public void Blend_weight_shrinks_with_local_tests_and_stale_feed()
    {
        var p = RemoteFeed.Parse(FeedJson)!;
        var now = p.UpdatedMs;
        RemoteFeed.Blend(0.2, "a.com:443", "x", 0, now, p).Should().BeApproximately(0.4 * 0.2 + 0.6 * 0.8, 1e-9);
        RemoteFeed.Blend(0.2, "a.com:443", "x", 9, now, p).Should().BeApproximately(0.94 * 0.2 + 0.06 * 0.8, 1e-9);
        RemoteFeed.Blend(0.2, "none:1", "x", 0, now, p).Should().Be(0.2);
        RemoteFeed.Blend(0.2, "a.com:443", "x", 0, now, null).Should().Be(0.2);
        RemoteFeed.Blend(0.2, "a.com:443", "x", 0, now + p.TtlMs + 1, p).Should().BeLessThan(RemoteFeed.Blend(0.2, "a.com:443", "x", 0, now, p));
    }

    [Fact]
    public void Dead_only_when_fresh_and_not_recently_ok()
    {
        var p = RemoteFeed.Parse(FeedJson)!;
        var now = p.UpdatedMs + 1000;
        RemoteFeed.IsDead("dead.com:1", now, 0, p).Should().BeTrue();
        RemoteFeed.IsDead("dead.com:1", now, now - 1000, p).Should().BeFalse();
        RemoteFeed.IsDead("dead.com:1", p.UpdatedMs + p.TtlMs + 5, 0, p).Should().BeFalse();
        RemoteFeed.IsDead("dead.com:1", now, 0, null).Should().BeFalse();
    }

    [Fact]
    public void Zombie_ladder_and_flaky_slow_window()
    {
        long t = 1_000_000;
        var b = new ZombieBook(() => t);
        var k = ZombieBook.KeysOf("1.2.3.4", 443, "s.com", "uuid");
        b.Mark(k, ZombieReason.Flaky);
        b.IsBlocked(k).Should().BeFalse();
        b.IsDemoted(k).Should().BeTrue();
        b.Mark(k, ZombieReason.ConnRefused);
        b.IsBlocked(k).Should().BeTrue();
        t += ZombieBook.TtlZombie + 1;
        b.IsBlocked(k).Should().BeFalse();
        var k2 = ZombieBook.KeysOf("9.9.9.9", 1, "", "");
        b.Mark(k2, ZombieReason.Timeout, "n");
        b.IsBlocked(k2, "n").Should().BeTrue();
        b.IsBlocked(k2, "other").Should().BeFalse();
    }

    [Fact]
    public void Zombie_three_in_same_24_blocks_the_net_and_roundtrips()
    {
        long t = 1;
        var b = new ZombieBook(() => t);
        for (var i = 1; i <= 3; i++) b.Mark(ZombieBook.KeysOf($"5.5.5.{i}", 443, "", ""), ZombieReason.ConnRefused);
        b.IsBlocked(ZombieBook.KeysOf("5.5.5.200", 80, "", "")).Should().BeTrue();
        var b2 = new ZombieBook(() => t);
        b2.Load(b.Serialize());
        b2.IsBlocked(ZombieBook.KeysOf("5.5.5.200", 80, "", "")).Should().BeTrue();
    }

    [Fact]
    public void Zombie_guard_kill_switch_makes_it_noop()
    {
        var on = false;
        var g = new ZombieGuard(new MemKv(), () => on);
        g.Mark("1.1.1.1", 1, "", "", ZombieReason.ConnRefused);
        g.Count.Should().Be(0);
        on = true;
        g.Mark("1.1.1.1", 1, "", "", ZombieReason.ConnRefused);
        g.IsBlocked("1.1.1.1", 1, "", "").Should().BeTrue();
    }

    [Fact]
    public void LastGood_respects_size_ttl_and_demotion()
    {
        long t = 1_000_000_000;
        var size = 3;
        var pool = new LastGoodPool(new MemKv(), () => size, () => t);
        for (var i = 0; i < 5; i++)
        {
            t += 1000;
            pool.Record(new LastGoodPool.Item { Guid = "g" + i, Key = "h" + i + ":1", Protocol = "vless", Network = "tcp", Security = "tls" });
        }
        pool.Snapshot().Should().HaveCount(3);
        size = 99;
        pool.Max.Should().Be(10);
        t += LastGoodPool.TtlMs + 1;
        pool.Snapshot().Should().BeEmpty();
    }

    [Fact]
    public void LastGood_two_early_udp_drops_demote_last()
    {
        long t = 1_000_000;
        var pool = new LastGoodPool(new MemKv(), () => 6, () => t);
        pool.Record(new LastGoodPool.Item { Guid = "a", Key = "a:1", Protocol = "hysteria2", Network = "udp" });
        t += 10;
        pool.Record(new LastGoodPool.Item { Guid = "b", Key = "b:1", Protocol = "vless", Network = "tcp" });
        pool.NoteEarlyDrop("a:1", "hysteria2", "udp", 1000);
        pool.NoteEarlyDrop("a:1", "hysteria2", "udp", 1000);
        pool.Fresh().Last().Guid.Should().Be("a");
    }

    [Fact]
    public async Task Race_returns_verified_pool_with_per_net_cap_and_budget()
    {
        var cands = Enumerable.Range(0, 30).Select(i =>
            new FastConnectRace.Cand("c" + i, new PoolItem("c" + i, "vless", "tcp", i % 5 == 0 ? "reality" : "tls"), "7.7." + (i < 10 ? "7" : "8"))).ToList();
        long clock = 0;
        var r = await FastConnectRace.RunAsync(cands,
            (batch, _) => Task.FromResult(batch.ToDictionary(c => c.Id, c => c.Id.EndsWith('0') || c.Id.EndsWith('1') || c.Id.EndsWith('5') ? 100L : 0L)),
            4, 20, () => clock);
        r.Verified.Count.Should().BeInRange(3, 4);
        r.Verified.GroupBy(v => v.Cand.Net24).All(g => g.Count() <= FastConnectRace.PerNet).Should().BeTrue();
        var none = await FastConnectRace.RunAsync(cands, (b, _) => Task.FromResult(new Dictionary<string, long>()), 6, 20, () => clock);
        none.Verified.Should().BeEmpty();
    }
}
