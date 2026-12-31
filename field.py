#!/usr/bin/env python3
"""Field test: the feed's best servers tested from a real Iranian ISP.

GitHub runners (verify.yml) sit in the US, so a server they reach can still be blocked
or crawl inside Iran. This runs on a machine inside Iran (systemd timer, every 3 h,
before verify.yml), tunnels through each candidate with plain xray (socks inbound on
localhost only, nothing system-wide), fetches generate_204 and a small download, and
writes subs/verify/field.json. verify.py then drops servers that failed here and
puts the ones that worked first (README top 10, app/feed.json, top.txt).

usage: field.py [--push] [--max N] [--workers N] [--timeout S]
"""
import sys, json, base64, subprocess, tempfile, os, time, socket, argparse, contextlib, urllib.parse as up
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
from pathlib import Path

HERE = Path(__file__).resolve().parent
XRAY = os.environ.get("XRAY") or os.path.expanduser("~/.local/share/v2rayN-Pro-Max/bin/xray/xray")
BYTES = int(os.environ.get("FIELD_BYTES", "200000"))
MIN_KBS = 25            # slower than this through the tunnel = not usable
OUT = HERE / "subs" / "verify" / "field.json"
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


def test(link, timeout):
    try:
        outbound(link)
    except Exception as e:
        return ('PARSE', 0, str(e)[:60])
    with tunnel(link) as proxy:
        if not proxy:
            return ('BADCFG', 0, '')
        t0 = time.time()
        r = subprocess.run(['curl', '-s', '-o', os.devnull, '-w', '%{http_code}', '-m', str(timeout),
                            '--socks5-hostname', proxy, 'https://www.gstatic.com/generate_204'],
                           capture_output=True, text=True)
        ms = int((time.time() - t0) * 1000)
        if r.stdout.strip() != '204':
            return ('FAIL', ms, r.stdout.strip())
        r2 = subprocess.run(['curl', '-s', '-o', os.devnull, '-w', '%{http_code} %{speed_download}', '-m', str(timeout + 5),
                             '--socks5-hostname', proxy, f'https://speed.cloudflare.com/__down?bytes={BYTES}'],
                            capture_output=True, text=True)
        return ('OK', ms, r2.stdout.strip())


def key_of(uri):
    sys.path.insert(0, str(HERE))
    import verify as V
    return V.key_of(uri)


def candidates(limit):
    seen, out = set(), []
    for name in ("national.json", "feed.json"):
        try:
            for e in json.loads((HERE / "app" / name).read_text(encoding="utf-8")).get("top", []):
                out.append(e["u"])
        except Exception:
            pass
    vf = HERE / "subs" / "bundles" / "verified.txt"
    if vf.exists():
        out += [l.strip() for l in vf.read_text(encoding="utf-8").splitlines() if "://" in l and not l.startswith("#")]
    res = []
    for u in out:
        k = key_of(u)
        if k and k not in seen:
            seen.add(k)
            res.append((k, u))
        if len(res) >= limit:
            break
    return res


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
    r = subprocess.run(['curl', '-s', '-m', '15', '--noproxy', '*', 'https://www.cloudflare.com/cdn-cgi/trace'],
                       capture_output=True, text=True)
    return next((l[4:] for l in r.stdout.splitlines() if l.startswith('loc=')), '')


def git(*a):
    return subprocess.run(["git", "-C", str(HERE), *a], capture_output=True, text=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--push", action="store_true")
    ap.add_argument("--max", type=int, default=150)
    ap.add_argument("--workers", type=int, default=12)
    ap.add_argument("--timeout", type=int, default=8)
    a = ap.parse_args()
    if a.push:
        git("pull", "--rebase", "--autostash", "-q")
    base, loc = baseline(), country()
    if loc != "IR" or not base:
        # The laptop is abroad, behind a VPN, or offline: a verdict from here would be wrong.
        print(f"field: skipped, line is {loc or 'unknown'}, baseline {base:.0f} kB/s")
        return 0
    cand = candidates(a.max)
    with ThreadPoolExecutor(a.workers) as ex:
        res = list(ex.map(lambda c: test(c[1], a.timeout), cand))
    keys, n_ok = {}, 0
    for (k, _), (st, ms, det) in zip(cand, res):
        if st in ("PARSE", "BADCFG"):
            continue                                  # our parser, not the server: no verdict
        sp = 0.0
        if st == "OK":
            try:
                code, spd = det.split()
                sp = float(spd) / 1024 if code == "200" else 0.0
            except ValueError:
                sp = 0.0
        # On a slow home line the speed floor would fail everything: then reachability decides.
        good = st == "OK" and (sp >= MIN_KBS or base < MIN_KBS * 3)
        n_ok += good
        keys[k] = {"ok": int(good), "fail": int(not good), "d": ms, "sp": round(sp)}
    stamp = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"v": 1, "ranAt": stamp, "where": "IR", "baselineKBs": round(base),
                               "tested": len(keys), "ok": n_ok, "keys": keys},
                              separators=(",", ":"), sort_keys=True) + "\n", encoding="utf-8")
    print(f"field: {n_ok}/{len(keys)} ok from Iran, baseline {base:.0f} kB/s")
    if a.push and keys:
        git("add", str(OUT))
        c = git("-c", "user.name=morpheusadam", "-c", "user.email=morpheusadam@users.noreply.github.com",
                "commit", "-q", "-m", f"Field: {n_ok}/{len(keys)} open from inside Iran")
        if c.returncode == 0:
            for _ in range(3):
                git("pull", "--rebase", "--autostash", "-q")
                if git("push", "-q").returncode == 0:
                    print("field: pushed")
                    break
                time.sleep(20)
    return 0


if __name__ == "__main__":
    sys.exit(main())
