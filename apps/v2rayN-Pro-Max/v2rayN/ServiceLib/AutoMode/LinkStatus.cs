namespace ServiceLib.AutoMode;

public enum LinkState { None, Checking, Working, Slow, NoAnswer }

/// <summary>What the last check of the running server found; the window shows this instead of "a server is selected".</summary>
public static class LinkStatus
{
    public const int SlowMs = 3000;
    public static LinkState State { get; private set; }
    public static DateTime At { get; private set; }
    public static event Action? Changed;

    public static LinkState Of(int ms) => ms <= 0 ? LinkState.NoAnswer : ms >= SlowMs ? LinkState.Slow : LinkState.Working;

    public static void Report(int ms) => Set(Of(ms));

    public static void Set(LinkState state)
    {
        (State, At) = (state, DateTime.Now);
        Changed?.Invoke();
    }

    public static string Text(LinkState state, DateTime at) => state switch
    {
        LinkState.None => ResUI.LinkNone,
        LinkState.Checking => ResUI.LinkChecking,
        LinkState.Working => string.Format(ResUI.LinkCheckedAt, ResUI.LinkWorking, at.ToString("HH:mm")),
        LinkState.Slow => string.Format(ResUI.LinkCheckedAt, ResUI.LinkSlow, at.ToString("HH:mm")),
        _ => string.Format(ResUI.LinkCheckedAt, ResUI.LinkNoAnswer, at.ToString("HH:mm")),
    };
}
