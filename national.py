#!/usr/bin/env python3
"""The national-internet pool: servers most likely to keep working when Iran cuts the
international line, collected BEFORE the cut and kept for 60 days.

  select  scan every raw source in subs/all.txt (not only the bundles) for servers on
          Starlink addresses, by IP or by resolved name -> .cache/verify/national.txt
  apply   read the xray-knife results, update the archive, write app/national.json and
          subs/bundles/national.txt: Starlink first, then CDN-fronted, then Reality

app/national.json has the shape of app/feed.json, so the app reads it with the same parser.
"""
import argparse, ipaddress, json, re, socket, sys
from bisect import bisect_right
from concurrent.futures import ThreadPoolExecutor
from datetime import timedelta

import harvest as H
import verify as V

RANGES_URL = "https://geoip.starlinkisp.net/feed.csv"
RANGES_KT = (H.HERE / "apps/v2rayV/V2rayNG/app/src/main/java/com/v2ray/ang/automode"
             / "national/StarlinkRanges.kt")
ARCHIVE = V.VERIFY_DIR / "national.json"
OUT = H.HERE / "app" / "national.json"
CAND = V.WORK / "national.txt"
KEEP_DAYS = 60            # a Starlink server stays archived this long after it last worked
UNPROVEN_DAYS = 7         # one that never worked is retried this long, then forgotten
SOURCE_BYTES = 2_000_000
MAX_CAND = 1500
CAPS = {"starlink": 80, "cdn": 50, "reality": 30}
BASE = {"starlink": 90, "cdn": 60, "reality": 40}


def parse_ranges(text: str) -> list[tuple[int, int]]:
    nets = [ipaddress.ip_network(m, strict=False)
            for m in re.findall(r"^(\d+\.\d+\.\d+\.\d+/\d+)", text, re.M)]
    return [(int(n[0]), int(n[-1])) for n in ipaddress.collapse_addresses(nets)]


def load_ranges() -> list[tuple[int, int]]:
    r = H.http_get(RANGES_URL)
    live = parse_ranges(r.text()) if r and r.ok else []
    return live if len(live) >= 50 else parse_ranges(RANGES_KT.read_text(encoding="utf-8"))


def in_ranges(ip: str, ranges: list[tuple[int, int]]) -> bool:
    try:
        v = int(ipaddress.IPv4Address(ip))
    except ValueError:
        return False
    i = bisect_right(ranges, (v, 1 << 33)) - 1
    return i >= 0 and v <= ranges[i][1]


def is_ip(host: str) -> bool:
    try:
        ipaddress.ip_address(host)
        return True
    except ValueError:
        return False


def resolve(host: str) -> list[str]:
    try:
        return [a[4][0] for a in socket.getaddrinfo(host, None, socket.AF_INET, socket.SOCK_STREAM)]
    except (OSError, UnicodeError):
        return []


def scan_source(url: str) -> dict[str, str]:
    r = H.http_get(url, max_bytes=SOURCE_BYTES, timeout=15)
    if not r or not r.ok:
        return {}
    text = r.text()
    found = {}
    for uri in H.CONFIG_URI_RE.findall(H.try_base64(text) or text):
        try:
            key = V.key_of(uri)
        except Exception:
            continue
        if key:
            found.setdefault(key, uri)
    return found


def cmd_select(args) -> int:
    ranges = load_ranges()
    links = [l.strip() for l in H.SUBS_FILE.read_text(encoding="utf-8").splitlines()
             if l.startswith("http")]
    pool: dict[str, str] = {}
    with ThreadPoolExecutor(64) as ex:
        for found in ex.map(scan_source, links):
            for k, u in found.items():
                pool.setdefault(k, u)
    names = sorted({h for h in (V.split_key(k)[0] for k in pool) if not is_ip(h)})
    with ThreadPoolExecutor(256) as ex:
        star_names = {h for h, ips in zip(names, ex.map(resolve, names))
                      if any(in_ranges(i, ranges) for i in ips)}
    star = {k: u for k, u in pool.items()
            if V.split_key(k)[0] in star_names or in_ranges(V.split_key(k)[0], ranges)}
    old = H.load_json(ARCHIVE, {}).get("servers", {})
    # Proven servers first, so the cap can only ever drop new, unproven ones.
    known = sorted(old, key=lambda k: old[k].get("lastOk") or "", reverse=True)
    cand = {k: star.get(k) or old[k]["u"] for k in known}
    for k, u in star.items():
        cand.setdefault(k, u)
    keys = list(cand)[:MAX_CAND]
    V.WORK.mkdir(parents=True, exist_ok=True)
    CAND.write_text("".join(cand[k] + "\n" for k in keys), encoding="utf-8")
    H.log(f"national select: {len(links)} sources, {len(pool)} servers, {len(names)} names, "
          f"{len(star)} on Starlink ({len(star_names)} by name), {len(keys)} to test")
    return 0


def update_archive(old: dict, tested: dict[str, str], verdicts: dict[str, str],
                   speeds: dict, delays: dict, t) -> dict:
    """The archive after this run. A run in which nothing answered changes no verdict."""
    stamp = V.iso(t)
    healthy = any(v != "d" for v in verdicts.values())
    out = {k: dict(r) for k, r in old.items()}
    for key, uri in tested.items():
        r = out.setdefault(key, {"u": uri, "first": stamp, "n": 0, "ok": 0})
        r["u"] = uri
        if not healthy:
            continue
        r["n"] += 1
        if verdicts.get(key) == "o":
            r["ok"] += 1
            r["lastOk"] = stamp
            r["d"], r["sp"] = delays.get(key) or 0, round(speeds.get(key) or 0)
    if not healthy:
        return out

    def keep(r: dict) -> bool:
        last = V.parse_iso(r.get("lastOk"))
        if last:
            return t - last <= timedelta(days=KEEP_DAYS)
        return t - (V.parse_iso(r["first"]) or t) <= timedelta(days=UNPROVEN_DAYS)
    return {k: r for k, r in out.items() if keep(r)}


def build_top(archive: dict, feed: list[dict], t) -> list[dict]:
    """Starlink servers that ever worked, most recent first, then the feed's CDN and Reality ones."""
    rows = []
    proven = sorted((k for k, r in archive.items() if r.get("lastOk")),
                    key=lambda k: (archive[k]["lastOk"], archive[k]["ok"]), reverse=True)
    for i, k in enumerate(proven[:CAPS["starlink"]]):
        rows.append({"u": archive[k]["u"], "k": k, "s": round(BASE["starlink"] - i * 0.3, 1),
                     "tier": 1, "tierTag": "starlink", "lastOk": archive[k]["lastOk"]})
    seen = {r["k"] for r in rows}
    for tag in ("cdn", "reality"):
        picks = [e for e in feed if e.get("tierTag") == tag and e["k"] not in seen]
        # ir = opened from inside Iran in the last field run
        picks.sort(key=lambda e: (not e.get("ir"), -e.get("s", 0)))
        for i, e in enumerate(picks[:CAPS[tag]]):
            rows.append({"u": e["u"], "k": e["k"], "s": round(BASE[tag] - i * 0.3, 1),
                         "tier": 2, "tierTag": tag, "lastOk": e.get("lastOk")})
    return rows


def cmd_apply(args) -> int:
    t = V.now()
    tested = {}
    if CAND.exists():
        for u in CAND.read_text(encoding="utf-8").splitlines():
            k = V.key_of(u)
            if k:
                tested[k] = u
    verdicts, speeds, delays = {}, {}, {}
    for line in open(args.results, encoding="utf-8"):
        try:
            res = json.loads(line)
            key = V.key_of(res.get("link") or "")
        except (ValueError, AttributeError):
            continue
        if key:
            verdicts[key], speeds[key], delays[key] = V.classify(res), V.speed_of(res), res.get("delay")
    archive = update_archive(H.load_json(ARCHIVE, {}).get("servers", {}), tested, verdicts,
                             speeds, delays, t)
    H.save_json(ARCHIVE, {"updatedAt": V.iso(t), "servers": archive})
    top = build_top(archive, H.load_json(V.FEED_PATH, {}).get("top", []), t)
    if not top:
        H.log("national apply: nothing to publish, national.json left as it was")
        return 0
    H.save_json(OUT, {"v": 1, "updatedAt": V.iso(t), "nextAt": V.iso(t + timedelta(hours=3)),
                      "ttlHours": KEEP_DAYS * 24, "top": top, "families": {}, "dead": []})
    V.write_bundle("national", [e["u"] for e in top],
                   "For days when only the national network works: Starlink servers first, "
                   "then CDN-fronted, then Reality. Refreshed every 3 hours.")
    n = {tag: sum(e["tierTag"] == tag for e in top) for tag in CAPS}
    H.log(f"national apply: {len(verdicts)} tested, {sum(v == 'o' for v in verdicts.values())} ok, "
          f"archive {len(archive)}, published {n}")
    return 0


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("select").set_defaults(fn=cmd_select)
    p = sub.add_parser("apply")
    p.add_argument("--results", required=True)
    p.set_defaults(fn=cmd_apply)
    a = ap.parse_args()
    sys.exit(a.fn(a))
