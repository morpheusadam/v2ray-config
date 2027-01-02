using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class LiveGuardRunnerTests
{
    private sealed class Rig
    {
        public long Now = 1_000_000;
        public bool Healthy = true, Enabled = true;
        public double? Speed = 500;
        public string Cur = "A";
        public List<string> Cands = ["A", "B", "C"];
        public List<string> Switched = [];
        public List<(string, bool)> Drops = [];
        public LineState Line = LineState.Open;
        public bool StillCarries;
        public HashSet<string> Works = ["A", "B", "C"];
        public LiveGuardRunner R;

        public Rig()
        {
            R = new LiveGuardRunner(new LiveGuardHooks
            {
                Enabled = () => Enabled,
                HealthProbe = () => Healthy,
                SpeedSample = () => Speed,
                CurrentGuid = () => Cur,
                Candidates = () => Cands,
                SwitchTo = g => { Switched.Add(g); Cur = g; return true; },
                OnDrop = (g, dead, _) => Drops.Add((g, dead)),
                Confirm = () => StillCarries,
                Verify = g => Works.Contains(g),
                Line = () => Line,
                Clock = () => Now,
            });
            R.OnConnected();
        }

        public LiveGuardLoop.Action Run(long advance) { Now += advance; return R.Step(); }
    }

    [Fact]
    public void Healthy_link_does_nothing()
    {
        var t = new Rig();
        t.Run(31_000).Should().Be(LiveGuardLoop.Action.None);
        t.Switched.Should().BeEmpty();
    }

    [Fact]
    public void Two_failed_probes_switch_to_next_candidate()
    {
        var t = new Rig { Healthy = false };
        t.Run(31_000).Should().Be(LiveGuardLoop.Action.None); // strike 1, recheck in 6 s
        t.Run(7_000).Should().Be(LiveGuardLoop.Action.SwitchDead);
        t.Switched.Should().Equal("B");
        t.Drops.Should().Equal(("A", true));
    }

    [Fact]
    public void Big_speed_drop_switches_slow_but_not_marked_dead()
    {
        var t = new Rig();
        t.Run(301_000); // baseline learned at 500 KB/s
        t.Speed = 20;
        t.Run(300_000).Should().Be(LiveGuardLoop.Action.SwitchSlow);
        t.Switched.Should().Equal("B");
        t.Drops.Should().Equal(("A", false));
    }

    [Fact]
    public void Governor_defers_a_second_switch_within_20s()
    {
        var t = new Rig { Healthy = false };
        t.Run(31_000); t.Run(7_000);
        t.Switched.Count.Should().Be(1);
        t.Run(31_000); // new link also dead, strike 1
        t.Run(7_000).Should().Be(LiveGuardLoop.Action.SwitchDead); // 20 s gap passed
        t.Switched.Should().Equal("B", "C");
    }

    [Fact]
    public void Burst_of_switches_pauses_automatic_switching()
    {
        var t = new Rig { Healthy = false, Cands = ["A", "B", "C", "D", "E"] };
        var seen = new List<LiveGuardLoop.Action>();
        for (var i = 0; i < 12; i++) { seen.Add(t.Run(i % 2 == 0 ? 31_000 : 7_000)); }
        seen.Count(a => a == LiveGuardLoop.Action.SwitchDead).Should().Be(3);
        seen.Should().Contain(LiveGuardLoop.Action.Deferred);
    }

    [Fact]
    public void No_candidate_means_no_switch()
    {
        var t = new Rig { Healthy = false, Cands = ["A"] };
        t.Run(31_000);
        t.Run(7_000).Should().Be(LiveGuardLoop.Action.SwitchDead);
        t.Switched.Should().BeEmpty();
        t.R.LastStatus.Should().Contain("no candidate");
    }

    [Fact]
    public void Recently_left_servers_are_avoided()
    {
        var t = new Rig { Healthy = false };
        t.Run(31_000); t.Run(7_000); // A -> B
        t.Cands = ["A", "B"]; // only the one we just left is on offer
        t.Run(31_000); t.Run(7_000);
        t.Switched.Should().Equal("B");
    }

    [Fact]
    public void Disabled_guard_never_probes_or_switches()
    {
        var t = new Rig { Healthy = false, Enabled = false };
        for (var i = 0; i < 6; i++) t.Run(31_000).Should().Be(LiveGuardLoop.Action.None);
        t.Switched.Should().BeEmpty();
    }

    [Fact]
    public void Network_change_pulls_the_probe_forward_once_per_10s()
    {
        var t = new Rig { Healthy = false };
        t.Run(5_000).Should().Be(LiveGuardLoop.Action.None); // not due yet, nothing probed
        t.R.OnNetworkChanged().Should().BeTrue();
        t.R.OnNetworkChanged().Should().BeFalse();
        t.Run(0).Should().Be(LiveGuardLoop.Action.None); // probed now: strike 1
        t.Run(7_000).Should().Be(LiveGuardLoop.Action.SwitchDead); // strike 2 at the 6 s recheck
        t.Switched.Should().Equal("B");
        t.Now += 11_000;
        t.R.OnNetworkChanged().Should().BeTrue();
    }

    [Fact]
    public void Failing_host_burst_triggers_a_retest_and_accepted_resets()
    {
        var t = new Rig { Healthy = false };
        for (var i = 0; i < 4; i++) t.R.OnCoreLogLine($"failed to dial tcp:h{i}.example:443").Should().BeFalse();
        t.R.OnCoreLogLine("accepted tcp:ok.example:443");
        for (var i = 0; i < 4; i++) t.R.OnCoreLogLine($"failed to dial tcp:g{i}.example:443").Should().BeFalse();
        t.R.OnCoreLogLine("failed to dial tcp:g9.example:443").Should().BeTrue();
        t.Run(0).Should().Be(LiveGuardLoop.Action.None); // probed immediately, strike 1
        t.R.LastStatus.Should().Contain("failing");
    }

    [Fact]
    public void Switching_profile_by_hand_rearms_the_schedule()
    {
        var t = new Rig { Healthy = false };
        t.Run(31_000); // strike 1
        t.Cur = "C"; // user picked another server
        t.Run(7_000).Should().Be(LiveGuardLoop.Action.None); // fresh schedule, no stale strike
    }

    private static void Fail(Rig t)
    {
        t.Healthy = false;
        t.Run(31_000);
        t.Run(31_000);
    }

    [Fact]
    public void A_server_that_still_carries_data_is_not_dead()
    {
        var t = new Rig { StillCarries = true };
        Fail(t);
        Fail(t);
        t.Switched.Should().BeEmpty();
        t.Drops.Should().BeEmpty();
        t.StillCarries = false; // the excuses did not use up the governor's allowance
        Fail(t);
        t.Switched.Should().Equal("B");
    }

    [Fact]
    public void Nobody_is_judged_while_the_line_is_down()
    {
        var t = new Rig { Line = LineState.Offline };
        Fail(t);
        Fail(t);
        t.Switched.Should().BeEmpty();
        t.Drops.Should().BeEmpty();
    }

    [Fact]
    public void Moves_only_to_a_server_that_works_now()
    {
        var t = new Rig { Works = ["C"] };
        Fail(t);
        t.Switched.Should().Equal("C");
        var u = new Rig { Works = [] };
        Fail(u);
        u.Switched.Should().BeEmpty();
        u.Drops.Should().BeEmpty();
    }

    [Fact]
    public void A_cut_keeps_a_slow_server_and_trashes_nobody()
    {
        var t = new Rig { Line = LineState.Cut };
        for (var i = 0; i < 12; i++) t.Run(31_000);
        t.Speed = 1;
        for (var i = 0; i < 12; i++) t.Run(31_000);
        t.Switched.Should().BeEmpty();
        Fail(t);
        t.Switched.Should().Equal("B");
        t.Drops.Should().BeEmpty();
    }

    [Fact]
    public void The_search_goes_past_three_dead_candidates_and_starts_over_at_the_end()
    {
        var t = new Rig { Cands = ["A", "B", "C", "D", "E"], Works = ["E"] };
        for (var i = 0; i < 20 && t.Switched.Count == 0; i++) Fail(t);
        t.Switched.Should().Equal("E");
        var u = new Rig { Cands = ["A", "B", "C", "D"], Works = [] };
        for (var i = 0; i < 20; i++) Fail(u);
        u.Works = ["B"]; // the first one tried is back
        for (var i = 0; i < 40 && u.Switched.Count == 0; i++) Fail(u);
        u.Switched.Should().Equal("B");
    }
}
