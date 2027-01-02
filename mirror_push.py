#!/usr/bin/env python3
"""Keeps the mirror inside Iran fresh, also while GitHub is cut. Runs on a machine in Iran.

Line open: sends GitHub's current app/national.json and app/feed.json to the mirror.
GitHub cut: tests every known national server from here, fetches the files through the first
that still works, and puts the working ones on top. Without a way out it re-publishes the
last known list in the order that works right now.

Needs $V2RV_MIRROR or ~/server/secrets/v2rv-mirror.json: {"url": "https://host/dir/", "key": "..."}.
"""
import gzip, hashlib, hmac, json, os, subprocess, sys, tempfile, time
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
from pathlib import Path

import field as F

HERE = Path(__file__).resolve().parent
RAW = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/app/"
STATE = Path(os.environ.get("V2RV_STATE") or os.path.expanduser("~/.local/state/v2rv-mirror"))
SERVERS = ("national", "feed")
NAMES = (*SERVERS, "telegram")      # Telegram proxies are only carried, never tried as servers
UA = "Mozilla/5.0 (Linux) v2rayV"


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


def cut_run():
    """GitHub is unreachable: what works from here, and fresher files if anything does."""
    docs = {n: newest(n) for n in NAMES}
    pool = {e["k"]: e["u"] for n in SERVERS for e in docs[n].get("top", [])}
    with ThreadPoolExecutor(24) as ex:
        res = dict(zip(pool, ex.map(lambda u: F.test(u, 10)[0], pool.values())))
    ok = {k for k, v in res.items() if v == "OK"}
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
    return {n: {**d, "updatedAt": stamp, "top": reorder(d["top"], ok)} if n in SERVERS else d for n, d in docs.items() if d.get("top")}


def main():
    path = os.environ.get("V2RV_MIRROR") or os.path.expanduser("~/server/secrets/v2rv-mirror.json")
    mirror = json.loads(Path(path).read_text(encoding="utf-8"))
    STATE.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(len(NAMES)) as ex:
        docs = {n: d for n, d in zip(NAMES, ex.map(fetch, NAMES)) if d}
    cut = not docs
    if cut and curl("-m", "20", "-o", os.devnull, mirror["url"] + "national.json").returncode not in (0, 22):
        print("mirror: this machine is offline")       # no verdict about any server from here
        return 0
    if cut:
        docs = cut_run()
    failed = False
    for n, d in docs.items():
        (STATE / f"{n}.json").write_text(json.dumps(d), encoding="utf-8")
        r = push(n, d, mirror)
        failed |= r.startswith("failed")
        print(f"mirror: {n} {r}, {len(d['top'])} servers")
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
