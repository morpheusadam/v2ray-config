#!/usr/bin/env python3
"""Keeps the mirror inside Iran fresh, also while GitHub is cut. Runs on a machine in Iran.

Line open: sends GitHub's current app/national.json and app/feed.json to the mirror.
GitHub cut: tests every known national server from here, fetches the files through the first
that still works, and puts the working ones on top. Without a way out it re-publishes the
last known list in the order that works right now.

Needs $V2RV_MIRROR or ~/server/secrets/v2rv-mirror.json: {"url": "https://host/dir/", "key": "..."}.
"""
import gzip, hashlib, hmac, json, os, subprocess, sys, tempfile, time, urllib.parse, urllib.request
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
from pathlib import Path

import field as F
import guard

HERE = Path(__file__).resolve().parent
RAW = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/app/"
STATE = Path(os.environ.get("V2RV_STATE") or os.path.expanduser("~/.local/state/v2rv-mirror"))
NAMES = ("national", "feed")
UA = "Mozilla/5.0 (Linux) v2rayV"
MAX_AGE_H = 6


def when(doc):
    try:
        return datetime.fromisoformat(doc["updatedAt"].replace("Z", "+00:00")).timestamp() if doc.get("top") else 0
    except (KeyError, TypeError, ValueError, AttributeError):
        return 0


def load(path):
    try:
        return json.loads(Path(path).read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return {}


def newest(name):
    """The newest copy on this machine: the last one fetched, or the repo clone's."""
    return max(load(STATE / f"{name}.json"), load(HERE / "app" / f"{name}.json"), key=when)


def curl(*args):
    return subprocess.run(["curl", "-s", "-f", "--noproxy", "*", "-A", UA, *args], capture_output=True)


def fetch(name, proxy=None):
    args = ["--connect-timeout", "10", "-m", "40", RAW + f"{name}.json"]
    if proxy:       # --noproxy '*' would switch the tunnel off too
        r = subprocess.run(["curl", "-s", "-f", "-A", UA, "--socks5-hostname", proxy, *args], capture_output=True)
    else:
        r = curl("--retry", "2", "--retry-all-errors", *args)
    try:
        doc = json.loads(r.stdout)
    except ValueError:
        return None
    return doc if when(doc) else None


def reorder(top, ok):
    """Servers that opened from here just now first; order inside both halves is kept."""
    return [e for e in top if e["k"] in ok] + [e for e in top if e["k"] not in ok]


def push(name, doc, mirror):
    gz = gzip.compress(json.dumps(doc, separators=(",", ":"), ensure_ascii=False).encode())
    ts = str(int(time.time()))
    sig = hmac.new(mirror["key"].encode(), f"{name}\n{ts}\n".encode() + gz, hashlib.sha256).hexdigest()
    with tempfile.NamedTemporaryFile() as f:
        f.write(gz)
        f.flush()
        r = curl("-m", "60", "--retry", "3", "--retry-all-errors", "-H", f"X-Ts: {ts}", "-H", f"X-Sig: {sig}",
                 "-H", "Content-Type: application/octet-stream", "--data-binary", f"@{f.name}", mirror["url"] + f"{name}.json")
    return r.stdout.decode() or f"failed ({r.returncode})"


def own_way():
    """GitHub's files through this machine's own servers ($V2RV_TUNNELS, one link per line). Only used as a road, never published."""
    try:
        links = [u for u in Path(os.environ.get("V2RV_TUNNELS", "")).read_text(encoding="utf-8").split() if "://" in u]
    except OSError:
        return {}
    links = list({u.split("#")[0]: u for u in reversed(links)}.values())      # newest finding first

    def via(u):
        try:
            with F.tunnel(u) as proxy:
                return {n: d for n in NAMES if proxy and (d := fetch(n, proxy))}
        except Exception:
            return {}
    for i in range(0, len(links), 4):
        with ThreadPoolExecutor(4) as ex:
            got = max(ex.map(via, links[i:i + 4]), key=len)
        if got:
            print("mirror: GitHub cut, fetched through an own server")
            return got
    return {}


def cut_run():
    """GitHub is unreachable: what works from here, and fresher files if anything does."""
    docs = {n: newest(n) for n in NAMES}
    pool = {e["k"]: e["u"] for n in NAMES for e in docs[n].get("top", [])}
    with ThreadPoolExecutor(6) as ex:
        res = dict(zip(pool, ex.map(lambda u: F.test(u, 10), pool.values())))
    ok = {k for k, v in res.items() if v and v[0]}
    print(f"mirror: GitHub cut, {len(ok)}/{len(pool)} known servers open")
    if not ok:
        return {}
    for k in list(ok)[:5]:
        with F.tunnel(pool[k]) as proxy:
            got = {n: proxy and fetch(n, proxy) for n in NAMES}
        if any(got.values()):
            docs = {n: got[n] or docs[n] for n in NAMES}
            print("mirror: fetched through a tunnel")
            break
    stamp = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    return {n: {**d, "updatedAt": stamp, "top": reorder(d["top"], ok)} for n, d in docs.items() if d.get("top")}


def main():
    path = os.environ.get("V2RV_MIRROR") or os.path.expanduser("~/server/secrets/v2rv-mirror.json")
    mirror = json.loads(Path(path).read_text(encoding="utf-8"))
    STATE.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(2) as ex:
        docs = {n: d for n, d in zip(NAMES, ex.map(fetch, NAMES)) if d}
    cut = not docs
    if cut and curl("-m", "20", "-o", os.devnull, mirror["url"] + "national.json").returncode not in (0, 22):
        print("mirror: this machine is offline")       # no verdict about any server from here
        return 0
    if cut and not (docs := own_way()):
        docs = cut_run()                # ordered by its own tests
    elif (log := Path(os.environ.get("V2RV_RESULTS", "-"))).is_file():
        last = {guard.sha(k): at for u, at in guard.passes([log]).items() if (k := guard.V.key_of(u))}
        docs = {n: {**d, "top": guard.order(d["top"], last)} for n, d in docs.items()}
    failed = False
    for n, d in docs.items():
        d = guard.for_mirror(d)         # raises without the private list: better an old mirror than a leaked server
        if at := when(d):   # the host also pulls GitHub's own copy, unfiltered: ours must count as the newer one
            d["updatedAt"] = datetime.fromtimestamp(at + 1, timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
        (STATE / f"{n}.json").write_text(json.dumps(d), encoding="utf-8")
        r = push(n, d, mirror)
        failed |= r.startswith("failed")
        print(f"mirror: {n} {r}, {len(d['top'])} servers")
    return int(failed)


def tell(text):
    """One line to the owner's Telegram; False when it did not go out."""
    try:
        c = json.loads(Path(os.path.expanduser("~/server/secrets/tg.json")).read_text(encoding="utf-8-sig"))
        data = urllib.parse.urlencode({"chat_id": c["chat"], "text": text}).encode()
        urllib.request.urlopen(f"https://api.telegram.org/bot{c['token']}/sendMessage", data, 20)
        return True
    except Exception as e:
        print(f"mirror: alert not sent ({type(e).__name__})")
        return False


def age_check(now=None):
    """One line per mirror; 1 when one carries a feed older than MAX_AGE_H (or none at all)."""
    path = os.environ.get("V2RV_MIRROR") or os.path.expanduser("~/server/secrets/v2rv-mirror.json")
    places = {"iran": json.loads(Path(path).read_text(encoding="utf-8"))["url"], "bineret": "https://cdn.bineret.com/v2ray/app/"}
    bad = []
    for place, url in places.items():
        r = curl("--compressed", "--connect-timeout", "8", "-m", "20", url + "feed.json")
        if r.returncode not in (0, 22) and place != "iran":
            print(f"mirror {place}: not reachable from here, no verdict")       # abroad: normal during a cut
            continue
        seen = STATE / f"seen-{place}"
        raw = b"" if r.returncode else r.stdout         # a broken off download is no answer
        body = gzip.decompress(raw) if raw[:2] == b"\x1f\x8b" else raw
        try:
            at = when(json.loads(body))
            seen.write_text(str(int(at)), encoding="utf-8")
        except ValueError:
            at = 0
            if r.returncode not in (0, 22):     # the line was down for a moment: judge by the last answer
                at = float(seen.read_text(encoding="utf-8")) if seen.exists() else now or time.time()
        hours = ((now or time.time()) - at) / 3600
        print(f"mirror {place}: " + (f"{hours:.1f} h old" if at else "no feed"))
        if hours > MAX_AGE_H:
            bad.append(f"{place} " + (f"{hours:.0f} h" if at else "no feed"))
    alert = STATE / "ALERT"
    if not bad:
        alert.unlink(missing_ok=True)
    elif not alert.exists() and tell("v2rayV: آینهٔ ایران بیش از ۶ ساعت به‌روز نشده (" + "، ".join(bad) + ")"):
        alert.write_text("\n".join(bad), encoding="utf-8")       # told once; a message that did not go out is tried again
    return int(bool(bad))


if __name__ == "__main__":
    sys.exit(age_check() if "--check" in sys.argv else main())
