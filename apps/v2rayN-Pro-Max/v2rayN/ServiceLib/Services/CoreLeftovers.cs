namespace ServiceLib.Services;

/// <summary>
/// Linux has no job object that takes the cores down with a killed program, so every core is written down
/// and the next start ends the ones whose program is gone. The kernel's own death signal is no option: it
/// fires when the starting thread ends, which for a pool thread is in the middle of a working connection.
/// </summary>
public static class CoreLeftovers
{
    private static readonly Lock _lock = new();
    private static string FilePath => Utils.GetConfigPath("cores.txt");

    public static void Add(int pid)
    {
        if (Utils.IsLinux())
        {
            Add(FilePath, pid, Environment.ProcessId);
        }
    }

    public static void Clean()
    {
        if (Utils.IsLinux())
        {
            var n = Clean(FilePath);
            if (n > 0)
            {
                Logging.SaveLog($"Ended {n} cores left by an earlier run");
            }
        }
    }

    public static void Add(string file, int pid, int owner)
    {
        try
        {
            if (Started(pid) is { } start && Started(owner) is { } ownerStart && Exe(pid) is { } exe)
            {
                lock (_lock)
                {
                    File.AppendAllText(file, $"{pid} {start} {owner} {ownerStart} {exe}\n");
                }
            }
        }
        catch (Exception ex)
        {
            Logging.SaveLog(nameof(CoreLeftovers), ex);
        }
    }

    /// <summary>Ends a core only when its number, start time and file all match and the program that started it is gone.</summary>
    public static int Clean(string file)
    {
        var ended = 0;
        try
        {
            if (!File.Exists(file))
            {
                return 0;
            }
            var keep = new List<string>();
            foreach (var line in File.ReadAllLines(file))
            {
                var p = line.Split(' ', 5);
                if (p.Length != 5 || !int.TryParse(p[0], out var pid) || !int.TryParse(p[2], out var owner)
                    || Started(pid) != p[1] || Exe(pid) != p[4])
                {
                    continue;
                }
                if (Started(owner) == p[3])
                {
                    keep.Add(line);
                    continue;
                }
                try
                {
                    using var core = Process.GetProcessById(pid);
                    core.Kill();
                    core.WaitForExit(2000);
                    ended++;
                }
                catch (Exception ex)
                {
                    Logging.SaveLog(nameof(CoreLeftovers), ex);
                }
            }
            File.WriteAllLines(file, keep);
        }
        catch (Exception ex)
        {
            Logging.SaveLog(nameof(CoreLeftovers), ex);
        }
        return ended;
    }

    /// <summary>Start time in kernel ticks: with the number it names one process until the next boot.</summary>
    private static string? Started(int pid)
    {
        try
        {
            var stat = File.ReadAllText($"/proc/{pid}/stat");
            var f = stat[(stat.LastIndexOf(')') + 2)..].Split(' ');
            return f[0] is "Z" or "X" ? null : f[19];
        }
        catch (Exception)
        {
            return null;
        }
    }

    private static string? Exe(int pid)
    {
        try
        {
            return new FileInfo($"/proc/{pid}/exe").LinkTarget?.Replace(" (deleted)", "");
        }
        catch (Exception)
        {
            return null;
        }
    }
}
