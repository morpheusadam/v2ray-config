using AwesomeAssertions;
using ServiceLib.AutoMode;
using ServiceLib.Enums;
using ServiceLib.Models.Entities;
using ServiceLib.Services;
using Xunit;

namespace ServiceLib.Tests.AutoMode;

public class AutoRunTests
{
    private static ProfileItem P(string id, string sub = "", int port = 443, EConfigType type = EConfigType.VLESS) =>
        new() { IndexId = id, Subid = sub, Port = port, ConfigType = type };

    [Fact]
    public void SavedServersComeFirstAndListsOfARunLast()
    {
        ProfileItem[] all =
        [
            P("national", NationalFeed.GroupId), P("top", AutoModeService.TopGroupId), P("scratch", "automode-pool-1"),
            P("mine"), P("older-good"), P("newest-good", AutoModeService.TopGroupId), P("in-use"),
            P(StableLineHost.ProfileId), P("no-port", port: 0), P("custom", type: EConfigType.Custom),
        ];
        AutoModeService.SavedOrder(all, "in-use", ["newest-good", "older-good", "newest-good", "gone"])
            .Select(p => p.IndexId).Should().Equal("in-use", "newest-good", "older-good", "mine", "top", "national");
    }
}
