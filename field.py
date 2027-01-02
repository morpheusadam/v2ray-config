#!/usr/bin/env python3
"""Field test: the feed's best servers tested from a real Iranian ISP.

GitHub runners (verify.yml) sit in the US, so a server they reach can still be blocked
or crawl inside Iran. This runs on a machine inside Iran (systemd timer, hourly), tunnels
through each candidate with plain xray (socks inbound on localhost only, nothing
system-wide) and opens YouTube. One try is a coin flip on a filtered line (a good server
fails about half of them), so every server gets TRIES tries and the counts are kept across
runs, fading with HALF_LIFE_H. Output: subs/verify/field.json, and right after it the top of
app/feed.json (verify.iran_first), without waiting for the next verify.yml run.

usage: field.py [--push] [--full] [--max N] [--workers N] [--timeout S]
  default: only servers that opened from here lately. --full: the whole pool, closed ports dropped first.
"""
import sys, glob, random, json, base64, subprocess, tempfile, os, time, socket, argparse, contextlib, urllib.parse as up
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
from pathlib import Path

HERE = Path(__file__).resolve().parent
XRAY = os.environ.get("XRAY") or os.path.expanduser("~/.local/share/v2rayN-Pro-Max/bin/xray/xray")
BYTES = int(os.environ.get("FIELD_BYTES", "200000"))
MIN_KBS = 25            # slower than this through the tunnel = not usable
OUT = HERE / "subs" / "verify" / "field.json"
SITE = "https://www.youtube.com/generate_204"
TRIES = 3
PORTS = 12              # with --workers 5: more at once and a home 4G modem drops everybody's connections
HALF_LIFE_H = 6.0       # how fast an old result stops counting
def b64d(s):
    s = s.strip().replace('-', '+').replace('_', '/')
    return base64.b64decode(s + '=' * (-len(s) % 4)).decode('utf-8', 'ignore')

def stream(q, net_default='tcp'):
    net = q.get('type', net_default) or 'tcp'
    sec = q.get('security', 'none') or 'none'
    s = {'network': net, 'security': sec}
    if sec == 'reality':
        s['realitySettings'] = {'serverName': q.get('sni', ''), 'fingerprint': q.get('fp') or 'chrome',
                                'publicKey': q.get('pbk', ''), 'shortId': q.get('sid', ''), 'spiderX': q.get('spx', '')}
    elif sec == 'tls':
        t = {'serverName': q.get('sni') or q.get('host', ''), 'fingerprint': q.get('fp') or 'chrome',
             'allowInsecure': q.get('allowInsecure') in ('1', 'true')}
        if q.get('alpn'): t['alpn'] = q['alpn'].split(',')
        s['tlsSettings'] = t
    if net == 'ws':
        s['wsSettings'] = {'path': q.get('path', '/'), 'headers': {'Host': q.get('host', '')}}
    elif net == 'grpc':
        s['grpcSettings'] = {'serviceName': q.get('serviceName', '')}
    elif net in ('httpupgrade',):
        s['httpupgradeSettings'] = {'path': q.get('path', '/'), 'host': q.get('host', '')}
    elif net in ('xhttp', 'splithttp'):
        s['network'] = 'xhttp'; s['xhttpSettings'] = {'path': q.get('path', '/'), 'host': q.get('host', ''), 'mode': q.get('mode', 'auto')}
    elif net == 'tcp' and q.get('headerType') == 'http':
        s['tcpSettings'] = {'header': {'type': 'http', 'request': {'path': [q.get('path', '/')], 'headers': {'Host': [q.get('host', '')]}}}}
    return s

def outbound(link):
    link = link.strip()
    sch = link.split('://', 1)[0].lower()
    if sch == 'vmess':
        j = json.loads(b64d(link[8:]))
        q = {'type': j.get('net', 'tcp'), 'security': 'tls' if j.get('tls') == 'tls' else 'none', 'sni': j.get('sni', ''),
             'host': j.get('host', ''), 'path': j.get('path', '/'), 'serviceName': j.get('path', ''), 'fp': j.get('fp', ''),
             'headerType': j.get('type', '')}
        return {'protocol': 'vmess', 'settings': {'vnext': [{'address': j['add'], 'port': int(j['port']),
                'users': [{'id': j['id'], 'alterId': int(j.get('aid', 0) or 0), 'security': j.get('scy', 'auto') or 'auto'}]}]},
                'streamSettings': stream(q)}
    u = up.urlsplit(link)
    q = {k: v[0] for k, v in up.parse_qs(u.query, keep_blank_values=True).items()}
    host, port = u.hostname, u.port
    user = up.unquote(u.username or '')
    if sch == 'vless':
        usr = {'id': user, 'encryption': q.get('encryption', 'none') or 'none'}
        if q.get('flow'): usr['flow'] = q['flow']
        return {'protocol': 'vless', 'settings': {'vnext': [{'address': host, 'port': port, 'users': [usr]}]}, 'streamSettings': stream(q)}
    if sch == 'trojan':
        q.setdefault('security', 'tls')
        return {'protocol': 'trojan', 'settings': {'servers': [{'address': host, 'port': port, 'password': user}]}, 'streamSettings': stream(q)}
    if sch == 'ss':
        if u.password is None:
            try: m, p = b64d(u.username).split(':', 1)
            except Exception: m, p = up.unquote(u.username).split(':', 1)
        else:
            m, p = up.unquote(u.username), up.unquote(u.password)
        return {'protocol': 'shadowsocks', 'settings': {'servers': [{'address': host, 'port': port, 'method': m, 'password': p}]}}
    if sch == 'wireguard':
        addr = [a for a in up.unquote(q.get('address', '172.16.0.2/32')).split(',') if a]
        res = [int(x) for x in up.unquote(q.get('reserved', '')).split(',') if x.strip().isdigit()]
        pk = up.unquote(u.username or '')
        peer = {'publicKey': up.unquote(q.get('publickey', '')), 'endpoint': f'{host}:{port}'}
        st = {'secretKey': pk, 'address': addr, 'peers': [peer], 'mtu': int(q.get('mtu', 1280) or 1280)}
        if res: st['reserved'] = res
        return {'protocol': 'wireguard', 'settings': st}
    raise ValueError('unsupported ' + sch)

def free_port():
    s = socket.socket(); s.bind(('127.0.0.1', 0)); p = s.getsockname()[1]; s.close(); return p

@contextlib.contextmanager
def tunnel(link):
    """`host:port` of a local socks inbound that leaves through [link]; None when xray refuses it."""
    ob = outbound(link); ob['tag'] = 'out'
    port = free_port()
    cfg = {'log': {'loglevel': 'none'}, 'inbounds': [{'listen': '127.0.0.1', 'port': port, 'protocol': 'socks', 'settings': {'udp': False}}],
           'outbounds': [ob]}
    fd, path = tempfile.mkstemp(suffix='.json'); os.write(fd, json.dumps(cfg).encode()); os.close(fd)
    p = subprocess.Popen([XRAY, 'run', '-c', path], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    try:
        time.sleep(0.8)
        yield None if p.poll() is not None else f'127.0.0.1:{port}'
    finally:
        p.kill(); p.wait(); os.unlink(path)


def fetch(proxy, url, timeout):
    r = subprocess.run(['curl', '-s', '-o', os.devnull, '-w', '%{http_code} %{time_total} %{speed_download}', '-m', str(timeout),
                        '--socks5-hostname', proxy, url], capture_output=True, text=True)
    code, sec, spd = (r.stdout.split() + ['0', '0', '0'])[:3]
    return code, int(float(sec) * 1000), float(spd) / 1024


def test(link, timeout):
    """(opened, missed, median ms, kB/s); None when our parser or xray refuses the link."""
    try:
        outbound(link)
    except Exception:
        return None
    with tunnel(link) as proxy:
        if not proxy:
            return None
        ms, sp = [], 0.0
        for i in range(TRIES):
            code, t, _ = fetch(proxy, SITE, timeout)
            if code == '204':
                ms.append(t)
            elif i == 1 and not ms:
                return (0, 2, 0, 0.0)           # two misses in a row: dead, save the third wait
        code, _, sp = fetch(proxy, f'https://speed.cloudflare.com/__down?bytes={BYTES}', timeout + 5)
        return (len(ms), TRIES - len(ms), sorted(ms)[len(ms) // 2], sp if code == '200' else 0.0)


def port_open(link):
    """Measured on this line: a reachable server always answers TCP within 0.8 s, so one short try is enough."""
    try:
        ob = outbound(link)
        st = ob['settings']
        if ob['protocol'] == 'wireguard':
            return True
        srv = (st.get('vnext') or st.get('servers'))[0]
        with socket.create_connection((srv['address'], srv['port']), timeout=1.5):
            return True
    except Exception:
        return False


def key_of(uri):
    sys.path.insert(0, str(HERE))
    import verify as V
    return V.key_of(uri)


def load_hist():
    try:
        j = json.loads(OUT.read_text(encoding="utf-8"))
        return j["keys"] if j.get("v") == 2 else {}
    except Exception:
        return {}


def fade(keys, at):
    """Old counts lose half their weight every HALF_LIFE_H; what no longer says anything is dropped."""
    out = {}
    for k, r in keys.items():
        w = 0.5 ** (max(0.0, at - r["at"]) / 3600 / HALF_LIFE_H)
        ok, fail = r["ok"] * w, r["fail"] * w
        if ok >= 0.05 or (fail >= 0.5 and not r["ok"]):
            out[k] = {**r, "ok": round(ok, 3), "fail": round(fail, 3), "at": int(at)}
    return out


def candidates(limit, hist, full):
    out = [r["u"] for r in sorted(hist.values(), key=lambda r: -r["ok"]) if r.get("u")]
    if full or not out:
        for name in ("national.json", "feed.json"):
            try:
                out += [e["u"] for e in json.loads((HERE / "app" / name).read_text(encoding="utf-8")).get("top", [])]
            except Exception:
                pass
        for name in ("verified", "all"):
            f = HERE / "subs" / "bundles" / f"{name}.txt"
            if f.exists():
                l = [x.strip() for x in f.read_text(encoding="utf-8").splitlines() if "://" in x and not x.startswith("#")]
                # "all" is far bigger than one run: another random slice every time
                out += random.sample(l, min(len(l), limit * 2)) if name == "all" else l
    res = {}
    for u in out:
        k = key_of(u)
        if k and k not in res:
            res[k] = u
        if len(res) >= limit:
            break
    return list(res.items())


def baseline():
    r = subprocess.run(['curl', '-s', '-o', os.devnull, '-w', '%{speed_download}', '-m', '15',
                        # not speed.cloudflare.com: it is blocked in Iran, so the baseline was always 0
                        '-r', f'0-{BYTES - 1}', 'https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/all.txt'],
                       capture_output=True, text=True)
    try:
        return float(r.stdout.strip()) / 1024
    except ValueError:
        return 0.0


def country():
    # Half of the new connections to Cloudflare die on this line, and one miss used to skip the whole run.
    for url in ("https://www.cloudflare.com/cdn-cgi/trace", "https://ipinfo.io/country", "http://ip-api.com/line/?fields=countryCode") * 3:
        r = subprocess.run(['curl', '-s', '-m', '6', '--noproxy', '*', url], capture_output=True, text=True)
        for line in r.stdout.splitlines():
            c = line.removeprefix("loc=").strip()
            if len(c) == 2 and c.isupper():
                return c
    return ""


def git(*a):
    return subprocess.run(["git", "-C", str(HERE), *a], capture_output=True, text=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--push", action="store_true")
    ap.add_argument("--full", action="store_true")
    ap.add_argument("--max", type=int, default=2000)
    ap.add_argument("--workers", type=int, default=5)
    ap.add_argument("--timeout", type=int, default=8)
    a = ap.parse_args()
    if a.push:
        git("pull", "--rebase", "--autostash", "-q")
    base, loc = baseline(), country()
    if loc != "IR" or not base:
        # The laptop is abroad, behind a VPN, or offline: a verdict from here would be wrong.
        print(f"field: skipped, line is {loc or 'unknown'}, baseline {base:.0f} kB/s")
        return 0
    hist = load_hist()
    cand = candidates(a.max, hist, a.full)
    with ThreadPoolExecutor(PORTS) as ex:
        up_ = list(ex.map(lambda c: port_open(c[1]), cand))
    todo = [c for c, o in zip(cand, up_) if o]
    with ThreadPoolExecutor(a.workers) as ex:
        res = dict(zip((k for k, _ in todo), ex.map(lambda c: test(c[1], a.timeout), todo)))
    at = time.time()
    keys, n_ok = fade(hist, at), 0
    for (k, u), o in zip(cand, up_):
        r = res.get(k) if o else (0, TRIES, 0, 0.0)
        if r is None or (not o and k not in hist):
            continue                                  # no verdict / never worked and closed: not worth a row
        ok, fail, d, sp = r
        old = keys.get(k, {"ok": 0, "fail": 0})
        n_ok += ok > 0
        keys[k] = {"ok": round(old["ok"] + ok, 3), "fail": round(old["fail"] + fail, 3), "at": int(at),
                   "d": d or old.get("d", 0), "sp": round(sp) or old.get("sp", 0)}
        if keys[k]["ok"] > 0:
            keys[k]["u"] = u
    stamp = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    import guard        # a test result must not be the way a private server gets in
    private = guard.owners_filter([u for _, u in cand])
    keys = {k: v for k, v in keys.items() if not private.key(k) and not (v.get("u") and private(v["u"]))}
    report = json.dumps({"v": 2, "ranAt": stamp, "where": "IR", "baselineKBs": round(base),
                         "tested": len(todo), "ok": n_ok, "keys": keys}, separators=(",", ":"), sort_keys=True) + "\n"
    print(f"field: {n_ok} of {len(todo)} open ports ({len(cand)} servers) opened YouTube from Iran, baseline {base:.0f} kB/s")
    import verify as V
    for _ in range(4 if a.push else 1):
        if a.push:      # verify.yml rewrites the same feed: always rank on top of its newest version
            git("fetch", "-q")
            git("checkout", "-q", "--", "subs", "app", "proxies", "README*.md")
            git("reset", "-q", "--keep", "@{u}")
        OUT.parent.mkdir(parents=True, exist_ok=True)
        OUT.write_text(report, encoding="utf-8")
        V.iran_refresh()
        pools = glob.glob(os.environ.get("V2RV_POOLS", ""))      # what this machine collected and tested itself
        guard.approve([p for p in pools if p.endswith(".txt")], [p for p in pools if p.endswith(".jsonl")])
        guard.clean()       # raises = nothing is pushed
        if not a.push:
            break
        git("add", "subs", "app", "proxies", "README*.md")
        git("-c", "user.name=morpheusadam", "-c", "user.email=morpheusadam@users.noreply.github.com",
            "commit", "-q", "-m", f"Field: {n_ok}/{len(todo)} open from inside Iran")
        if git("push", "-q").returncode == 0:
            print("field: pushed")
            return 0
        time.sleep(20)
    return 1 if a.push else 0


if __name__ == "__main__":
    sys.exit(main())
