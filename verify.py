#!/usr/bin/env python3
"""
verify.py: real-traffic verification of the configs harvest.py collects.

harvest.py ranks a config by the score of the list it came from. That says nothing about
the server itself, and a whole class of servers fools every cheap check: they answer
gstatic's generate_204 (the URL every client pings) but reset the TLS handshake of any
real site, because the operator only lets whitelisted domains out. On a phone they look
"connected" and nothing opens.

This script closes that gap. Every run, GitHub Actions pushes a few thousand configs
through xray-knife against a panel of real sites, and this script:

  select   picks which configs to test (known-good first, then the best of the harvest,
           then a slice of random exploration; dead servers back off exponentially)
  apply    reads xray-knife's JSONL, classifies every server, keeps a per-server history,
           and publishes:
             subs/bundles/verified*.txt   only servers that opened real sites this run
             subs/verify/blocklist.json   whitelist-only servers and their /24 siblings
             subs/verify/sources.json     how often each source's servers really work
           and rewrites the existing bundles: dead and whitelist-only servers out,
           verified servers first.

Verdicts per server:  o ok · w whitelist-only · f freezes under load · p partial · d dead

Stdlib only, like harvest.py, whose helpers it reuses.
"""
from __future__ import annotations

import argparse
import base64
import ipaddress
import json
from urllib.parse import parse_qs, urlsplit
import math
import random
import sys
import time
from datetime import datetime, timedelta, timezone

import harvest as H

VERIFY_DIR = H.HERE / "subs" / "verify"
HISTORY = VERIFY_DIR / "history.json"
BLOCKLIST = VERIFY_DIR / "blocklist.json"
SOURCES = VERIFY_DIR / "sources.json"
REPORT = VERIFY_DIR / "report.json"
OWNERS = VERIFY_DIR / "owners.tsv"          # host:port <TAB> source index (written by harvest)
SOURCE_LIST = VERIFY_DIR / "sources.txt"    # one source URL per line, the index above
WORK = H.HERE / ".cache" / "verify"

GSTATIC = "https://www.gstatic.com/generate_204"
REAL_SITES = ("https://www.youtube.com/generate_204", "https://www.wikipedia.org/",
              "https://www.bbc.com/")
TEST_URLS = (GSTATIC,) + REAL_SITES

BUDGET = 6000
SHARE_KNOWN = 0.40       # of the budget for servers that worked recently
SHARE_EXPLORE = 0.15     # random picks from the whole catalogue
POOL_TOP = 6000          # harvest rank below which a config counts as "the best of the harvest"

VERIFIED_CAP = 500
VERIFIED_LITE = 100
BEST_N = 10
MEDALS = {1: '🥇', 2: '🥈', 3: '🥉'}  # gold, silver, bronze; the rest get 🏅
PER_NET = 2              # diversity: at most this many per /24, per host, ...
PER_HOST = 2
PER_SNI = 4

WL_TTL_DAYS = 7          # a whitelist-only server stays blocked this long
NET_TTL_HOURS = 48       # its /24 siblings, shorter: the evidence is indirect
DEAD_STREAK_DROP = -3    # consecutive failed runs before a config leaves the bundles
HISTORY_KEEP_DAYS = 14
SOURCE_DECAY = 0.8

# Promoted bundles and their caps (harvest's own sizes, kept).
PROMOTE = {"best": 2000, "mini": 100, "lite": 300, "medium": 1000, "iran": 3000, "reality": None}

CLOUDFLARE = [ipaddress.ip_network(n) for n in (
    "104.16.0.0/13", "104.24.0.0/14", "172.64.0.0/13", "162.158.0.0/15", "173.245.48.0/20",
    "188.114.96.0/20", "190.93.240.0/20", "197.234.240.0/22", "198.41.128.0/17",
    "141.101.64.0/18", "108.162.192.0/18", "131.0.72.0/22", "103.21.244.0/22",
    "103.22.200.0/22", "103.31.4.0/22")]


# ------------------------------------------------------------------------- helpers

def now() -> datetime:
    return datetime.now(timezone.utc)


def iso(t: datetime) -> str:
    return t.strftime("%Y-%m-%dT%H:%M:%SZ")


def parse_iso(s: str | None) -> datetime | None:
    if not s:
        return None
    try:
        return datetime.strptime(s, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=timezone.utc)
    except ValueError:
        return None


def key_of(uri: str) -> str | None:
    ep = H.parse_endpoint(uri)
    return f"{ep[0].lower()}:{ep[1]}" if ep else None


def split_key(key: str) -> tuple[str, int]:
    host, _, port = key.rpartition(":")
    return host.strip("[]"), int(port)


def net24(host: str) -> str | None:
    """'a.b.c' for a public, non-Cloudflare IPv4 host; None otherwise."""
    try:
        ip = ipaddress.ip_address(host)
    except ValueError:
        return None
    if ip.version != 4 or not ip.is_global or any(ip in n for n in CLOUDFLARE):
        return None
    return host.rsplit(".", 1)[0]


def sni_of(uri: str) -> str:
    low = uri.lower()
    for tag in ("sni=", "host=", "peer="):
        i = low.find(tag)
        if i >= 0:
            return low[i + len(tag):].split("&", 1)[0].split("#", 1)[0]
    return ""


def wilson_low(ok: float, n: float, z: float = 1.96) -> float:
    if n <= 0:
        return 0.0
    p = ok / n
    den = 1 + z * z / n
    centre = p + z * z / (2 * n)
    margin = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n))
    return max(0.0, (centre - margin) / den)


def read_bundle(name: str) -> list[str]:
    path = H.BUNDLE_DIR / f"{name}.txt"
    if not path.exists():
        return []
    return [l.strip() for l in path.read_text(encoding="utf-8").splitlines()
            if l.strip() and not l.startswith("#")]


def write_bundle(name: str, uris: list[str], note: str) -> None:
    text = "\n".join(uris)
    (H.BUNDLE_DIR / f"{name}.txt").write_text(
        H.bundle_header(name, len(uris), note) + "\n" + text + "\n", encoding="utf-8")
    (H.BUNDLE_DIR / f"{name}-base64.txt").write_text(
        base64.b64encode(text.encode()).decode(), encoding="utf-8")


def load_owners() -> tuple[dict[str, str], list[str]]:
    sources = (SOURCE_LIST.read_text(encoding="utf-8").splitlines()
               if SOURCE_LIST.exists() else [])
    owners: dict[str, str] = {}
    if OWNERS.exists():
        for line in OWNERS.read_text(encoding="utf-8").splitlines():
            key, _, idx = line.partition("\t")
            if idx.isdigit() and int(idx) < len(sources):
                owners[key] = sources[int(idx)]
    return owners, sources


def catalogue() -> tuple[dict[str, str], dict[str, int]]:
    """host:port -> uri and host:port -> rank, from bundles/all.txt (best source first)."""
    uri_of: dict[str, str] = {}
    rank: dict[str, int] = {}
    for uri in read_bundle("all"):
        key = key_of(uri)
        if key and key not in uri_of:
            rank[key] = len(uri_of)
            uri_of[key] = uri
    return uri_of, rank


# ------------------------------------------------------------------------- scoring

def record_score(r: dict) -> float:
    """0..100. Evidence first (Wilson lower bound), then recency, latency, throughput."""
    rel = wilson_low(r.get("ok", 0), r.get("n", 0))
    q = r.get("q", 0.0)
    d = r.get("d")
    sp = r.get("sp")
    delay_s = 0.0 if d is None else max(0.0, min(1.0, (3000 - d) / 2700))
    speed_s = 0.0 if not sp else max(0.0, min(1.0, math.log10(1 + sp) / math.log10(1 + 2000)))
    return round(100 * (0.50 * rel + 0.25 * q + 0.12 * delay_s + 0.13 * speed_s), 2)


def backoff_until(r: dict) -> datetime | None:
    st = r.get("st", 0)
    last = parse_iso(r.get("last"))
    if st >= 0 or last is None:
        return None
    hours = min(48, 3 * 2 ** (-st - 1))
    return last + timedelta(hours=hours)


def is_bad(r: dict | None, t: datetime) -> bool:
    if not r:
        return False
    last = parse_iso(r.get("last"))
    recent = last is not None and t - last < timedelta(days=3)
    return recent and (r.get("ws", 0) >= 2 or r.get("st", 0) <= DEAD_STREAK_DROP)


def blocked_keys(bl: dict, t: datetime) -> tuple[set[str], set[str]]:
    hosts = {k for k, exp in bl.get("hosts", {}).items() if (parse_iso(exp) or t) > t}
    nets = {k for k, exp in bl.get("nets", {}).items() if (parse_iso(exp) or t) > t}
    return hosts, nets


def key_blocked(key: str, hosts: set[str], nets: set[str]) -> bool:
    if key in hosts:
        return True
    host, port = split_key(key)
    n = net24(host)
    return n is not None and f"{n}:{port}" in nets


# ------------------------------------------------------------------------- select

def cmd_select(args) -> int:
    t = now()
    history = H.load_json(HISTORY, {}).get("servers", {})
    hosts, nets = blocked_keys(H.load_json(BLOCKLIST, {}), t)
    uri_of, rank = catalogue()
    if not uri_of:
        H.log("verify select: bundles/all.txt is empty, nothing to test")
        return 1

    def eligible(key: str) -> bool:
        if key not in uri_of or key_blocked(key, hosts, nets):
            return False
        until = backoff_until(history.get(key, {}))
        return until is None or until <= t

    picked: list[str] = []
    seen: set[str] = set()

    def take(keys, limit: int) -> None:
        for key in keys:
            if len(picked) >= limit:
                return
            if key not in seen and eligible(key):
                seen.add(key)
                picked.append(key)

    budget = args.budget
    known = sorted((k for k, r in history.items()
                    if r.get("ok", 0) > 0 and (parse_iso(r.get("lastOk")) or t - timedelta(days=99))
                    > t - timedelta(days=3)),
                   key=lambda k: -record_score(history[k]))
    take(known, int(budget * SHARE_KNOWN))
    n_known = len(picked)

    # Best of the harvest: catalogue order is already best-source-first. Iran-grade
    # protocols get their own lane so a big plain-vmess source cannot crowd them out.
    ordered = sorted(rank, key=rank.get)
    iran = [k for k in ordered if any(m in uri_of[k].lower() for m in H.IRAN_MARKERS)]
    pool_limit = int(budget * (1 - SHARE_EXPLORE))
    take(iran[:POOL_TOP // 3], n_known + (pool_limit - n_known) // 3)
    take(ordered[:POOL_TOP], pool_limit)
    n_pool = len(picked) - n_known

    rest = ordered[POOL_TOP:]
    random.shuffle(rest)
    take(rest, budget)
    take(ordered, budget)   # top up if exploration ran dry
    n_explore = len(picked) - n_known - n_pool

    WORK.mkdir(parents=True, exist_ok=True)
    out = args.out or (WORK / "cand.txt")
    with open(out, "w", encoding="utf-8") as fh:
        for key in picked:
            fh.write(uri_of[key] + "\n")
    H.save_json(WORK / "cand.json", {"selectedAt": iso(t), "keys": picked})
    H.log(f"verify select: {len(picked)} configs ({n_known} known-good, {n_pool} harvest, "
          f"{n_explore} explore) -> {out}")
    return 0


# ------------------------------------------------------------------------- classify

def classify(res: dict) -> str:
    status = (res.get("status") or "").lower()
    if status in ("broken", ""):
        return "d"
    answered, opened = {}, {}
    for ep in res.get("endpoints") or []:
        if not isinstance(ep, dict):
            continue
        u, oc = ep.get("url", ""), ep.get("outcome")
        answered[u] = oc in ("ok", "slow", "bad-status")   # the tunnel reached it at all
        opened[u] = oc in ("ok", "slow")                    # and the page really loaded
    carry = res.get("carry") or ""
    if not answered:
        # No per-URL breakdown: fall back to the overall verdict.
        return "o" if status == "passed" and carry in ("ok", "") else "d"
    g = answered.get(GSTATIC, False)
    reached = sum(1 for u in REAL_SITES if answered.get(u))
    real = sum(1 for u in REAL_SITES if opened.get(u))
    if reached == 0:
        return "w" if g else "d"
    if real >= 2 and status == "passed":
        if carry == "ok":
            return "o"
        return "f" if carry == "short" else "p"
    return "p"


def speed_of(res: dict) -> float | None:
    b, ms = res.get("carryBytes"), res.get("carryMs")
    if b and ms and ms > 0 and (res.get("carry") == "ok"):
        return b / ms           # bytes per ms == kB/s
    return None


def ewma(old, new, a=0.4):
    if new is None:
        return old
    return new if old is None else round(old * (1 - a) + new * a, 1)


# ------------------------------------------------------------------------- apply

# ------------------------------------------------------------------------- feed
# app/feed.json: a small ranked list the app tries first, so a phone in Iran does not
# have to scan hundreds of subscriptions. Only servers that opened real sites in THIS
# run, and only fast ones: people leave a VPN that is slow or does not work.
FEED_PATH = H.HERE / "app" / "feed.json"
FEED_MAX = 60
FEED_TOP_TXT = 30
FEED_MAX_DELAY = 2500      # ms
FEED_MIN_SPEED = 40        # kB/s
FEED_PER_NET = 2
FEED_PER_SNI = 3
FEED_DEAD_MAX = 300
FEED_FAMILY_TOP10 = 3      # variety: one blocked protocol must not sink the whole top
FEED_FAMILY_MAX = 20

# How well each kind of server survives Iran's filtering, 0..1. GitHub tests from
# abroad, where plain Shadowsocks and WireGuard look fast; inside Iran DPI drops them
# first, while Reality and TLS through a CDN keep working.
def iran_fit(p: str, net: str, sec: str) -> float:
    if p in ("socks", "http", "ssr"):
        return 0.2
    if p == "wireguard":
        return 0.35
    if p in ("hysteria2", "hysteria", "tuic"):
        return 0.6          # UDP: throttled hard at busy hours
    if p == "ss":
        return 0.5
    if sec == "reality":
        return 1.0
    if sec == "tls":
        return 0.95 if net in ("ws", "grpc", "xhttp", "httpupgrade", "splithttp", "h2") else 0.8
    return 0.4              # vless/vmess/trojan without TLS: plain text to the DPI


def proto_of(uri: str) -> tuple[str, str, str]:
    """(protocol, transport, security) from a share link."""
    scheme = uri.split("://", 1)[0].lower()
    p = {"hy2": "hysteria2"}.get(scheme, scheme)
    net, sec = "tcp", "none"
    try:
        if p == "vmess":
            body = uri.split("://", 1)[1].split("#")[0].strip()
            body += "=" * (-len(body) % 4)
            j = json.loads(base64.b64decode(body).decode("utf-8", "ignore"))
            net = str(j.get("net") or "tcp").lower()
            tls = str(j.get("tls") or "").lower()
            sec = tls if tls in ("tls", "reality") else "none"
        elif p in ("vless", "trojan"):
            q = parse_qs(urlsplit(uri.split("#")[0]).query)
            net = (q.get("type", ["tcp"])[0] or "tcp").lower()
            sec = (q.get("security", ["tls" if p == "trojan" else "none"])[0] or "none").lower()
        elif p in ("hysteria2", "hysteria", "tuic"):
            net, sec = "udp", "tls"
    except Exception:
        pass
    if sec not in ("tls", "reality", "none"):
        sec = "none" if sec in ("", "0", "false") else "tls"
    return p, net, sec


def family_of(p: str, net: str, sec: str) -> str:
    return p + "/" + ("reality" if sec == "reality" else f"{net}-tls" if sec == "tls" else net)


# Iran reachability (R&D #2, net4people/bbs#630, Jun 2026): Iran filters by a source-IP
# allowlist plus SNI. CDN-fronted XHTTP/WS/gRPC and Reality with a popular SNI pass best.
# iran_reach is a multiplier bounded to REACH_MIN..REACH_MAX; it only nudges the score.
REACH_MIN, REACH_MAX = 0.85, 1.15
CDN_TRANSPORTS = ("ws", "xhttp", "grpc", "httpupgrade", "splithttp", "h2")
# Popular domains reported reachable from Iran, used as Reality "camouflage" SNI. Short on
# purpose: edit when the field reports change. Subdomains match too.
REACH_SNI = ("www.speedtest.net", "speedtest.net", "www.microsoft.com", "www.apple.com",
             "discord.com", "www.samsung.com", "dl.google.com")
CROWD_PATH = H.HERE / "app" / "crowd.json"
CROWD_QUORUM = 5           # reports before a key's crowd signal counts
CROWD_MIN, CROWD_MAX = 0.8, 1.2
FEED_QUOTA_TOP10 = 2       # soft quota: cdn and reality entries in the top 10 each
# Field results: the same servers tested from a real Iranian ISP (Fedora box, tools/field.py).
# GitHub runners sit in the US; a server they reach can still be blocked or crawl in Iran.
FIELD_PATH = VERIFY_DIR / "field.json"
FIELD_TTL_HOURS = 12       # older field runs are ignored
FIELD_BOOST = 2.5          # opened from inside Iran in the last run, at full speed
FIELD_FAST_MS = 2500
FIELD_TOP = 40             # feed places for servers proven from Iran
FIELD_NEIGHBOUR = 0.9
# 31 Dec 2026: of 386 servers verified from the US only 38 opened from inside Iran, so one the
# field run did not reach is far more likely dead there than alive.
FIELD_UNTESTED = 0.4


def is_cdn_ip(host: str) -> bool:
    try:
        ip = ipaddress.ip_address(host)
    except ValueError:
        return False
    return ip.version == 4 and any(ip in n for n in CLOUDFLARE)


def reach_of(host: str, sni: str, p: str, net: str, sec: str) -> tuple[float, str, bool]:
    """(iran_reach factor, tierTag 'cdn'|'reality'|'other', cdn flag)."""
    is_ip = True
    try:
        ipaddress.ip_address(host)
    except ValueError:
        is_ip = False
    cdn_ip = is_cdn_ip(host)
    # a domain host with TLS on a CDN-friendly transport is almost always CDN-fronted
    cdn_dom = (not is_ip) and sec == "tls" and net in CDN_TRANSPORTS and p in ("vless", "vmess", "trojan")
    cdn = cdn_ip or cdn_dom
    f, tag = 1.0, "other"
    if cdn and sec != "none" and p in ("vless", "vmess", "trojan"):
        tag = "cdn"
        f = 1.12 if cdn_ip and net in CDN_TRANSPORTS else 1.08 if cdn_ip else 1.06
    elif sec == "reality":
        tag = "reality"
        s = sni.lower()
        f = 1.06 if any(s == d or s.endswith("." + d) for d in REACH_SNI) else 1.0
    elif sec == "tls" and is_ip and p in ("vless", "vmess", "trojan"):
        f = 0.92            # plain TLS straight to an unknown non-CDN IP: allowlist risk
    return max(REACH_MIN, min(REACH_MAX, f)), tag, tag == "cdn"


def load_crowd(path=None) -> dict:
    """app/crowd.json keys -> {'ok','fail','isps'}; {} when missing or malformed."""
    try:
        j = json.loads((path or CROWD_PATH).read_text(encoding="utf-8"))
        keys = j.get("keys") if isinstance(j, dict) and j.get("v") == 1 else None
        return keys if isinstance(keys, dict) else {}
    except Exception:
        return {}


def crowd_factor(key: str, crowd: dict) -> float:
    """0.8..1.2 from ok/(ok+fail), Laplace-smoothed; 1.0 below quorum or on bad data."""
    try:
        c = crowd.get(key)
        ok, fail = int(c["ok"]), int(c["fail"])
        if ok < 0 or fail < 0 or ok + fail < CROWD_QUORUM:
            return 1.0
        rate = (ok + 1) / (ok + fail + 2)
        return round(max(CROWD_MIN, min(CROWD_MAX, CROWD_MIN + (CROWD_MAX - CROWD_MIN) * rate)), 3)
    except Exception:
        return 1.0


def load_field(path=None, t=None) -> dict:
    """field.json keys -> {'ok','fail','d','sp','u'} when the run is fresh; {} otherwise."""
    try:
        j = json.loads((path or FIELD_PATH).read_text(encoding="utf-8"))
        at = parse_iso(j.get("ranAt"))
        if j.get("v") != 2 or at is None or (t or now()) - at > timedelta(hours=FIELD_TTL_HOURS):
            return {}
        keys = j.get("keys")
        return keys if isinstance(keys, dict) else {}
    except Exception:
        return {}


def field_rank(f: dict) -> float:
    """[0, 1): chance that a try from Iran opens YouTube (faded counts, one doubtful prior try), lowered for
    servers that need long to open it or to pull the 256 KB the app checks before going live."""
    p = f["ok"] / (f["ok"] + f["fail"] + 1)
    wait = (f.get("d") or 2000) + (256_000 / f["sp"] if f.get("sp") else 5000)
    return p * min(1.0, FIELD_FAST_MS / wait) ** 0.5


def field_factor(key: str, field: dict) -> float:
    """0 = failed from inside Iran (drop from the feed), >1 = opened lately, FIELD_UNTESTED = not in a fresh
    run, 1 = no fresh run at all."""
    f = field.get(key)
    if not isinstance(f, dict):
        return FIELD_UNTESTED if field else 1.0
    return 1 + (FIELD_BOOST - 1) * field_rank(f) if f["ok"] > 0 else 0.0


def iran_first(rest: list, field: dict, stamp: str) -> list:
    """Feed entries: servers that opened from Iran lately, best first, then [rest] without the ones that failed there.
    A neighbour (same /24) of a server already picked counts a little less: they get blocked together."""
    had = {e["k"]: e for e in rest}
    left = {k: field_rank(f) for k, f in field.items() if f["ok"] > 0 and f.get("u")}
    net = {k: net24(split_key(k)[0]) or k for k in left}
    top, nets = [], {}
    while left and len(top) < FIELD_TOP:
        k = max(left, key=lambda x: left[x] * FIELD_NEIGHBOUR ** nets.get(net[x], 0))
        s = left.pop(k)
        nets[net[k]] = nets.get(net[k], 0) + 1
        f = field[k]
        p, tr, sec = proto_of(f["u"])
        reach = reach_of(split_key(k)[0], sni_of(f["u"]), p, tr, sec)
        top.append({**had.get(k, {}), "u": f["u"], "k": k, "s": round(100 + 100 * s, 1), "d": int(f.get("d") or 0),
                    "sp": int(f.get("sp") or 0), "ok": round(f["ok"]), "n": round(f["ok"] + f["fail"]), "st": had.get(k, {}).get("st", 0),
                    "lastOk": stamp, "p": p, "net": tr, "sec": sec, "cdn": reach[2], "tierTag": reach[1], "ir": True})
    got = {e["k"] for e in top}
    for e in rest:
        if e["k"] not in got and field_factor(e["k"], field) in (1.0, FIELD_UNTESTED):
            top.append({**{a: b for a, b in e.items() if a != "ir"}, "s": min(e["s"], 99.0)})
    top = top[:FEED_MAX]
    for i, e in enumerate(top, 1):
        e["tier"] = 1 if i <= 10 else 2 if i <= 30 else 3
    return top


def iran_refresh() -> None:
    """After a field run: put its winners on top of the published feed at once."""
    feed, field = H.load_json(FEED_PATH, {}), load_field()
    if not feed.get("top") or not field:
        return
    t = now()
    feed["top"] = iran_first(feed["top"], field, iso(t))
    feed["updatedAt"] = iso(t)
    keep = {e["k"] for e in feed["top"]}
    feed["dead"] = [k for k in feed.get("dead", []) if k not in keep]
    H.save_json(FEED_PATH, feed)
    write_bundle("top", [e["u"] for e in feed["top"][:FEED_TOP_TXT]],
                 f"The {FEED_TOP_TXT} servers that open YouTube from Iran most reliably at {iso(t)}, "
                 "best first. Refreshed every hour.")


def select_top(pool: list, sc: dict, info: dict, uri_of: dict, tags: dict) -> list:
    """Ranked keys: per-/24, per-SNI and family caps, then a soft top-10 quota of
    FEED_QUOTA_TOP10 cdn and reality entries each (when such candidates exist)."""
    top, c_net, c_sni, c_fam, picked = [], {}, {}, {}, set()

    def take(key, cap) -> bool:
        host, _ = split_key(key)
        n = net24(host) or host
        sni = sni_of(uri_of[key])
        fam_k = family_of(*info[key])
        if key in picked or len(top) >= FEED_MAX:
            return False
        if c_net.get(n, 0) >= FEED_PER_NET or (sni and c_sni.get(sni, 0) >= FEED_PER_SNI):
            return False
        if c_fam.get(fam_k, 0) >= cap:
            return False
        c_net[n] = c_net.get(n, 0) + 1
        c_fam[fam_k] = c_fam.get(fam_k, 0) + 1
        if sni:
            c_sni[sni] = c_sni.get(sni, 0) + 1
        picked.add(key)
        top.append(key)
        return True

    for tag in ("cdn", "reality"):          # seed the quota candidates first
        got = 0
        for key in pool:
            if got >= FEED_QUOTA_TOP10:
                break
            if tags[key] == tag and take(key, FEED_FAMILY_TOP10):
                got += 1
    for rnd in (0, 1):      # first pass keeps the top 10 varied, second fills the rest
        for key in pool:
            cap = FEED_FAMILY_TOP10 if rnd == 0 and len(top) < 10 else FEED_FAMILY_MAX
            take(key, cap)
    top.sort(key=lambda k: -sc[k])

    def fam10(extra=None, drop=None) -> dict:
        c: dict = {}
        for k in top[:10]:
            if k != drop:
                c[family_of(*info[k])] = c.get(family_of(*info[k]), 0) + 1
        if extra:
            c[family_of(*info[extra])] = c.get(family_of(*info[extra]), 0) + 1
        return c

    for _ in range(FEED_MAX):               # re-impose the family cap on the sorted top 10
        c = fam10()
        bad = [f for f, n in c.items() if n > FEED_FAMILY_TOP10]
        if not bad:
            break
        victim = next(k for k in reversed(top[:10]) if family_of(*info[k]) == bad[0])
        cand = None
        for k in top[10:]:
            if family_of(*info[k]) != bad[0] and fam10(k, victim).get(family_of(*info[k]), 0) <= FEED_FAMILY_TOP10:
                cand = k
                break
        if cand is None:
            break
        i, j = top.index(victim), top.index(cand)
        top[i], top[j] = top[j], top[i]
        top[:10] = sorted(top[:10], key=lambda k: -sc[k])
        top[10:] = sorted(top[10:], key=lambda k: -sc[k])
    for tag in ("cdn", "reality"):          # pull quota entries into the top 10
        while sum(1 for k in top[:10] if tags[k] == tag) < FEED_QUOTA_TOP10:
            cand = None
            for k in top[10:]:
                if tags[k] == tag:
                    cand = k
                    break
            if cand is None:
                break
            other = "reality" if tag == "cdn" else "cdn"
            need = {tag: FEED_QUOTA_TOP10, other: FEED_QUOTA_TOP10}
            victim = None
            for k in reversed(top[:10]):    # lowest score first
                t = tags[k]
                if t not in need or sum(1 for x in top[:10] if tags[x] == t) > need[t]:
                    victim = k
                    break
            if victim is not None and fam10(cand, victim).get(family_of(*info[cand]), 0) > FEED_FAMILY_TOP10:
                victim = next((k for k in reversed(top[:10]) if family_of(*info[k]) == family_of(*info[cand])
                               and (tags[k] not in need or sum(1 for x in top[:10] if tags[x] == tags[k]) > need[tags[k]])), None)
            if victim is None:
                break
            i, j = top.index(victim), top.index(cand)
            top[i], top[j] = top[j], top[i]
            top[:10] = sorted(top[:10], key=lambda k: -sc[k])
            top[10:] = sorted(top[10:], key=lambda k: -sc[k])
    return top


def feed_score(r: dict) -> float:
    """record_score with extra weight on what a user feels: ping and speed."""
    d = r.get("d") or FEED_MAX_DELAY
    sp = r.get("sp") or 0
    delay_s = max(0.0, min(1.0, (FEED_MAX_DELAY - d) / (FEED_MAX_DELAY - 200)))
    speed_s = max(0.0, min(1.0, math.log10(1 + sp) / math.log10(5001)))
    return round(100 * (0.55 * record_score(r) / 100 + 0.25 * delay_s + 0.20 * speed_s), 1)


def write_feed(verdicts: dict, history: dict, uri_of: dict, t, stamp: str,
               prev_keys: set) -> int:
    old = H.load_json(FEED_PATH, {}) if FEED_PATH.exists() else {}
    old_top = {e.get("k") for e in old.get("top", []) if isinstance(e, dict)}
    old_dead = [k for k in old.get("dead", []) if isinstance(k, str)]

    fam: dict[str, list[int]] = {}
    for key, v in verdicts.items():
        uri = uri_of.get(key)
        if not uri:
            continue
        f = family_of(*proto_of(uri))
        c = fam.setdefault(f, [0, 0])
        c[0] += 1
        c[1] += 1 if v == "o" else 0
    families = {f: {"t": c[0], "o": c[1], "rate": round(c[1] / c[0], 3)}
                for f, c in sorted(fam.items(), key=lambda x: -x[1][0]) if c[0] >= 5}

    pool = []
    for key, v in verdicts.items():
        r = history.get(key)
        if v != "o" or key not in uri_of or not r:
            continue
        if (r.get("d") or 99999) > FEED_MAX_DELAY or (r.get("sp") or 0) < FEED_MIN_SPEED:
            continue
        pool.append(key)
    field = load_field(t=t)
    pool = [k for k in pool if field_factor(k, field) > 0]
    info = {k: proto_of(uri_of[k]) for k in pool}
    crowd = load_crowd()
    reach = {k: reach_of(split_key(k)[0], sni_of(uri_of[k]), *info[k]) for k in pool}
    tags = {k: reach[k][1] for k in pool}
    sc = {k: round(feed_score(history[k]) * iran_fit(*info[k]) * reach[k][0]
                   * crowd_factor(k, crowd) * field_factor(k, field), 1) for k in pool}
    pool.sort(key=lambda k: -sc[k])

    top = select_top(pool, sc, info, uri_of, tags)
    entries = []
    for key in top:
        r = history[key]
        uri = uri_of[key]
        p, net, sec = info[key]
        i = len(entries) + 1
        e = {"u": uri, "k": key, "s": sc[key], "d": int(round(r.get("d") or 0)),
             "sp": int(round(r.get("sp") or 0)), "ok": r.get("ok", 0), "n": r.get("n", 0),
             "st": r.get("st", 0), "lastOk": r.get("lastOk"), "p": p, "net": net, "sec": sec,
             "tier": 1 if i <= 10 else 2 if i <= 30 else 3,
             "cdn": reach[key][2], "tierTag": tags[key]}
        if r.get("loc"):
            e["loc"] = r["loc"]
        if old_top and key not in old_top:
            e["new"] = True
        entries.append(e)
    top = iran_first(entries, field, stamp) if field else entries

    failing = ("d", "f", "w")
    dead = [k for k in sorted((old_top | prev_keys) - {e["k"] for e in top})
            if verdicts.get(k) in failing]
    dead += [k for k in old_dead if verdicts.get(k) in failing and k not in dead]
    if not top:
        H.log("verify feed: no server passed the fast filter, feed.json left as it was")
        return []
    n_o = sum(1 for v in verdicts.values() if v == "o")
    FEED_PATH.parent.mkdir(parents=True, exist_ok=True)
    H.save_json(FEED_PATH, {
        "v": 1, "updatedAt": stamp, "nextAt": iso(t + timedelta(hours=3)), "ttlHours": 12,
        "note": "Ranked servers that opened real sites (YouTube, Wikipedia, BBC) from GitHub "
                "Actions in this run; slow ones (ping > 2.5 s or < 40 kB/s) left out.",
        "run": {"tested": len(verdicts), "ok": n_o,
                "okRate": round(n_o / max(len(verdicts), 1), 3)},
        "top": top, "families": families, "dead": dead[:FEED_DEAD_MAX]})
    write_bundle("top", [e["u"] for e in top[:FEED_TOP_TXT]],
                 f"The {FEED_TOP_TXT} fastest servers that opened real sites at {stamp}, "
                 "best first. Refreshed every 3 hours.")
    H.log(f"verify feed: {len(pool)} fast of {n_o} ok, top {len(top)}, dead {len(dead)}, "
          f"field {len(field)} keys")
    return [e["k"] for e in top]


def cmd_apply(args) -> int:
    t = now()
    stamp = iso(t)
    cand = H.load_json(WORK / "cand.json", {}).get("keys", [])
    results: dict[str, dict] = {}
    with open(args.results, encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line:
                continue
            try:
                res = json.loads(line)
            except json.JSONDecodeError:
                continue
            if not isinstance(res, dict):
                continue
            key = key_of(res.get("link", "") or "")
            if key:
                results[key] = res

    import guard                # imports this module
    hidden = guard.denied(results.keys() | set(cand))
    results = {k: r for k, r in results.items() if k not in hidden}
    cand = [k for k in cand if k not in hidden]
    verdicts = {k: classify(r) for k, r in results.items()}
    responded = sum(1 for v in verdicts.values() if v != "d")
    if responded == 0:
        # Nothing answered at all: the runner's network or the tool broke, not every
        # server on the internet. Recording that would mark the whole catalogue dead.
        H.log(f"verify apply: 0 of {len(results)} results responded, nothing recorded")
        return 1
    # Candidates with no result line: dead only when the run finished (the tool drops
    # unparseable links). After a timeout or kill, untested servers stay untouched.
    complete = len(results) >= 0.95 * max(len(cand), 1)
    if complete:
        for key in cand:
            verdicts.setdefault(key, "d")
    else:
        H.log(f"verify apply: partial run ({len(results)}/{len(cand)}), untested left alone")
    n_o = sum(1 for v in verdicts.values() if v == "o")
    n_w = sum(1 for v in verdicts.values() if v == "w")
    # A runner whose own network is half broken turns good servers into "w"; only
    # trust "w" for blocking when the run as a whole looked healthy.
    trust_w = n_o >= 30 and n_o / max(n_o + n_w, 1) >= 0.15

    store = H.load_json(HISTORY, {})
    history = store.get("servers", {})
    owners, _ = load_owners()
    src_store = H.load_json(SOURCES, {})
    src = src_store.get("sources", {})
    for rec in src.values():
        for k in ("t", "o", "w"):
            rec[k] = round(rec.get(k, 0) * SOURCE_DECAY, 3)

    for key, v in verdicts.items():
        r = history.setdefault(key, {"n": 0, "ok": 0, "wl": 0, "st": 0, "q": 0.0})
        res = results.get(key, {})
        r["n"] += 1
        r["last"] = stamp
        r["v"] = v
        if v == "o":
            r["ok"] += 1
            r["lastOk"] = stamp
            r["st"] = max(r.get("st", 0), 0) + 1
            r["d"] = ewma(r.get("d"), res.get("delay") or None)
            r["sp"] = ewma(r.get("sp"), speed_of(res))
        elif v == "p":
            r["st"] = 0 if r.get("st", 0) < 0 else r.get("st", 0)
        else:
            r["st"] = min(r.get("st", 0), 0) - 1
            if v == "w":
                r["wl"] = r.get("wl", 0) + 1
        # consecutive whitelist-only strikes; any other verdict resets it
        r["ws"] = r.get("ws", 0) + 1 if v == "w" else 0
        r["q"] = round(r.get("q", 0.0) * 0.6 + (0.4 if v == "o" else 0.0), 3)
        if res.get("location"):
            r["loc"] = res.get("location")
        owner = owners.get(key)
        if owner:
            s = src.setdefault(owner, {"t": 0, "o": 0, "w": 0})
            s["t"] += 1
            s["o"] += 1 if v == "o" else 0
            s["w"] += 1 if v == "w" else 0

    for s in src.values():
        s["q"] = round((s["o"] + 1) / (s["t"] + 3), 3)

    # Forget servers neither tested nor seen for two weeks.
    uri_of, _ = catalogue()
    cutoff = t - timedelta(days=HISTORY_KEEP_DAYS)
    for key in list(history):
        last = parse_iso(history[key].get("last"))
        if key not in uri_of and (last is None or last < cutoff):
            history.pop(key)

    # ---- blocklist: whitelist-only servers, and their /24 neighbours on the same port
    bl = H.load_json(BLOCKLIST, {})
    bl_hosts = {k: e for k, e in bl.get("hosts", {}).items() if (parse_iso(e) or t) > t}
    bl_nets = {k: e for k, e in bl.get("nets", {}).items() if (parse_iso(e) or t) > t}
    per_net: dict[str, set[str]] = {}
    for key, v in verdicts.items():
        if v != "w" or not trust_w:
            continue
        strikes = history.get(key, {}).get("ws", 1)
        # first strike: 12 h; second in a row: the full week
        ttl = timedelta(days=WL_TTL_DAYS) if strikes >= 2 else timedelta(hours=12)
        bl_hosts[key] = iso(t + ttl)
        host, port = split_key(key)
        n = net24(host)
        if n:
            per_net.setdefault(f"{n}:{port}", set()).add(host)
    for net, members in per_net.items():
        if len(members) >= 2:
            bl_nets[net] = iso(t + timedelta(hours=NET_TTL_HOURS))
    # A server that works now is never blocked, whatever its neighbours did.
    for key, v in verdicts.items():
        if v == "o":
            bl_hosts.pop(key, None)

    # ---- verified bundles: this run's "o", ranked by history, with diversity caps
    good = sorted((k for k, v in verdicts.items() if v == "o" and k in uri_of),
                  key=lambda k: -record_score(history[k]))
    if len(good) < VERIFIED_LITE:
        # Thin run (bad runner network, partial test): carry over servers that opened
        # real sites in the last 24 h and did not fail this run, so the lists never
        # shrink to nothing.
        recent = t - timedelta(hours=24)
        extra = [k for k, r in history.items()
                 if k in uri_of and k not in good and k not in bl_hosts
                 and verdicts.get(k) in (None, "o", "p")
                 and (parse_iso(r.get("lastOk")) or recent) > recent]
        extra.sort(key=lambda k: -record_score(history[k]))
        H.log(f"verify apply: only {len(good)} ok this run, +{len(extra)} from last 24 h")
        good += extra
    verified: list[str] = []
    c_net: dict[str, int] = {}
    c_host: dict[str, int] = {}
    c_sni: dict[str, int] = {}
    for key in good:
        host, port = split_key(key)
        uri = uri_of[key]
        n = net24(host) or host
        sni = sni_of(uri)
        if c_net.get(n, 0) >= PER_NET or c_host.get(host, 0) >= PER_HOST:
            continue
        if sni and c_sni.get(sni, 0) >= PER_SNI:
            continue
        c_net[n] = c_net.get(n, 0) + 1
        c_host[host] = c_host.get(host, 0) + 1
        if sni:
            c_sni[sni] = c_sni.get(sni, 0) + 1
        verified.append(key)
        if len(verified) >= VERIFIED_CAP:
            break

    H.BUNDLE_DIR.mkdir(parents=True, exist_ok=True)
    note = f"Opened real sites through GitHub Actions at {stamp}, best first."
    prev_verified = {k for k in map(key_of, read_bundle("verified")) if k}
    feed_keys = write_feed(verdicts, history, uri_of, t, stamp, prev_verified)
    n_feed = len(feed_keys)
    # fast feed picks lead the bundles (what users copy first), then the
    # reliability-ranked rest; same members, only the order changes.
    vset = set(verified)
    fast = [k for k in feed_keys if k in vset]
    fset = set(fast)
    verified = fast + [k for k in verified if k not in fset]
    write_bundle("verified", [uri_of[k] for k in verified], note)
    write_bundle("verified-lite", [uri_of[k] for k in verified[:VERIFIED_LITE]], note)
    write_bundle("verified-iran", [uri_of[k] for k in verified
                                   if any(m in uri_of[k].lower() for m in H.IRAN_MARKERS)], note)

    # ---- rewrite harvest's bundles: bad out, verified first
    hosts_set, nets_set = set(bl_hosts), set(bl_nets)
    removed = 0
    promoted_keys = set(verified)
    for path in sorted(H.BUNDLE_DIR.glob("*.txt")):
        name = path.stem
        # all.txt is the catalogue select() draws from: pruning it would shrink the
        # test pool every run until nothing is left, so it stays the full harvest.
        if (name.endswith("-base64") or name in ("index", "all")
                or name.startswith(("verified", "top"))):
            continue
        uris = read_bundle(name)
        if not uris:
            continue
        keep, front = [], []
        for uri in uris:
            key = key_of(uri)
            if key and key not in promoted_keys and (
                    key_blocked(key, hosts_set, nets_set) or is_bad(history.get(key), t)):
                removed += 1
                continue
            (front if key in promoted_keys else keep).append(uri)
        if name in PROMOTE:
            want = [uri_of[k] for k in verified if name != "iran"
                    or any(m in uri_of[k].lower() for m in H.IRAN_MARKERS)]
            if name == "reality":
                want = [u for u in want if "reality" in u.lower()]
            front = list(dict.fromkeys(want + front))
        merged = list(dict.fromkeys(front + keep))
        cap = PROMOTE.get(name)
        if cap:
            merged = merged[:cap]
        old_header = path.read_text(encoding="utf-8").splitlines()
        title = next((l[2:] for l in old_header[1:3] if l.startswith("# ") and " — " not in l
                      and not l.startswith("# format")), "").split(" Verified first")[0]
        write_bundle(name, merged, (title + " " if title else "")
                     + f"Verified first, dead/whitelist-only removed ({stamp}).")

    # ---- persist
    # One server per line: tens of thousands of records, and git diffs them line by line.
    HISTORY.write_text(
        '{"updatedAt":"' + stamp + '","servers":{\n'
        + ",\n".join(json.dumps(k) + ":" + json.dumps(v, separators=(",", ":"))
                     for k, v in sorted(history.items()))
        + "\n}}\n", encoding="utf-8")
    H.save_json(BLOCKLIST, {"updatedAt": stamp,
                            "note": "host:port and a.b.c:port (IPv4 /24) that pass gstatic but "
                                    "reset real sites. Value = block expiry (UTC).",
                            "hosts": dict(sorted(bl_hosts.items())),
                            "nets": dict(sorted(bl_nets.items()))})
    src_store["sources"] = src
    src_store["updatedAt"] = stamp
    H.save_json(SOURCES, src_store)

    counts = {v: sum(1 for x in verdicts.values() if x == v) for v in "owfpd"}
    report = {"ranAt": stamp, "tested": len(verdicts), "verdicts": counts,
              "verified": len(verified), "blockedHosts": len(bl_hosts),
              "blockedNets": len(bl_nets), "removedFromBundles": removed,
              "history": len(history),
              "topSources": sorted(([u, s["q"], round(s["t"], 1)] for u, s in src.items()
                                    if s["t"] >= 5), key=lambda x: -x[1])[:15]}
    H.save_json(REPORT, report)

    base = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles"
    H.update_readme_block("VERIFIED", "\n".join([
        f"Last check {stamp}: {len(verdicts)} servers tested through real sites "
        f"(YouTube, Wikipedia, BBC), not just a ping.",
        "",
        "| Result | Servers |", "|---|---|",
        f"| ✅ opened real sites | {counts['o']} |",
        f"| 🚫 whitelist-only (ping works, sites don't) | {counts['w']} |",
        f"| 🧊 froze under load | {counts['f']} |",
        f"| ⚠️ partial | {counts['p']} |",
        f"| ❌ dead | {counts['d']} |",
        "",
        f"**verified** ({len(verified)}): `{base}/verified.txt` · "
        f"**verified-lite**: `{base}/verified-lite.txt` · "
        f"**verified-iran**: `{base}/verified-iran.txt` · "
        f"**top 30, fastest** ({min(n_feed, 30)}): `{base}/top.txt`"]))

    # Top picks for people who paste configs by hand: a table, then all of them in one box.
    # Same ranking as the app: fast only (ping < 2.5 s, > 40 kB/s), Iran-fit protocols,
    # crowd reports and inside-Iran field results. verified[] is ranked by reliability
    # alone and put slow US-only servers on top, so it is only the fallback.
    top = feed_keys[:BEST_N] or verified[:BEST_N]
    fld = load_field(t=t)
    H.update_readme_block("BEST", best_block(
        stamp, [(uri_of[k], history.get(k) or {}, field_factor(k, fld) > 1) for k in top]))

    H.log(f"verify apply: {len(verdicts)} tested, o={counts['o']} w={counts['w']} "
          f"f={counts['f']} p={counts['p']} d={counts['d']}; verified {len(verified)}; "
          f"blocked {len(bl_hosts)} hosts / {len(bl_nets)} nets; removed {removed} bundle lines")
    return 0


NET_LABEL = {"tcp": "TCP", "ws": "WebSocket", "grpc": "gRPC", "xhttp": "XHTTP", "splithttp": "XHTTP",
             "httpupgrade": "HTTPUpgrade", "h2": "HTTP/2", "http": "HTTP/2", "kcp": "mKCP",
             "quic": "QUIC", "udp": "QUIC"}
SEC_LABEL = {"reality": "🛡️ Reality", "tls": "🔒 TLS", "none": "—"}
PROTO_LABEL = {"vless": "VLESS", "vmess": "VMess", "trojan": "Trojan", "ss": "Shadowsocks",
               "shadowsocks": "Shadowsocks", "hysteria2": "Hysteria2", "tuic": "TUIC",
               "wireguard": "WireGuard"}


def _flag(cc) -> str:
    """'US' -> 🇺🇸 US; unknown -> 🌐."""
    cc = str(cc or "").strip().upper()
    if len(cc) == 2 and cc.isascii() and cc.isalpha():
        return "".join(chr(0x1F1E6 + ord(c) - 65) for c in cc) + f" {cc}"
    return "🌐"


def _best_row(i: int, uri: str, rec: dict, iran: bool | None) -> str:
    """One row of the README top-10 table; iran None = no Iran column."""
    p, net, sec = proto_of(uri)
    if p in ("ss", "shadowsocks"):
        net, sec = "tcp", "none"
    d, sp = rec.get("d"), rec.get("sp")
    ping = f"{int(round(d))} ms" if d else "—"
    speed = "—" if not sp else (f"{sp / 1000:.1f} MB/s" if sp >= 1000 else f"{int(round(sp))} kB/s")
    return (f"| {MEDALS.get(i, '🏅')} {i} | **{PROTO_LABEL.get(p, p.upper())}** | "
            f"{SEC_LABEL.get(sec, sec)} | {NET_LABEL.get(net, net.upper())} | {_flag(rec.get('loc'))} | "
            f"{ping} | {speed} |" + ("" if iran is None else f" {'✅' if iran else '·'} |"))


def best_block(stamp: str, picks: list) -> str:
    """README top-10: a summary table, then every config in ONE copyable box.

    picks = [(uri, history record, opened from inside Iran?)] in rank order."""
    n_ir = sum(1 for _, _, ir in picks if ir)
    ir_note = f" · 🇮🇷 {n_ir} also opened from inside Iran" if n_ir else ""
    return "\n".join(
        [f"<sub>🕒 Last test <b>{stamp}</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s){ir_note}</sub>",
         "",
         "| Rank | Protocol | Security | Transport | Server | Ping | Speed |" + (" Iran |" if n_ir else ""),
         "|:-:|:--|:--|:--|:-:|--:|--:|" + (":-:|" if n_ir else "")] +
        [_best_row(i, u, rec, ir if n_ir else None) for i, (u, rec, ir) in enumerate(picks, 1)] +
        ["",
         f"**📋 All {len(picks)} in one box.** Press the copy icon at the top right of the box, "
         "then in your app choose **Import from clipboard**: every line becomes one server.",
         "",
         "```text"] + [u for u, _, _ in picks] + ["```"])


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    sub = ap.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("select", help="write the candidate list for xray-knife")
    s.add_argument("--budget", type=int, default=BUDGET)
    s.add_argument("--out")
    a = sub.add_parser("apply", help="read xray-knife JSONL and publish")
    a.add_argument("--results", required=True)
    args = ap.parse_args()
    VERIFY_DIR.mkdir(parents=True, exist_ok=True)
    started = time.time()
    rc = cmd_select(args) if args.cmd == "select" else cmd_apply(args)
    H.log(f"verify {args.cmd} done in {time.time() - started:.1f}s")
    return rc


if __name__ == "__main__":
    sys.exit(main())
