using AwesomeAssertions;
using ServiceLib.AutoMode;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class LiveGuardTests
{
    [Fact]
    public void Two_failed_probes_switch_then_governor_defers()
    {
        long now = 0;
        var loop = new LiveGuardLoop(new HealthHysteresis(), new SwitchGovernor(), () => now);
        loop.Tick(() => false, () => null, 100).Should().Be(LiveGuardLoop.Action.None);
        now = 6000;
        loop.Tick(() => false, () => null, 100).Should().Be(LiveGuardLoop.Action.SwitchDead);
    }

    [Fact]
    public void Slow_speed_sample_switches()
    {
        long now = 0;
        var loop = new LiveGuardLoop(new HealthHysteresis(), new SwitchGovernor(), () => now);
        loop.Tick(() => true, () => 10, 100).Should().Be(LiveGuardLoop.Action.SwitchSlow);
    }

    [Fact]
    public void Settings_default_on_and_pool_clamped()
    {
        var s = new LiveGuardSettings { PoolSize = 99 };
        s.Enabled.Should().BeTrue();
        s.Brain.Timeouts.Should().BeTrue();
        s.ClampedPool.Should().Be(10);
        new LiveGuardSettings { PoolSize = 1 }.ClampedPool.Should().Be(3);
    }

    [Fact]
    public void FileKv_roundtrips()
    {
        var p = Path.Combine(Path.GetTempPath(), "amkv-" + Guid.NewGuid().ToString("N") + ".json");
        try
        {
            var a = new FileKv(p);
            a.Put("k", "v");
            new FileKv(p).Get("k").Should().Be("v");
            a.Remove("k");
            new FileKv(p).Get("k").Should().BeNull();
        }
        finally { File.Delete(p); }
    }
}
