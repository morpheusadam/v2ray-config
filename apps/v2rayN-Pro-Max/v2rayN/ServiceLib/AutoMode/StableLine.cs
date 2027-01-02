using System.Buffers.Binary;
using System.Net.Security;

namespace ServiceLib.AutoMode;

/// <summary>
/// One local SOCKS5 proxy over many flapping servers. Each new connection is offered to the best servers
/// a moment apart; the first that answers carries it, so a server that just died costs a moment, not the
/// connection. Nobody is removed for failing: a dead server rests, is probed and comes back.
/// Every server is a local SOCKS port of a helper core.
/// </summary>
public sealed class StableLine : IDisposable
{
    public sealed class Server(string key, int port)
    {
        public string Key { get; } = key;
        public int Port { get; } = port;
        public long OkAt { get; internal set; }
        public int Fails { get; internal set; }
        public double Seconds { get; internal set; } = 3;
        public int Wins;
        internal long ProbedAt;
        internal volatile bool Doubt; // user traffic got no answer: the site or the server? a probe decides
        internal int Probing;
        public bool Alive => Fails == 0 && OkAt > 0;

        public void Good(double secs, long now)
        {
            (OkAt, Fails, Doubt) = (now, 0, false);
            Seconds = (Seconds * .7) + (secs * .3);
        }

        public void Bad()
        {
            Fails++;
            Doubt = false;
        }
    }

    private sealed class Pipe(Server server, Socket user)
    {
        public readonly Server Server = server;
        public readonly Socket User = user;
        public long Up;
        public long Down = Now;
    }

    public TimeSpan GiveUp { get; init; } = TimeSpan.FromSeconds(28);
    public TimeSpan AnswerTimeout { get; init; } = TimeSpan.FromSeconds(12);
    public Func<Server, CancellationToken, Task<bool>>? Probe { get; init; }
    public IReadOnlyList<Server> Servers => _servers;
    public int Port { get; private set; }
    public int Lost => _lost;

    private static long Now => Environment.TickCount64;
    private readonly CancellationTokenSource _cts = new();
    private readonly ConcurrentDictionary<Pipe, byte> _pipes = new();
    private volatile IReadOnlyList<Server> _servers = [];
    private TcpListener? _listener;
    private int _pending; // offers without an answer yet, over all connections
    private int _lost;

    /// <summary>Loopback only. Returns the port in use.</summary>
    public int Start(int port = 0)
    {
        _listener = new TcpListener(IPAddress.Loopback, port);
        _listener.Start();
        Port = ((IPEndPoint)_listener.LocalEndpoint).Port;
        _ = AcceptLoop();
        _ = WatchLoop();
        return Port;
    }

    /// <summary>New connections use the new list; open ones stay on the server that carries them.</summary>
    public void SetServers(IEnumerable<(string Key, int Port)> list)
    {
        var old = _servers.ToDictionary(s => s.Key);
        _servers = list.DistinctBy(t => t.Key).Select(t =>
        {
            var s = new Server(t.Key, t.Port);
            if (old.TryGetValue(t.Key, out var o))
            {
                (s.OkAt, s.Fails, s.Seconds, s.Wins) = (o.OkAt, o.Fails, o.Seconds, o.Wins);
            }
            return s;
        }).ToList();
    }

    public bool Uses(IReadOnlySet<int> ports) => _pipes.Keys.Any(p => ports.Contains(p.Server.Port));

    public void Dispose()
    {
        _cts.Cancel();
        _listener?.Stop();
    }

    /// <summary>Alive first, the quick one before the slow one; then the one seen alive last.</summary>
    public static List<Server> Rank(IEnumerable<Server> servers) =>
        servers.OrderBy(s => s.Alive ? 0 : s.Fails > 3 ? 2 : 1).ThenBy(s => s.Alive ? s.Seconds : -s.OkAt).ToList();

    /// <summary>Many unanswered dials at once choke a home modem.</summary>
    public static int MaxOffers(int pending) => pending < 24 ? 4 : pending < 60 ? 2 : 1;

    public static TimeSpan Gap(Server asked, int asks, int count)
    {
        var s = asked.Alive ? Math.Clamp(1.3 * asked.Seconds, .35, 1.5) : .25;
        return TimeSpan.FromSeconds(asks > count ? Math.Max(s, 1.5) : s);
    }

    /// <summary>Only bytes that may safely reach a site twice: a TLS hello, GET or HEAD.</summary>
    public static bool MayRepeat(ReadOnlySpan<byte> first) =>
        first.StartsWith("GET "u8) || first.StartsWith("HEAD "u8) || (first.Length > 2 && first[0] == 0x16 && first[1] == 3);

    private async Task AcceptLoop()
    {
        while (!_cts.IsCancellationRequested)
        {
            try
            {
                _ = Serve(await _listener!.AcceptSocketAsync(_cts.Token));
            }
            catch (Exception) when (_cts.IsCancellationRequested)
            {
                return;
            }
            catch (SocketException)
            {
                await Task.Delay(50);
            }
        }
    }

    private async Task Serve(Socket user)
    {
        using var _ = user;
        using var done = CancellationTokenSource.CreateLinkedTokenSource(_cts.Token);
        try
        {
            user.NoDelay = true;
            await using var u = new NetworkStream(user);
            var target = await ReadRequest(u, done.Token);
            if (target is null)
            {
                return;
            }
            // shortcut: on other ports a program that waits over 600 ms with its first bytes is taken for one that
            // listens first; race and read at once when such a program turns up
            var clientFirst = (target[^2] << 8 | target[^1]) is 80 or 443;
            var first = await ReadFirst(u, clientFirst ? 300_000 : 600, done.Token);
            if (first is { Length: 0 } || (first is null && clientFirst))
            {
                return;
            }

            (Server Server, NetworkStream Stream, byte[] Data) won;
            var once = first is not null && !MayRepeat(first);
            try
            {
                won = once ? await SendOnce(target, first!, done.Token) : await Race(target, first ?? [], done.Token);
            }
            catch (Exception)
            {
                Interlocked.Increment(ref _lost);
                return;
            }

            await using var s = won.Stream;
            Interlocked.Increment(ref won.Server.Wins);
            var pipe = new Pipe(won.Server, user);
            if (once)
            {
                (pipe.Up, pipe.Down) = (Now, 0); // waiting for its first answer
            }
            _pipes[pipe] = 0;
            try
            {
                await u.WriteAsync(won.Data, done.Token);
                await Task.WhenAll(Copy(u, s, () => pipe.Up = Now, done), Copy(s, u, () => pipe.Down = Now, done));
            }
            finally
            {
                _pipes.TryRemove(pipe, out var _);
                if (pipe.Down == 0)
                {
                    Interlocked.Increment(ref _lost);
                }
            }
        }
        catch (Exception)
        {
            // the program closed its side, or the line did: the connection is over either way
        }
    }

    private static async Task Copy(NetworkStream from, NetworkStream to, Action moved, CancellationTokenSource done)
    {
        var buf = new byte[65536];
        try
        {
            int n;
            while ((n = await from.ReadAsync(buf, done.Token)) > 0)
            {
                await to.WriteAsync(buf.AsMemory(0, n), done.Token);
                moved();
            }
            to.Socket.Shutdown(SocketShutdown.Send);
        }
        catch (Exception)
        {
            await done.CancelAsync(); // a broken side ends both directions; a clean end only closes one
        }
    }

    /// <summary>The SOCKS5 request as [atyp, address, port], ready to send on; null when it is not a TCP connect.</summary>
    private static async Task<byte[]?> ReadRequest(NetworkStream u, CancellationToken ct)
    {
        using var limit = CancellationTokenSource.CreateLinkedTokenSource(ct);
        limit.CancelAfter(TimeSpan.FromSeconds(30));
        var b = new byte[262];
        await u.ReadExactlyAsync(b.AsMemory(0, 2), limit.Token);
        if (b[0] != 5)
        {
            return null;
        }
        await u.ReadExactlyAsync(b.AsMemory(2, b[1]), limit.Token);
        await u.WriteAsync(new byte[] { 5, 0 }, limit.Token);
        await u.ReadExactlyAsync(b.AsMemory(0, 5), limit.Token);
        var rest = b[3] switch { 1 => 5, 3 => b[4] + 2, 4 => 17, _ => -1 };
        if (rest < 0)
        {
            return null;
        }
        var cmd = b[1];
        await u.ReadExactlyAsync(b.AsMemory(5, rest), limit.Token);
        await u.WriteAsync(new byte[] { 5, (byte)(cmd == 1 ? 0 : 7), 0, 1, 0, 0, 0, 0, 0, 0 }, limit.Token);
        return cmd == 1 ? b[3..(5 + rest)] : null; // no UDP: browsers fall back to TCP
    }

    /// <summary>The program's opening bytes, a TLS hello whole. Null: the far side speaks first. Empty: closed.</summary>
    private static async Task<byte[]?> ReadFirst(NetworkStream u, int waitMs, CancellationToken ct)
    {
        var buf = new byte[65536];
        int n;
        using (var wait = CancellationTokenSource.CreateLinkedTokenSource(ct))
        {
            wait.CancelAfter(waitMs);
            try
            {
                n = await u.ReadAsync(buf, wait.Token);
            }
            catch (OperationCanceledException) when (!ct.IsCancellationRequested)
            {
                return null;
            }
        }
        if (n > 5 && buf[0] == 0x16 && buf[1] == 3)
        {
            var need = Math.Min(buf.Length, 5 + BinaryPrimitives.ReadUInt16BigEndian(buf.AsSpan(3)));
            using var limit = CancellationTokenSource.CreateLinkedTokenSource(ct);
            limit.CancelAfter(TimeSpan.FromSeconds(10));
            while (n < need)
            {
                var m = await u.ReadAsync(buf.AsMemory(n), limit.Token);
                if (m == 0)
                {
                    return [];
                }
                n += m;
            }
        }
        return buf[..n];
    }

    /// <summary>A request that must not reach a site twice goes to the best server alone; the rest of its body follows at once.</summary>
    private async Task<(Server, NetworkStream, byte[])> SendOnce(byte[] target, byte[] first, CancellationToken ct)
    {
        var s = Rank(_servers).FirstOrDefault() ?? throw new IOException("no server");
        using var limit = CancellationTokenSource.CreateLinkedTokenSource(ct);
        limit.CancelAfter(AnswerTimeout);
        s.Doubt = true; // a probe tells soon whether it still works
        var stream = await Open(s.Port, target, limit.Token);
        try
        {
            await stream.WriteAsync(first, limit.Token);
            return (s, stream, []);
        }
        catch (Exception)
        {
            stream.Dispose();
            throw;
        }
    }

    /// <summary>Opens host:port through one server and waits for real bytes back. The core accepts at once, so only an answer proves anything.</summary>
    private async Task<(Server, NetworkStream, byte[])> Offer(Server s, byte[] target, byte[] first, TimeSpan timeout, CancellationToken ct)
    {
        Interlocked.Increment(ref _pending);
        var start = Now;
        NetworkStream? stream = null;
        using var limit = CancellationTokenSource.CreateLinkedTokenSource(ct);
        limit.CancelAfter(timeout);
        try
        {
            stream = await Open(s.Port, target, limit.Token);
            await stream.WriteAsync(first, limit.Token);
            var buf = new byte[65536];
            var n = await stream.ReadAsync(buf, limit.Token);
            if (n == 0)
            {
                throw new IOException("closed without an answer");
            }
            s.Good((Now - start) / 1000.0, Now);
            return (s, stream, buf[..n]);
        }
        catch (Exception)
        {
            stream?.Dispose();
            if (!ct.IsCancellationRequested)
            {
                s.Doubt = true;
            }
            throw;
        }
        finally
        {
            Interlocked.Decrement(ref _pending);
        }
    }

    private static async Task<NetworkStream> Open(int port, byte[] target, CancellationToken ct)
    {
        var socket = new Socket(AddressFamily.InterNetwork, SocketType.Stream, ProtocolType.Tcp) { NoDelay = true };
        try
        {
            await socket.ConnectAsync(IPAddress.Loopback, port, ct);
            var s = new NetworkStream(socket, true);
            await s.WriteAsync(new byte[] { 5, 1, 0 }, ct);
            var b = new byte[262];
            await s.ReadExactlyAsync(b.AsMemory(0, 2), ct);
            await s.WriteAsync((byte[])[5, 1, 0, .. target], ct);
            await s.ReadExactlyAsync(b.AsMemory(0, 5), ct);
            await s.ReadExactlyAsync(b.AsMemory(5, b[3] switch { 4 => 17, 3 => b[4] + 2, _ => 5 }), ct);
            return b[1] == 0 ? s : throw new IOException("refused");
        }
        catch (Exception)
        {
            socket.Dispose();
            throw;
        }
    }

    private async Task<(Server, NetworkStream, byte[])> Race(byte[] target, byte[] first, CancellationToken ct)
    {
        using var stop = CancellationTokenSource.CreateLinkedTokenSource(ct);
        var running = new Dictionary<Task<(Server, NetworkStream, byte[])>, Server>();
        var end = Now + (long)GiveUp.TotalMilliseconds;
        var asked = new HashSet<Server>();
        var asks = 0;
        try
        {
            while (Now < end)
            {
                ct.ThrowIfCancellationRequested();
                var order = Rank(_servers);
                var free = order.Where(s => !running.ContainsValue(s)).ToList();
                var gap = TimeSpan.FromSeconds(1);
                if (free.Count > 0 && running.Count < MaxOffers(Volatile.Read(ref _pending)))
                {
                    var s = free.FirstOrDefault(asked.Add) ?? free[asks % free.Count]; // everybody once, then around again
                    asks++;
                    gap = Gap(s, asks, order.Count);
                    running[Offer(s, target, first, AnswerTimeout, stop.Token)] = s;
                }

                var pause = Task.Delay(gap, stop.Token);
                await Task.WhenAny(running.Keys.Append<Task>(pause));
                foreach (var t in running.Keys.Where(t => t.IsCompleted).ToList())
                {
                    running.Remove(t);
                    if (!t.IsCompletedSuccessfully)
                    {
                        _ = t.Exception;
                        continue;
                    }
                    foreach (var silent in running.Values)
                    {
                        silent.Doubt = true; // asked earlier, still no answer
                    }
                    return t.Result;
                }
                if (running.Count == 0)
                {
                    await pause; // refused at once: keep the distance between asks
                }
            }
            throw new IOException("no server answered");
        }
        finally
        {
            await stop.CancelAsync();
            foreach (var t in running.Keys)
            {
                _ = t.ContinueWith(x =>
                {
                    if (x.IsCompletedSuccessfully)
                    {
                        x.Result.Item2.Dispose(); // answered in the same moment as the winner
                    }
                    else
                    {
                        _ = x.Exception;
                    }
                }, TaskScheduler.Default);
            }
        }
    }

    /// <summary>A real HTTPS 204 through the server.</summary>
    private static async Task<bool> DefaultProbe(Server s, CancellationToken ct)
    {
        const string host = "www.youtube.com";
        await using var raw = await Open(s.Port, [3, (byte)host.Length, .. Encoding.ASCII.GetBytes(host), 1, 187], ct);
        await using var tls = new SslStream(raw);
        await tls.AuthenticateAsClientAsync(new SslClientAuthenticationOptions { TargetHost = host }, ct);
        await tls.WriteAsync(Encoding.ASCII.GetBytes($"GET /generate_204 HTTP/1.1\r\nHost: {host}\r\nConnection: close\r\n\r\n"), ct);
        var b = new byte[12];
        await tls.ReadExactlyAsync(b, ct);
        return Encoding.ASCII.GetString(b).EndsWith(" 204");
    }

    /// <summary>Traffic that just worked is proof enough; long-dead servers are asked less often.</summary>
    public static bool ProbeDue(Server s, long now)
    {
        var every = s.Fails == 0 ? 10_000 : s.OkAt > 0 && now - s.OkAt < 7_200_000 ? 15_000 : 60_000;
        var last = Math.Max(s.ProbedAt, s.OkAt);
        return last == 0 || now - last > every || (s.Doubt && s.Fails == 0 && now - s.ProbedAt > 3_000);
    }

    private async Task WatchLoop()
    {
        using var gate = new SemaphoreSlim(4);
        while (!_cts.IsCancellationRequested)
        {
            // also the servers of a former list, as long as a connection is still on them
            foreach (var s in _servers.Concat(_pipes.Keys.Select(p => p.Server)).Distinct())
            {
                if (ProbeDue(s, Now) && Interlocked.Exchange(ref s.Probing, 1) == 0)
                {
                    _ = ProbeOne(s, gate);
                }
            }
            foreach (var p in _pipes.Keys)
            {
                // waiting for an answer on a dead server: close, so the program asks again
                if (p.Server.Fails >= 2 && p.Up > p.Down && Now - p.Up > 8_000)
                {
                    p.User.Close(0);
                }
            }
            try
            {
                await Task.Delay(1000, _cts.Token);
            }
            catch (OperationCanceledException)
            {
                return;
            }
        }
    }

    private async Task ProbeOne(Server s, SemaphoreSlim gate)
    {
        try
        {
            await gate.WaitAsync(_cts.Token);
            try
            {
                var start = s.ProbedAt = Now;
                using var limit = CancellationTokenSource.CreateLinkedTokenSource(_cts.Token);
                limit.CancelAfter(AnswerTimeout);
                if (await (Probe ?? DefaultProbe)(s, limit.Token))
                {
                    s.Good((Now - start) / 2000.0, Now); // two round trips against one for a first answer
                }
                else
                {
                    s.Bad();
                }
            }
            finally
            {
                gate.Release();
            }
        }
        catch (Exception)
        {
            if (!_cts.IsCancellationRequested)
            {
                s.Bad();
            }
        }
        finally
        {
            Volatile.Write(ref s.Probing, 0);
        }
    }
}
