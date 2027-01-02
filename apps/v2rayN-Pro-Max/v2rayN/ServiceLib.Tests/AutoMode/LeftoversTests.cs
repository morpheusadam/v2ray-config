using System.Diagnostics;
using AwesomeAssertions;
using ServiceLib.AutoMode;
using ServiceLib.Services;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class LeftoversTests
{
    private static Process Sleep() => Process.Start("sleep", "60")!;

    [Fact]
    public void Only_the_core_of_a_dead_program_is_ended()
    {
        if (!OperatingSystem.IsLinux())
        {
            return;
        }
        var file = Path.GetTempFileName();
        using var owner = Sleep();
        using var orphan = Sleep();
        using var mine = Sleep();
        using var other = Sleep();
        try
        {
            CoreLeftovers.Add(file, orphan.Id, owner.Id);
            CoreLeftovers.Add(file, mine.Id, Environment.ProcessId);
            // the same number with another start time or another file is somebody else's process
            var p = File.ReadAllLines(file)[0].Split(' ', 5);
            File.AppendAllText(file, $"{other.Id} 1 {p[2]} {p[3]} {p[4]}\nrubbish\n");
            var o = File.ReadAllLines(file)[1].Split(' ', 5);
            CoreLeftovers.Clean(file).Should().Be(0, "every owner is alive");

            File.WriteAllText(file, $"{string.Join(' ', p)}\n{string.Join(' ', o)}\n{other.Id} 1 {p[2]} {p[3]} {p[4]}\n{other.Id} {p[1]} {p[2]} {p[3]} /somewhere/xray\n");
            owner.Kill();
            owner.WaitForExit();
            CoreLeftovers.Clean(file).Should().Be(1);
            orphan.WaitForExit(3000).Should().BeTrue();
            mine.HasExited.Should().BeFalse();
            other.HasExited.Should().BeFalse();
            File.ReadAllLines(file).Should().ContainSingle().Which.Should().StartWith($"{mine.Id} ");
        }
        finally
        {
            foreach (var x in new[] { owner, orphan, mine, other })
            {
                try { x.Kill(); } catch (InvalidOperationException) { }
            }
            File.Delete(file);
        }
    }

    [Theory]
    [InlineData(-1, LinkState.NoAnswer)]
    [InlineData(0, LinkState.NoAnswer)]
    [InlineData(1, LinkState.Working)]
    [InlineData(2999, LinkState.Working)]
    [InlineData(3000, LinkState.Slow)]
    public void Status_says_what_the_check_found(int ms, LinkState state) => LinkStatus.Of(ms).Should().Be(state);
}
