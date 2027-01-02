#!/usr/bin/env python3
"""The national-internet pool: servers most likely to keep working when Iran cuts the
international line, collected BEFORE the cut and kept for 60 days.

  select  scan every raw source in subs/all.txt (not only the bundles) for servers on
          Iranian or Starlink addresses, by IP or by resolved name, and for links labelled
          Starlink -> .cache/verify/national.txt
  apply   read the xray-knife results, update the archive, write app/national.json and
          subs/bundles/national.txt: relays, then Starlink, then CDN-fronted, then Reality
A relay is a server inside Iran whose exit is abroad: the only kind whose address is still
on the national network after a cut.

app/national.json has the shape of app/feed.json, so the app reads it with the same parser.
"""
import argparse, ipaddress, json, random, re, socket, sys
from urllib.parse import unquote
from bisect import bisect_right
from concurrent.futures import ThreadPoolExecutor
from datetime import timedelta

import harvest as H
import verify as V

RANGES_URL = "https://geoip.starlinkisp.net/feed.csv"
RANGES_KT = (H.HERE / "apps/v2rayV/V2rayNG/app/src/main/java/com/v2ray/ang/automode"
             / "national/StarlinkRanges.kt")
IRAN_URL = "https://ftp.ripe.net/pub/stats/ripencc/delegated-ripencc-latest"
IRAN_KT = RANGES_KT.parents[1] / "IranAddressSpace.kt"
STAR_LABEL = re.compile(r"star\s?link|استار\s?لینک", re.I)
ARCHIVE = V.VERIFY_DIR / "national.json"
OUT = H.HERE / "app" / "national.json"
CAND = V.WORK / "national.txt"
KINDS = V.WORK / "national-kinds.json"
KEEP_DAYS = 60            # a server stays archived this long after it last worked
SOURCE_BYTES = 2_000_000
MAX_CAND = 2500
CAPS = {"relay": 80, "starlink": 80, "cdn": 50, "reality": 30}
BASE = {"relay": 120, "starlink": 90, "cdn": 60, "reality": 40}


def parse_ranges(text: str) -> list[tuple[int, int]]:
    nets = [ipaddress.ip_network(m, strict=False)
            for m in re.findall(r"^(\d+\.\d+\.\d+\.\d+/\d+)", text, re.M)]
    return [(int(n[0]), int(n[-1])) for n in ipaddress.collapse_addresses(nets)]


def load_ranges() -> list[tuple[int, int]]:
    r = H.http_get(RANGES_URL)
    live = parse_ranges(r.text()) if r and r.ok else []
    return live if len(live) >= 50 else parse_ranges(RANGES_KT.read_text(encoding="utf-8"))


def parse_iran(registry: str) -> list[tuple[int, int]]:
    """RIPE's own list: start address and a count, which need not be a power of two."""
    out = []
    for line in registry.splitlines():
        f = line.split("|")
        if len(f) > 4 and f[1] == "IR" and f[2] == "ipv4":
            start = int(ipaddress.IPv4Address(f[3]))
            out.append((start, start + int(f[4]) - 1))
    return sorted(out)
def load_iran() -> list[tuple[int, int]]:
    r = H.http_get(IRAN_URL, max_bytes=60_000_000, timeout=60)
    live = parse_iran(r.text()) if r and r.ok else []
    if len(live) >= 1000:
        return live
    return builtin_iran()
def builtin_iran() -> list[tuple[int, int]]:
    cidrs = re.findall(r"\d+\.\d+\.\d+\.\d+/\d+", IRAN_KT.read_text(encoding="utf-8").split("CIDRS", 1)[1])
    return parse_ranges("\n".join(cidrs))
def label_of(uri: str) -> str:
    body = uri.split("://", 1)[-1]
    return unquote(uri) + (H.try_base64(body) or "" if uri.startswith("vmess://") else "")
def tag_of(kind: str | None, exit_ip: str, loc: str, star: list[tuple[int, int]]) -> str | None:
    """What a server that passed really is; None = nothing special, or it exits inside Iran."""
    if loc.upper() == "IR":
        return None
    if kind == "iran":
        return "relay" if loc else None
    return "starlink" if kind == "starlink" or in_ranges(exit_ip, star) else None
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


def port_open(key: str, uri: str) -> bool:
    """Most listed servers are long gone: a cheap knock leaves time to really test the rest."""
    if uri.lower().startswith(("hysteria", "hy2:", "tuic:", "wireguard:", "wg:")):
        return True                    # UDP, nothing to knock on
    host, port = V.split_key(key)[:2]
    try:
        socket.create_connection((host, int(port)), 4).close()
        return True
    except (OSError, ValueError, UnicodeError):
        return False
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
    ranges, iran = load_ranges(), load_iran()
    links = [l.strip() for l in H.SUBS_FILE.read_text(encoding="utf-8").splitlines()
             if l.startswith("http")]
    pool: dict[str, str] = {}
    with ThreadPoolExecutor(64) as ex:
        for found in ex.map(scan_source, links):
            for k, u in found.items():
                pool.setdefault(k, u)
    names = sorted({h for h in (V.split_key(k)[0] for k in pool) if not is_ip(h)})
    with ThreadPoolExecutor(256) as ex:
        addrs = {h: ips for h, ips in zip(names, ex.map(resolve, names)) if ips}
    kinds: dict[str, str] = {}
    for k, u in pool.items():
        host = V.split_key(k)[0]
        ips = addrs.get(host, [host])
        if any(in_ranges(i, iran) for i in ips):
            kinds[k] = "iran"
        elif any(in_ranges(i, ranges) for i in ips):
            kinds[k] = "starlink"
        elif STAR_LABEL.search(label_of(u)):
            kinds[k] = "label"
    count = {n: sum(v == n for v in kinds.values()) for n in ("starlink", "iran", "label")}
    fresh = list(kinds)
    random.shuffle(fresh)
    with ThreadPoolExecutor(400) as ex:
        fresh = [k for k, up in zip(fresh, ex.map(lambda k: port_open(k, pool[k]), fresh)) if up]
    star = {k: pool[k] for k in sorted(fresh, key=lambda k: list(count).index(kinds[k]))}
    old = H.load_json(ARCHIVE, {}).get("servers", {})
    # Archived servers first, so the cap can only ever drop new ones; those are shuffled
    # inside their kind so that a full list still gets round to everything over the day.
    known = sorted(old, key=lambda k: old[k].get("lastOk") or "", reverse=True)
    cand = {k: star.get(k) or old[k]["u"] for k in known}
    for k, u in star.items():
        cand.setdefault(k, u)
    keys = list(cand)[:MAX_CAND]
    V.WORK.mkdir(parents=True, exist_ok=True)
    CAND.write_text("".join(cand[k] + "\n" for k in keys), encoding="utf-8")
    H.save_json(KINDS, kinds)
    H.log(f"national select: {len(links)} sources, {len(pool)} servers, {len(names)} names "
          f"({len(addrs)} resolved), found {count}, {len(fresh)} answer, {len(keys)} to test")
    return 0


def update_archive(old: dict, tested: dict[str, str], verdicts: dict[str, str],
                   speeds: dict, delays: dict, t, tags: dict | None = None) -> dict:
    """The archive after this run. A run in which nothing answered changes no verdict."""
    stamp = V.iso(t)
    healthy = any(v != "d" for v in verdicts.values())
    out = {k: dict(r) for k, r in old.items()}
    for key, uri in tested.items():
        if key not in out and verdicts.get(key) != "o":
            continue                   # only what worked at least once is worth keeping
        r = out.setdefault(key, {"u": uri, "first": stamp, "n": 0, "ok": 0})
        r["u"] = uri
        if not healthy:
            continue
        r["n"] += 1
        if verdicts.get(key) == "o":
            r["ok"] += 1
            r["lastOk"] = stamp
            r["tag"] = (tags or {}).get(key) or "starlink"
            r["d"], r["sp"] = delays.get(key) or 0, round(speeds.get(key) or 0)
    if not healthy:
        return out

    def keep(r: dict) -> bool:
        last = V.parse_iso(r.get("lastOk"))
        return bool(last) and t - last <= timedelta(days=KEEP_DAYS)
    return {k: r for k, r in out.items() if keep(r)}


def build_top(archive: dict, feed: list[dict], t, field: dict | None = None, passed=lambda key: 0) -> list[dict]:
    """Relays and Starlink servers that ever worked, latest first, then the feed's CDN and Reality."""
    rows = []
    proven = sorted((k for k, r in archive.items() if r.get("lastOk")),
                    key=lambda k: (archive[k]["lastOk"], archive[k]["ok"]), reverse=True)
    for tag in ("relay", "starlink"):
        mine = [k for k in proven if archive[k].get("tag", "starlink") == tag]
        # Opened from inside Iran first; a failure there only moves a server back, never out.
        mine.sort(key=lambda k: (-passed(k), -V.field_factor(k, field or {})))
        for i, k in enumerate(mine[:CAPS[tag]]):
            rows.append({"u": archive[k]["u"], "k": k, "s": round(BASE[tag] - i * 0.3, 1),
                         "tier": 1, "tierTag": tag, "lastOk": archive[k]["lastOk"]})
    seen = {r["k"] for r in rows}
    field = field or {}
    # The feed keeps only a few of the servers that opened from Iran; here every one of them counts.
    pool = {e["k"]: e for e in feed if V.field_factor(e["k"], field) > 0}
    for k, f in field.items():
        if isinstance(f, dict) and f.get("ok", 0) > 0 and f.get("u"):
            tag = V.reach_of(V.split_key(k)[0], V.sni_of(f["u"]), *V.proto_of(f["u"]))[1]
            pool[k] = {"lastOk": V.iso(t), **pool.get(k, {}), "u": f["u"], "k": k, "tierTag": tag, "ir": True,
                       "s": 100 + 100 * V.field_rank(f)}
    for tag in ("cdn", "reality"):
        picks = [e for e in pool.values() if e.get("tierTag") == tag and e["k"] not in seen]
        picks.sort(key=lambda e: (not e.get("ir"), -e.get("s", 0)))
        for i, e in enumerate(picks[:CAPS[tag]]):
            rows.append({"u": e["u"], "k": e["k"], "s": round(BASE[tag] - i * 0.3, 1),
                         "tier": 2, "tierTag": tag, "lastOk": e.get("lastOk"), **({"ir": True} if e.get("ir") else {})})
    return rows


def pin(e: dict) -> dict:
    """The entry with its server name replaced by the address: on a national line the resolver knows few foreign names
    and a lost DNS packet costs 5 s. Only when the link itself still says which SNI and Host to use."""
    uri, _, label = e["u"].partition("#")
    scheme, (host, port) = uri.split("://", 1)[0], V.split_key(e["k"])
    q = uri.lower()
    named = scheme == "ss" or "sni=" in q and ("host=" in q or not re.search(r"type=(ws|xhttp|splithttp|httpupgrade|http|grpc)", q)
                                              or "security=reality" in q)
    if is_ip(host) or not named or scheme == "vmess":
        return e
    ip = next(iter(resolve(host)), None)
    at = re.compile("@" + re.escape(host) + ":", re.I)
    if not ip or not at.search(uri):
        return e
    return {**e, "u": at.sub(f"@{ip}:", uri, count=1) + (f"#{label}" if label else ""), "k": f"{ip}:{port}"}


def cmd_apply(args) -> int:
    t = V.now()
    tested = {}
    if CAND.exists():
        for u in CAND.read_text(encoding="utf-8").splitlines():
            k = V.key_of(u)
            if k:
                tested[k] = u
    verdicts, speeds, delays, exits = {}, {}, {}, {}
    for line in open(args.results, encoding="utf-8"):
        try:
            res = json.loads(line)
            key = V.key_of(res.get("link") or "")
        except (ValueError, AttributeError):
            continue
        if key:
            verdicts[key], speeds[key], delays[key] = V.classify(res), V.speed_of(res), res.get("delay")
            exits[key] = (res.get("ip") or "", res.get("location") or "")
    old = H.load_json(ARCHIVE, {}).get("servers", {})
    kinds, star, tags = H.load_json(KINDS, {}), load_ranges(), {}
    works = sum(v == "o" for v in verdicts.values())
    for key in [k for k, v in verdicts.items() if v == "o"]:
        kind = kinds.get(key) or {"relay": "iran"}.get(old.get(key, {}).get("tag"), "label")
        tags[key] = tag_of(kind, *exits[key], star)
        if not tags[key]:
            verdicts[key] = "x"      # it works, but it is not what this pool is for
    archive = update_archive(old, tested, verdicts, speeds, delays, t, tags)
    H.save_json(ARCHIVE, {"updatedAt": V.iso(t), "servers": archive})
    import guard        # it imports this module
    feed, field, last = H.load_json(V.FEED_PATH, {}).get("top", []), V.load_field(t=t), guard.passed()
    # Before the caps: a server nobody cleared must not take the place of one that is published.
    no = guard.denied({*archive, *field, *(e["k"] for e in feed)})
    top = build_top({k: r for k, r in archive.items() if k not in no}, [e for e in feed if e["k"] not in no], t,
                    {k: f for k, f in field.items() if k not in no}, lambda k: last.get(guard.sha(k), 0))
    with ThreadPoolExecutor(16) as ex:
        pinned = list(ex.map(pin, top))
    # The name may lead this runner to an address the machine in Iran never saw: then the name stays.
    no = guard.denied({e["k"] for e in pinned})
    top = list({e["k"]: e for e in reversed([e if p["k"] in no else p for e, p in zip(top, pinned)])}.values())[::-1]
    top = guard.order(top, last)
    if not top:
        H.log("national apply: nothing to publish, national.json left as it was")
        return 0
    H.save_json(OUT, {"v": 1, "updatedAt": V.iso(t), "nextAt": V.iso(t + timedelta(hours=3)),
                      "ttlHours": KEEP_DAYS * 24, "top": top, "families": {}, "dead": []})
    V.write_bundle("national", [e["u"] for e in top],
                   "For days when only the national network works: relays inside Iran first, "
                   "then Starlink, then CDN-fronted, then Reality. Refreshed every 3 hours.")
    n = {tag: sum(e["tierTag"] == tag for e in top) for tag in CAPS}
    H.log(f"national apply: {len(verdicts)} tested, {works} ok, {sum(map(bool, tags.values()))} of them fit, "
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
