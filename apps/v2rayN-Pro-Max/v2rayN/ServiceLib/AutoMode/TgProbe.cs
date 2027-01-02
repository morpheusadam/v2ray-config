using System.Buffers.Binary;
using System.Net;
using System.Net.Sockets;
using System.Security.Cryptography;

namespace ServiceLib.AutoMode;

/// <summary>
/// Asks Telegram itself for an answer through an MTProto proxy. An open port proves nothing: on a cut, or behind a
/// filter, plenty of addresses accept a connection. Only a `resPQ` carrying our own nonce comes from Telegram.
/// The same test as the phone app's TgProbe.kt.
/// </summary>
public static class TgProbe
{
    private const int Dc = 2;
    private const uint ReqPqMulti = 0xbe7e8ef1;
    private const uint ResPq = 0x05162463;
    private const int MaxRecord = 17_000;

    /// <summary>Milliseconds from the question to Telegram's answer, or null when none came in time.</summary>
    public static async Task<int?> PingAsync(TgProxy p, IPAddress address, TimeSpan timeout, CancellationToken stop = default)
    {
        using var cts = CancellationTokenSource.CreateLinkedTokenSource(stop);
        cts.CancelAfter(timeout);
        var ct = cts.Token;
        try
        {
            using var socket = new Socket(address.AddressFamily, SocketType.Stream, ProtocolType.Tcp) { NoDelay = true };
            await socket.ConnectAsync(address, p.Port, ct);
            await using var net = new NetworkStream(socket);
            var nonce = RandomNumberGenerator.GetBytes(16);
            var (header, enc, dec) = Obfuscation(p);
            byte[] question = [.. header, .. enc.Update(Frame(ReqPq(nonce), p.Padded))];
            Func<int, Task<byte[]>> read = async n => dec.Update(await ReadAsync(net, n, ct));
            if (p.Domain is not null)
            {
                await FakeTlsAsync(net, p.Key, p.Domain, ct);
                question = [0x14, 3, 3, 0, 1, 1, 0x17, 3, 3, .. Short(question.Length), .. question];
                read = TlsBody(net, dec, ct);
            }
            var watch = Stopwatch.StartNew();
            await net.WriteAsync(question, ct);
            return await IsAnswerAsync(read, nonce) ? Math.Max(1, (int)watch.ElapsedMilliseconds) : null;
        }
        catch (Exception)
        {
            return null;
        }
    }

    private static async Task<byte[]> ReadAsync(Stream s, int n, CancellationToken ct)
    {
        var b = new byte[n];
        await s.ReadExactlyAsync(b, ct);
        return b;
    }

    /// <summary>One whole TLS record, header included.</summary>
    private static async Task<byte[]> RecordAsync(Stream s, CancellationToken ct)
    {
        var h = await ReadAsync(s, 5, ct);
        var n = (h[3] << 8) | h[4];
        return h[1] == 3 && n <= MaxRecord ? [.. h, .. await ReadAsync(s, n, ct)] : throw new IOException("not TLS");
    }

    private static Func<int, Task<byte[]>> TlsBody(Stream s, Ctr dec, CancellationToken ct)
    {
        byte[] buf = [];
        return async n =>
        {
            while (buf.Length < n)
            {
                var r = await RecordAsync(s, ct);
                buf = r[0] switch
                {
                    0x17 => [.. buf, .. dec.Update(r[5..])],
                    0x14 => buf,
                    _ => throw new IOException("unexpected record"),
                };
            }
            var part = buf[..n];
            buf = buf[n..];
            return part;
        };
    }

    private static async Task<bool> IsAnswerAsync(Func<int, Task<byte[]>> read, byte[] nonce)
    {
        var n = BinaryPrimitives.ReadInt32LittleEndian(await read(4)) & 0x7fffffff;
        if (n is < 40 or > 4096)
        {
            return false;
        }
        var d = await read(n);
        return BinaryPrimitives.ReadInt64LittleEndian(d) == 0 && BinaryPrimitives.ReadUInt32LittleEndian(d.AsSpan(20)) == ResPq
            && d.AsSpan(24, 16).SequenceEqual(nonce);
    }

    private static byte[] ReqPq(byte[] nonce)
    {
        var now = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();
        var b = new byte[40];
        BinaryPrimitives.WriteInt64LittleEndian(b.AsSpan(8), (((now / 1000) << 32) | (((now % 1000) << 32) / 1000)) & ~3L);
        BinaryPrimitives.WriteInt32LittleEndian(b.AsSpan(16), 20);
        BinaryPrimitives.WriteUInt32LittleEndian(b.AsSpan(20), ReqPqMulti);
        nonce.CopyTo(b, 24);
        return b;
    }

    private static byte[] Frame(byte[] body, bool padded)
    {
        byte[] all = padded ? [.. body, .. RandomNumberGenerator.GetBytes(RandomNumberGenerator.GetInt32(4) * 4)] : body;
        var size = new byte[4];
        BinaryPrimitives.WriteInt32LittleEndian(size, all.Length);
        return [.. size, .. all];
    }

    /// <summary>MTProto "obfuscated2": the 64-byte opening plus the ciphers both directions use after it.</summary>
    private static (byte[] Header, Ctr Enc, Ctr Dec) Obfuscation(TgProxy p)
    {
        byte[] b;
        do
        {
            b = RandomNumberGenerator.GetBytes(64);
        } while (IsReserved(b));
        b.AsSpan(56, 4).Fill((byte)(p.Padded ? 0xdd : 0xee));
        (b[60], b[61]) = (Dc, 0);
        var back = b[8..56];
        Array.Reverse(back);
        var enc = new Ctr(SHA256.HashData([.. b[8..40], .. p.Key]), b[40..56]);
        var dec = new Ctr(SHA256.HashData([.. back[..32], .. p.Key]), back[32..48]);
        return ([.. b[..56], .. enc.Update(b)[56..64]], enc, dec);
    }

    /// <summary>Openings that would be read as another protocol.</summary>
    private static bool IsReserved(byte[] b) =>
        b[0] == 0xef || BinaryPrimitives.ReadInt32BigEndian(b.AsSpan(4)) == 0
        || BinaryPrimitives.ReadUInt32BigEndian(b) is 0x48454144 or 0x504f5354 or 0x47455420 or 0x4f505449 or 0x16030102 or 0xeeeeeeee or 0xdddddddd;

    /// <summary>The TLS 1.3 handshake an "ee" proxy expects: both sides prove the secret inside their `random` field.</summary>
    private static async Task FakeTlsAsync(Stream s, byte[] key, byte[] domain, CancellationToken ct)
    {
        var hello = ClientHello(domain);
        var mac = HMACSHA256.HashData(key, hello);
        var time = new byte[4];
        BinaryPrimitives.WriteInt32LittleEndian(time, (int)DateTimeOffset.UtcNow.ToUnixTimeSeconds());
        for (var i = 0; i < 4; i++)
        {
            mac[28 + i] ^= time[i];
        }
        mac.CopyTo(hello, 11);
        await s.WriteAsync(hello, ct);
        byte[] reply = [.. await RecordAsync(s, ct), .. await RecordAsync(s, ct), .. await RecordAsync(s, ct)];
        if (reply[0] != 0x16 || reply.Length < 43)
        {
            throw new IOException("no TLS reply");
        }
        var theirs = reply[11..43];
        reply.AsSpan(11, 32).Clear();
        if (!HMACSHA256.HashData(key, (byte[])[.. mac, .. reply]).AsSpan().SequenceEqual(theirs))
        {
            throw new IOException("the real site behind the name answered, not the proxy");
        }
    }

    private static byte[] ClientHello(byte[] domain)
    {
        static byte[] Ext(int type, byte[] d) => [.. Short(type), .. Short(d.Length), .. d];
        static byte[] Hex(string h) => Convert.FromHexString(h);
        var ciphers = Hex("130113021303c02bc02fc02cc030cca9cca8c013c014009c009d002f0035");
        byte[] head = [3, 3, .. new byte[32], 32, .. RandomNumberGenerator.GetBytes(32), .. Short(ciphers.Length), .. ciphers, 1, 0];
        byte[] exts =
        [
            .. Ext(0, [.. Short(domain.Length + 3), 0, .. Short(domain.Length), .. domain]),
            .. Ext(23, []),
            .. Ext(0xff01, [0]),
            .. Ext(10, Hex("0006001d00170018")),
            .. Ext(11, Hex("0100")),
            .. Ext(16, Hex("000c02683208687474702f312e31")),
            .. Ext(13, Hex("001004030804040105030805050108060601")),
            .. Ext(51, [.. Hex("0024001d0020"), .. RandomNumberGenerator.GetBytes(32)]),
            .. Ext(45, Hex("0101")),
            .. Ext(43, Hex("0403040303")),
        ];
        // The proxies take a 517-byte record only, the size browsers pad to.
        var pad = 508 - head.Length - 2 - exts.Length - 4;
        if (pad >= 0)
        {
            exts = [.. exts, .. Ext(21, new byte[pad])];
        }
        byte[] body = [.. head, .. Short(exts.Length), .. exts];
        byte[] hs = [1, 0, .. Short(body.Length), .. body];
        return [0x16, 3, 1, .. Short(hs.Length), .. hs];
    }

    private static byte[] Short(int n) => [(byte)(n >> 8), (byte)(n & 0xff)]; // the project checks for overflow

    /// <summary>AES in counter mode, which .NET does not offer by itself.</summary>
    public sealed class Ctr(byte[] key, byte[] iv)
    {
        private readonly Aes _aes = Create(key);
        private readonly byte[] _counter = (byte[])iv.Clone();
        private byte[] _pad = [];
        private int _at;

        private static Aes Create(byte[] key)
        {
            var aes = Aes.Create();
            aes.Key = key;
            return aes;
        }

        public byte[] Update(byte[] data)
        {
            var result = new byte[data.Length];
            for (var i = 0; i < data.Length; i++)
            {
                if (_at == _pad.Length)
                {
                    _pad = _aes.EncryptEcb(_counter, PaddingMode.None);
                    _at = 0;
                    for (var k = 15; k >= 0 && unchecked(++_counter[k]) == 0; k--)
                    {
                    }
                }
                result[i] = (byte)(data[i] ^ _pad[_at++]);
            }
            return result;
        }
    }
}
