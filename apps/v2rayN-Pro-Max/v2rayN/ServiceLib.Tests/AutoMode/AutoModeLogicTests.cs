using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class AutoModeLogicTests
{
    private static PoolItem P(string g, string proto, string net, string sec) => new(g, proto, net, sec);

    [Fact]
    public void Diversity_classifies_udp_and_reality()
    {
        PoolDiversity.IsUdp(P("a", "hysteria2", "tcp", "tls")).Should().BeTrue();
        PoolDiversity.IsUdp(P("a", "vless", "kcp", "none")).Should().BeTrue();
        PoolDiversity.IsRealityOrCdn(P("a", "vless", "tcp", "reality")).Should().BeTrue();
        PoolDiversity.IsRealityOrCdn(P("a", "vless", "ws", "tls")).Should().BeTrue();
        PoolDiversity.IsRealityOrCdn(P("a", "vless", "tcp", "tls")).Should().BeFalse();
    }

    [Fact]
    public void Diversity_evict_keeps_only_reality_and_only_tcp()
    {
        var items = new[] { P("r", "vless", "tcp", "reality"), P("u", "hysteria2", "tcp", "tls"), P("n", "vless", "tcp", "tls") };
        var i = PoolDiversity.EvictIndex(items, new HashSet<string>());
        items[i].Guid.Should().Be("u");
        PoolDiversity.EvictIndex(items.Take(1).ToList(), new HashSet<string>()).Should().Be(0);
    }

    [Fact]
    public void Diversity_drops_demote_after_two_in_window()
    {
        var t = new PoolDiversity.DropTracker();
        t.Record("g", 0).Should().BeFalse();
        t.Record("g", 10_000).Should().BeTrue();
        var t2 = new PoolDiversity.DropTracker();
        t2.Record("g", 0); t2.Record("g", 40_000).Should().BeFalse();
    }

    [Fact]
    public void HardStop_and_LiveCheck()
    {
        HardStop.Decide(1000, 5000, false, 3, false).Should().Be(HardStopAction.Wait);
        HardStop.Decide(6000, 5000, true, 3, false).Should().Be(HardStopAction.Wait);
        HardStop.Decide(6000, 5000, false, 3, false).Should().Be(HardStopAction.UsePool);
        HardStop.Decide(6000, 5000, false, 3, true).Should().Be(HardStopAction.Search);
        LiveCheck.Judge(1, 1_000_000, 500, 100).Should().Be(LiveVerdict.Zombie);
        LiveCheck.Judge(3, 1000, 500, 100).Should().Be(LiveVerdict.Zombie);
        LiveCheck.Judge(3, 1_000_000, 50, 100).Should().Be(LiveVerdict.Slow);
        LiveCheck.Judge(3, 1_000_000, 500, 100).Should().Be(LiveVerdict.Ok);
    }

    [Fact]
    public void Hysteresis_two_strikes_and_prefer_rules()
    {
        var h = new HealthHysteresis();
        h.OnHealth(false).Should().BeFalse();
        h.OnHealth(false).Should().BeTrue();
        h.OnHealth(true).Should().BeFalse();
        h.ConsecutiveFails.Should().Be(0);
        h.OnHealthVerdict("a", true).Should().BeFalse();
        h.RecheckPending("a").Should().BeTrue();
        h.OnHealthVerdict("a", true).Should().BeTrue();
        h.OnHealthVerdict("b", true).Should().BeFalse();
        h.MayPrefer(100, 110, 0).Should().BeFalse();
        h.MayPrefer(100, 130, 0).Should().BeTrue();
        h.RecordSwitch(1000);
        h.MayPrefer(100, 130, 2000).Should().BeFalse();
        h.MayPrefer(100, 130, 40_000).Should().BeTrue();
    }

    [Fact]
    public void LiveTiming_numbers()
    {
        LiveTiming.NextHealthDelay(0).Should().Be(30_000);
        LiveTiming.NextHealthDelay(1).Should().Be(6_000);
        LiveTiming.CountsAsEarlyDrop(LiveVerdict.Slow).Should().BeFalse();
        LiveTiming.CountsAsEarlyDrop(LiveVerdict.Zombie).Should().BeTrue();
        LiveTiming.NudgedHealthAt(100, 50, 0).Should().Be(50);
        LiveTiming.NudgedHealthAt(100, 50, 80).Should().Be(80);
        LiveTiming.HardFailBudgetMs(5000).Should().Be(30_000 + 5000 + 6000 + 5000);
    }

    [Fact]
    public void FailureWindow_needs_five_hosts_then_cooldown()
    {
        var w = new FailureWindow();
        for (var i = 0; i < 4; i++) w.OnFailure($"h{i}.com", i * 1000).Should().BeFalse();
        w.OnFailure("H3.com", 5000).Should().BeFalse();
        w.OnFailure("h4.com", 6000).Should().BeTrue();
        for (var i = 0; i < 5; i++) w.OnFailure($"x{i}.com", 10_000 + i).Should().BeFalse();
        FailureLog.FailedHost("... failed to dial tcp:example.com:443 ...").Should().Be("example.com");
        FailureLog.FailedHost("accepted tcp:example.com:443").Should().BeNull();
        FailureLog.IsAccepted("from x accepted tcp:example.com:443").Should().BeTrue();
    }

    [Fact]
    public void SmartSwitch_needs_eight_bad_samples()
    {
        var s = new SmartSwitch { ReferenceMbps = 10 };
        for (var i = 0; i < 7; i++) s.OnSample(5000, 1000, 100_000 + i).Should().Be(SwitchKind.Stay);
        s.OnSample(5000, 1000, 100_010).Should().Be(SwitchKind.Switch);
        s.OnSample(5000, 1000, 100_020).Should().Be(SwitchKind.Stay);
        new SmartSwitch().OnSample(100, 0, 1_000_000).Should().Be(SwitchKind.Stay);
    }

    [Fact]
    public void Governor_debounces_and_pauses_on_burst()
    {
        var g = new SwitchGovernor();
        g.Decide(false, 0).Should().Be(SwitchGovernor.Result.Allow);
        g.RecordSwitch(false, 0);
        g.Decide(false, 5000).Should().Be(SwitchGovernor.Result.Defer);
        g.Decide(true, 5000).Should().Be(SwitchGovernor.Result.Allow);
        g.RecordSwitch(false, 25_000); g.RecordSwitch(false, 50_000);
        g.Decide(false, 60_000).Should().Be(SwitchGovernor.Result.Paused);
    }

    [Fact]
    public void Quantiles_and_adaptive_timeouts()
    {
        Quantiles.Of([1, 2, 3, 4, 5, 6, 7, 8, 9, 10], 0.9).Should().Be(9);
        var s = Enumerable.Repeat(1000L, 10).ToList();
        AdaptiveTimeouts.Timeout(3000, s, 0).Should().Be(3000);
        AdaptiveTimeouts.Timeout(3000, s.Take(5).ToList(), 2).Should().Be(3000);
        AdaptiveTimeouts.Timeout(3000, s, 2).Should().Be(1800);
        AdaptiveTimeouts.Timeout(3000, Enumerable.Repeat(9000L, 10).ToList(), 2).Should().Be(4500);
        var now = 1_000_000L;
        var kv = new MemKv();
        var t = new AdaptiveTimeouts(kv, () => now);
        t.Record("unknown", "tcp", 100);
        t.Samples("unknown", "tcp").Should().BeEmpty();
        for (var i = 0; i < 10; i++) t.Record("wifi:a", "tcp", 1000);
        t.For("wifi:a", "tcp", 3000).Should().Be(1800);
        t.RecordRace("wifi:a", 0);
        t.For("wifi:a", "tcp", 3000).Should().Be(3000);
        now += AdaptiveTimeouts.StaleMs + 1;
        t.Samples("wifi:a", "tcp").Should().BeEmpty();
    }

    [Fact]
    public void SwitchLearner_factors_are_bounded()
    {
        SwitchLearner.Factors([1, 2, 3]).Should().Be(SwitchLearner.Default);
        var steady = Enumerable.Repeat(1000.0, 20).ToList();
        var f = SwitchLearner.Factors(steady);
        f.Gate.Should().BeInRange(0.7, 1.0);
        f.PreferRatio.Should().BeInRange(1.05, 1.2 * 1.3);
        var wild = Enumerable.Range(0, 20).Select(i => i % 2 == 0 ? 100.0 : 5000.0).ToList();
        var w = SwitchLearner.Factors(wild);
        w.Gate.Should().Be(0.7);
        SwitchLearner.GateKBps(1000, w).Should().Be(700);
        SwitchLearner.GateKBps(0, w).Should().Be(0);
    }

    [Fact]
    public void ContextBook_blend_and_decay()
    {
        ContextBook.Weight(5).Should().Be(0);
        ContextBook.Weight(18).Should().Be(0.5);
        ContextBook.Weight(12).Should().BeApproximately(0.25, 1e-9);
        ContextBook.Blend(2, 1, 1, 1).Should().Be((2.0, 1.0));
        var now = 0L;
        var cb = new ContextBook(new MemKv(), () => now);
        now = 1000;
        for (var i = 0; i < 12; i++) cb.Record("wifi:a|h1", "g", false);
        var (a, b) = cb.Adjust("wifi:a|h1", "g", 5, 1);
        (b / (a + b)).Should().BeGreaterThan(1.0 / 6);
        cb.Record("unknown|h1", "g", true);
        cb.Adjust("unknown|h1", "g", 5, 1).Should().Be((5.0, 1.0));
        ContextBook.Decay(0, 99).Should().Be(1.0);
        ContextBook.Decay(1, 1 + ContextBook.HalfLifeMs).Should().BeApproximately(0.5, 1e-9);
        NetCtx.ContextKey("wifi:x", 13).Should().Be("wifi:x|h2");
    }

    [Fact]
    public void Fragment_variant_applies_and_respects_dialer_proxy()
    {
        const string j = "{\"outbounds\":[{\"streamSettings\":{\"security\":\"tls\"}}]}";
        var r = FragmentTuner.ApplyVariant(j, FragVariant.Frag)!;
        r.Should().Contain("fragment").And.Contain("10-30");
        FragmentTuner.ApplyVariant(j, FragVariant.Noise)!.Should().Contain("noise");
        const string d = "{\"outbounds\":[{\"streamSettings\":{\"security\":\"tls\",\"sockopt\":{\"dialerProxy\":\"x\"}}}]}";
        FragmentTuner.ApplyVariant(d, FragVariant.Frag).Should().BeNull();
        const string re = "{\"outbounds\":[{\"streamSettings\":{\"security\":\"reality\"}}]}";
        FragmentTuner.ApplyVariant(re, FragVariant.Frag)!.Should().Contain("1-3");
        FragmentTuner.ApplyVariant("{\"outbounds\":[{\"streamSettings\":{\"security\":\"none\"}}]}", FragVariant.Frag).Should().BeNull();
        FragmentTuner.MayRescue(true, true, 5).Should().BeTrue();
        FragmentTuner.MayRescue(true, true, 6).Should().BeFalse();
        FragmentTuner.ProfileKey("a.com", 443, "SNI.com", "TLS").Should().Be("a.com:443|sni.com|tls");
        var now = 0L;
        var ft = new FragmentTuner(new MemKv(), () => now);
        now = 100; ft.Remember("wifi:a", "pk", FragVariant.Frag);
        ft.Winner("wifi:a", "pk").Should().Be(FragVariant.Frag);
        now += FragmentTuner.TtlMs + 200;
        ft.Winner("wifi:a", "pk").Should().BeNull();
    }

    [Fact]
    public void PreWarm_picks_top_two_valid()
    {
        var c = new[] { new PreWarmPlan.Cand("a", "h", 443, 0.5), new PreWarmPlan.Cand("b", "", 443, 0.9), new PreWarmPlan.Cand("c", "h", 70000, 0.9), new PreWarmPlan.Cand("d", "h", 443, 0.8), new PreWarmPlan.Cand("e", "h", 443, 0.7) };
        PreWarmPlan.Pick(c).Select(x => x.Guid).Should().Equal("d", "e");
        PreWarmPlan.MayRun(0, 5, 60_000).Should().BeTrue();
        PreWarmPlan.MayRun(100, 1000, 60_000).Should().BeFalse();
        PreWarmPlan.MayRun(100, 50, 60_000).Should().BeTrue();
    }

    [Fact]
    public void National_gate_verdicts_and_poison_filter()
    {
        NationalGateLogic.Verdict(false, 99999, 0, false, false).Should().Be(GateVerdict.Fail);
        NationalGateLogic.Verdict(true, 70_000, 0, false, false).Should().Be(GateVerdict.Pass);
        NationalGateLogic.Verdict(true, 70_000, 100, true, false).Should().Be(GateVerdict.Soft);
        NationalGateLogic.Verdict(true, 70_000, 0, false, true).Should().Be(GateVerdict.Soft);
        NationalGateLogic.Verdict(true, 10, 0, false, false).Should().Be(GateVerdict.Soft);
        NationalGateLogic.Verdict(true, 0, 0, false, false).Should().Be(GateVerdict.Fail);
        NationalGateLogic.Pick([5, 9, 1], [GateVerdict.Soft, GateVerdict.Soft, GateVerdict.Fail]).Should().Be(1);
        NationalGateLogic.Pick([5, 9], [GateVerdict.Soft, GateVerdict.Pass]).Should().Be(1);
        NationalGateLogic.Pick([0], [GateVerdict.Fail]).Should().Be(-1);
        NationalGateLogic.ShouldRetryViaDoh(false, false, 3000).Should().BeTrue();
        NationalGateLogic.ShouldRetryViaDoh(false, false, 2000).Should().BeFalse();
        NationalGateLogic.FirstPublicA("{\"Answer\":[{\"data\":\"10.10.34.35\"},{\"data\":\"1.2.3.4\"}]}").Should().Be("1.2.3.4");
        DnsWire.IsPlausiblePublicIp("10.10.34.35").Should().BeFalse();
        DnsWire.IsPlausiblePublicIp("192.168.1.1").Should().BeFalse();
        DnsWire.IsPlausiblePublicIp("172.20.0.1").Should().BeFalse();
        DnsWire.IsPlausiblePublicIp("8.8.8.8").Should().BeTrue();
    }

    [Fact]
    public async Task CleanIp_ranges_cache_and_scan()
    {
        CfRanges.Contains("104.16.1.1").Should().BeTrue();
        CfRanges.Contains("8.8.8.8").Should().BeFalse();
        var s = CfRanges.Sample(30, 7);
        s.Should().HaveCount(30).And.OnlyHaveUniqueItems();
        s.Should().OnlyContain(ip => CfRanges.Contains(ip) && !ip.EndsWith(".0") && !ip.EndsWith(".255"));
        var cache = new CleanIpCache();
        cache.Put("k", [("1.1.1.1", 50), ("2.2.2.2", 10), ("3.3.3.3", 30), ("4.4.4.4", 5), ("2.2.2.2", 99)], 1000);
        cache.Get("k", 2000).Select(e => e.Ip).Should().Equal("4.4.4.4", "2.2.2.2", "3.3.3.3");
        cache.Get("k", 1000 + CleanIpCache.TtlMs + 1).Should().BeEmpty();
        CleanIpCache.Parse(cache.Serialize()).Get("k", 2000).Should().HaveCount(3);
        CleanIpPolicy.MayRun(true, true, 0).Should().BeTrue();
        CleanIpPolicy.MayRun(false, false, 10_000).Should().BeTrue();
        CleanIpPolicy.MayRun(false, true, 99_000).Should().BeFalse();
        var r = await CleanIpScanner.ScanAsync("x.com", (ip, _, _, _) => Task.FromResult(ip.GetHashCode() % 2 == 0 ? 100L : 5000L), 3);
        r.Count.Should().BeLessThanOrEqualTo(3);
    }

    [Fact]
    public void Golden_requires_three_sessions_over_a_day()
    {
        var book = new List<GoldenEntry>();
        long t = 1_000_000_000;
        book = GoldenLogic.OnPass(book, "k", "l", "c", 1000, t);
        book = GoldenLogic.OnPass(book, "k", "l", "c", 1000, t + 3_600_000);
        book[0].Golden.Should().BeFalse();
        book = GoldenLogic.OnPass(book, "k", "l", "c", 1000, t + GoldenLogic.DayMs + 3_600_000);
        book[0].Sessions.Should().Be(3);
        book[0].Golden.Should().BeTrue();
        GoldenLogic.DueForReverify(book, t + 3 * GoldenLogic.DayMs).Should().HaveCount(1);
        GoldenLogic.OnZombie(book, "k"); GoldenLogic.OnZombie(book, "k");
        book.Should().BeEmpty();
        book = GoldenLogic.OnPass([], "q", "l", "c", 1, t);
        for (var d = 0; d < 3; d++) book = GoldenLogic.OnFail(book, "q", t + d * GoldenLogic.DayMs);
        book.Should().BeEmpty();
        SubscriptionValidity.IsFresh(0, 41L * 3600 * 1000).Should().BeTrue();
        SubscriptionValidity.IsUsable(0, 60L * 3600 * 1000).Should().BeTrue();
        SubscriptionValidity.IsUsable(0, 67L * 3600 * 1000).Should().BeFalse();
    }
}
