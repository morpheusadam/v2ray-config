#!/usr/bin/env python3
"""Nothing with an entry inside Iran is published unless the machine in Iran cleared it as nobody's own.

Servers inside Iran are the ones that survive a cut, and some of them are somebody's own. A runner
abroad cannot tell which, so the rule is default deny: right before a commit this drops every server
whose address is Iranian (by IP, by the address its name resolves to, or by a .ir name) from every
published file, unless its hash is in subs/verify/approved.json. A server whose address cannot be
found out is dropped too.

  guard.py clean [files...]     default: everything the workflows commit. Exit 1 = do not commit.
  guard.py approve [links.txt... results.jsonl...]   on the machine in Iran -> approved.json
On that machine the owner's private list (never part of this repository) decides what is approved, and for_mirror
applies it to what goes to the mirror.
"""
import base64, functools, hashlib, hmac, ipaddress, json, os, random, re, socket, sys, time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.parse import unquote

import harvest as H
import national as N
import verify as V

APPROVED = V.VERIFY_DIR / "approved.json"
PRIVATE = Path(os.environ.get("V2RV_PRIVATE") or os.path.expanduser("~/server/secrets/v2rv-private.txt"))
VALUES = Path(os.environ.get("V2RV_VALUES") or os.path.expanduser("~/server/secrets/v2rv-private-values.txt"))
MAX_UNSURE = 0.10       # more names than this without an answer = our resolver is broken, not the servers
RETRY = [0.5, 2, None]   # seconds between tries of a name
DNS = Path(os.environ.get("V2RV_DNS") or os.path.expanduser("~/.local/state/v2rv-mirror/dns.json"))     # answers kept between approvals
DNS_DAYS, DNS_SECONDS = 3, 240
KEY = re.compile(r"[^\s/@\"]+:\d{1,5}")


def sha(key):
    return hashlib.sha256(key.lower().encode()).hexdigest()[:20]


def approved():
    return set(H.load_json(APPROVED, {}).get("keys", []))


def iran_v6(registry):
    return [ipaddress.ip_network(f"{f[3]}/{f[4]}") for f in (l.split("|") for l in registry.splitlines())
            if len(f) > 4 and f[1] == "IR" and f[2] == "ipv6"]


def load_iran():
    """(IPv4 ranges, IPv6 networks); IPv6 is None when only the built-in IPv4 list is available."""
    r = H.http_get(N.IRAN_URL, max_bytes=60_000_000, timeout=60)
    v4 = N.parse_iran(r.text()) if r and r.ok else []
    return (v4, iran_v6(r.text())) if len(v4) >= 1000 else (N.load_iran(), None)


SAVED = {}       # name -> [when, addresses], read from DNS on the machine in Iran


@functools.lru_cache(None)
def ask(host):
    """All addresses; [] = the name does not exist; None = no answer, could be anything."""
    for wait in RETRY:
        try:
            return sorted({a[4][0] for a in socket.getaddrinfo(host, None, 0, socket.SOCK_STREAM)})
        except UnicodeError:
            return []
        except OSError as e:
            if getattr(e, "errno", None) in (socket.EAI_NONAME, getattr(socket, "EAI_NODATA", -5)):
                return []
            if wait:
                time.sleep(wait)
    return None


FILTER = ("10.10.34.", "2001:4188:2:600:10:10:34:")     # Iran's resolvers answer this for a blocked name: says nothing about it


def resolve(host):
    ips = SAVED[host][1] if host in SAVED else ask(host)
    return [i for i in ips if not i.startswith(FILTER)] or None if ips else ips


def inside(addr, iran):
    ip = ipaddress.ip_address(addr.split("%")[0])
    ip = getattr(ip, "ipv4_mapped", None) or ip
    if ip.version == 4:
        return N.in_ranges(str(ip), iran[0])
    return iran[1] is None or any(ip in n for n in iran[1])


def iranian(keys, iran=None):
    """Those of [keys] (host:port) that are inside Iran, or whose place nobody can tell."""
    keys, iran = set(keys), iran or load_iran()
    hosts = {k: V.split_key(k)[0].rstrip(".") for k in keys}
    names = sorted({h for h in hosts.values() if not N.is_ip(h) and not h.endswith(".ir")})
    with ThreadPoolExecutor(128) as ex:
        addrs = dict(zip(names, ex.map(resolve, names)))
    unsure = sum(a is None for a in addrs.values())
    if unsure > max(20, MAX_UNSURE * len(names)):
        raise RuntimeError(f"{unsure} of {len(names)} names got no answer")

    def bad(h):
        return h.endswith(".ir") or not (ips := [h] if N.is_ip(h) else addrs[h]) or any(inside(i, iran) for i in ips)
    verdict = {h: bad(h) for h in set(hosts.values())}
    return {k for k in keys if verdict[hosts[k]]}


def denied(keys):
    """For the workflows: servers that must not appear in anything published."""
    ok = approved()
    return iranian({k for k in keys if sha(k) not in ok})


@functools.lru_cache(None)
def plain(uri):
    """Everything a link says, also what it hides in base64 (vmess, ssr, ss)."""
    scheme, _, rest = uri.partition("://")
    if scheme.lower() not in ("vmess", "ssr", "ss"):
        return f"{uri} {unquote(uri)}".lower()
    body = unquote(rest.split("#")[0])
    return " ".join([uri, *(H.try_base64(p, 8) or "" for p in {body, body.split("@")[0], body.split("?")[0]})]).lower()


def secret_of(uri):
    """The user id or password: the same one on another address is the same owner's server."""
    scheme, _, rest = uri.partition("://")
    body = rest.split("#")[0].split("?")[0]
    if scheme == "vmess" and (m := re.search(r'"id"\s*:\s*"([^"]+)', plain(uri))):
        return m.group(1)
    if scheme == "ss":          # both shapes: base64(method:password)@host and base64(method:password@host:port)
        user = unquote(body.rsplit("@", 1)[0]) if "@" in body else (H.try_base64(unquote(body), 8) or "").rsplit("@", 1)[0]
        if ":" not in user:
            user = H.try_base64(user, 8) or user
        return user.partition(":")[2].lower() or user.lower()
    return unquote(body.rsplit("@", 1)[0]).lower() if "@" in body else ""


def private_words():
    """Both lists: names and addresses in the first, ids, keys and passwords in the second. One missing or empty = stop:
    with half of the knowledge a private server looks like anyone's."""
    lists = [f.read_text(encoding="utf-8-sig").lower().split() for f in (PRIVATE, VALUES)]
    if not all(lists):
        raise RuntimeError("a private list is empty: nothing may be published")
    return sorted({w for ws in lists for w in ws})


def private_hosts():
    """What in the list is a host name or an address by itself (the rest are only words to look for)."""
    hosts = {re.sub(r":\d+$", "", w) for w in private_words() if "." in w and not re.search(r"[/@]", w)}
    return {h for h in hosts if N.is_ip(h) or re.fullmatch(r"[\w-]+(\.[\w-]+)+", h)}


def owners_filter(links):
    """is_private(link) from the private list, and from what its servers share with other links: address, id, password.
    is_private.key(host:port) is the same question for a record without a link."""
    words, hosts_of = private_words(), {}
    for u in links:
        if s := secret_of(u):
            hosts_of.setdefault(s, set()).add(V.key_of(u))
    mine = [u for u in links if any(w in plain(u) for w in words)]
    # an id used by dozens of unrelated links is a public one ("telegram", all zeros), not the owner's
    ids = {s for s in map(secret_of, mine) if len(s) >= 16 or len(s) >= 8 and len(hosts_of[s]) <= 10}
    mine += [u for u in links if secret_of(u) in ids]
    addr = lambda h: {h} if N.is_ip(h) else {h, *(resolve(h) or [])}
    places = set().union(*map(addr, {V.split_key(k)[0] for k in map(V.key_of, mine) if k} | private_hosts()))
    # thousands of unrelated servers share Cloudflare's addresses; there the name inside the link tells them apart
    places = {p for p in places if not (N.is_ip(p) and any(ipaddress.ip_address(p) in n for n in V.CLOUDFLARE))}

    @functools.lru_cache(None)
    def by_key(key):
        return any(w in key.lower() for w in words) or bool(addr(V.split_key(key)[0].rstrip(".")) & places)

    @functools.lru_cache(None)
    def is_private(uri):
        k = V.key_of(uri)
        return not k or any(w in plain(uri) for w in words) or secret_of(uri) in ids or by_key(k)
    is_private.key = by_key
    return is_private


PROXIES = H.PROXY_FILE.parent


def links_of(path, text=None):
    """Every server link in a file; the open proxies of proxies/ count as links too."""
    text = path.read_text(encoding="utf-8", errors="ignore") if text is None else text
    if path.parent == PROXIES:
        return [f"{p[2] or 'http'}://{p[0]}:{p[1]}" for l in text.splitlines() if path.suffix == ".txt" and (p := H.parse_proxy_line(l.rsplit("\t", 1)[-1]))]
    return H.CONFIG_URI_RE.findall(text)


def rewrite(path, drop, keys_seen=None):
    """Drops from one file what drop(key, uri) refuses; with [keys_seen] it only collects."""
    text = path.read_text(encoding="utf-8")

    def refuse(key, uri=""):
        if keys_seen is not None:
            keys_seen.add(key)
            return False
        return drop(key, uri)

    def bad(s):
        if path.parent == PROXIES and path.suffix == ".txt":
            p = H.parse_proxy_line(s.rsplit("\t", 1)[-1])
            return bool(p) and refuse(f"{p[0].lower()}:{p[1]}")
        if "://" in s:
            hits = [(V.key_of(u), u) for u in H.CONFIG_URI_RE.findall(s)]
            # a link nobody can read goes, but not a README line that only names a scheme
            return any([refuse(k, u) if k else keys_seen is None and path.suffix != ".md" for k, u in hits])
        return bool(KEY.fullmatch(s)) and refuse(s.lower())

    def walk(x):
        if isinstance(x, dict):
            return {k: walk(v) for k, v in x.items() if not bad(k) and not hit(v)}
        return [walk(v) for v in x if not hit(v)] if isinstance(x, list) else x

    def hit(v):
        if isinstance(v, dict):
            return any([isinstance(v.get(f), str) and bad(v[f]) for f in ("u", "k")])
        return isinstance(v, str) and bad(v)

    if path.suffix == ".json":
        doc = json.loads(text)
        new = walk(doc)
        if keys_seen is None and new != doc:
            if path == V.HISTORY:       # one server per line, see verify.py
                out = ('{"updatedAt":' + json.dumps(new["updatedAt"]) + ',"servers":{\n' + ",\n".join(
                    json.dumps(k) + ":" + json.dumps(v, separators=(",", ":")) for k, v in new["servers"].items()) + "\n}}\n")
            else:
                out = json.dumps(new, ensure_ascii=False, **({"indent": 1} if text.startswith("{\n") else {"separators": (",", ":")}))
            path.write_text(out, encoding="utf-8")
        return
    lines = text.split("\n")
    keep = [l for l in lines if not bad(l.split("\t")[0] if path.suffix == ".tsv" else l)]
    if keys_seen is None and len(keep) != len(lines):
        left = [l for l in keep if "://" in l and not l.startswith("#")]
        if path.parent == H.BUNDLE_DIR:
            keep = [re.sub(r"— \d+ configs", f"— {len(left)} configs", l) if l.startswith("# ") else l for l in keep]
            (path.parent / f"{path.stem}-base64.txt").write_text(base64.b64encode("\n".join(left).encode()).decode(), encoding="utf-8")
        path.write_text("\n".join(keep), encoding="utf-8")


def published():
    return [p for p in [*sorted(H.BUNDLE_DIR.glob("*.txt")), *sorted((H.HERE / "app").glob("*.json")),
                        *sorted(V.VERIFY_DIR.glob("*.json")), V.OWNERS, *sorted(H.HERE.glob("README*.md")),
                        H.PROXY_FILE, H.PROXY_STATUS, H.PROXY_RETIRED]
            if p.exists() and not p.stem.endswith("-base64") and p not in (APPROVED, V.SOURCES, V.BLOCKLIST)
            and p.name not in ("index.txt", "upstream.json", "notice.json")]


def clean(files=None, own=False):
    """The public rule only, the same as on a runner. [own] also takes out the owner's servers; never commit that: the
    diff would consist of exactly the private ones. For files that stay local."""
    files, keys = files or published(), set()
    for p in files:
        rewrite(p, None, keys)
    private = None
    if own:
        SAVED.update(H.load_json(DNS, {}))
        private = owners_filter(list(dict.fromkeys(u for p in files for u in links_of(p))))
    no = denied(keys) | {k for k in keys if private and private.key(k)}
    for p in files:
        rewrite(p, lambda k, u: k in no or bool(private and u and private(u)))
    print(f"guard: {len(keys)} servers in {len(files)} files, {len(no)} held back, {len(approved())} approved")
    return 0


def for_mirror(doc):
    """A feed for the mirror inside Iran. Pushed during a cut too, when foreign names do not resolve: a name without
    an answer stays (the feed it came from was cleaned already), a known Iranian address still needs approval."""
    top = doc["top"]
    SAVED.update(H.load_json(DNS, {}))
    with ThreadPoolExecutor(16) as ex:          # fills ask's cache
        list(ex.map(resolve, private_hosts() | {V.split_key(e["k"])[0] for e in top if not N.is_ip(V.split_key(e["k"])[0])}))
    private, ok, iran = owners_filter([e["u"] for e in top]), approved(), (N.builtin_iran(), None)

    def refuse(key):
        h = V.split_key(key)[0]
        known = h.endswith(".ir") or any(inside(i, iran) for i in ([h] if N.is_ip(h) else resolve(h) or []))
        return private.key(key) or known and sha(key) not in ok
    return {**doc, "top": [e for e in top if not refuse(e["k"]) and not private(e["u"])],
            "dead": [k for k in doc.get("dead", []) if not refuse(k)]}


def look_up(names, seconds=DNS_SECONDS):
    """Asks for [names] within [seconds]: in a cut one name takes long and there are thousands. Answers are kept on
    disk, an old one serves until a new one comes. Returns the names there was no time for."""
    SAVED.update(H.load_json(DNS, {}))
    t, late, mine, new = time.time(), set(), private_hosts(), {}
    words = private_words()
    todo = [h for h in {*names, *mine} if h not in SAVED or t - SAVED[h][0] > DNS_DAYS * 86400]
    random.shuffle(todo)
    # the owner's own first: every other server is compared with their addresses; .ir names answer even in a cut
    todo.sort(key=lambda h: (h not in mine and not any(w in h for w in words), not h.endswith(".ir")))

    def one(h):
        if time.time() - t > seconds:
            late.add(h)
        elif (ips := ask(h)) is not None:
            new[h] = [int(t), ips]
    with ThreadPoolExecutor(12) as ex:          # more than this and the machine's own resolver chokes
        list(ex.map(one, todo))
    SAVED.update(new)
    DNS.parent.mkdir(parents=True, exist_ok=True)
    DNS.write_text(json.dumps(SAVED), encoding="utf-8")
    for h in todo:
        SAVED.setdefault(h, [0, None])          # do not ask again in this run
    print(f"guard: {len(names)} names, {len(todo)} to ask, {len(new)} answered, {len(late)} not reached, "
          f"{sum(SAVED[h][1] is None for h in mine if not N.is_ip(h))} private without an answer, {time.time() - t:.0f} s")
    return {h for h in late if SAVED[h][1] is None}


COVER = Path(os.environ.get("V2RV_COVER") or os.path.expanduser("~/server/secrets/v2rv-cover.key"))


def held_back(host, share=0.10):
    """If only private servers were missing from the published list, their absence would name them. So a fixed share of
    ordinary hosts stays out too, chosen with a random key that never leaves this machine."""
    if not COVER.exists():
        COVER.parent.mkdir(parents=True, exist_ok=True)
        COVER.touch(mode=0o600)
        COVER.write_bytes(os.urandom(32))
    return hmac.new(COVER.read_bytes(), host.encode(), "sha256").digest()[0] < share * 256


def approve(pools=(), results=(), out=None, seconds=float(os.environ.get("V2RV_DNS_SECONDS", DNS_SECONDS))):
    """Clears servers with an Iranian (or, during a cut, unknown) address that are not private. The only question here is
    whose server it is; whether it works decides its place (see order). [pools]: more link files, e.g. what this machine
    collected itself, so that the workflows know a server before they meet it. No private list, no approval."""
    private_words()
    RETRY[:] = [None]       # during a cut no foreign name resolves, and here an unknown place is no obstacle
    links = {u for p in published() for u in links_of(p)}
    pool = {u for p in pools for u in links_of(Path(p))}
    last, before = passes(results), approved()
    of = {u: k for u in links | pool | set(last) if (k := V.key_of(u))}
    name = lambda k: V.split_key(k)[0].rstrip(".")
    late = look_up({h for k in of.values() if not N.is_ip(h := name(k))}, seconds)
    private = owners_filter(list(of))
    own = {k for u, k in of.items() if private(u)}
    iran = (N.builtin_iran(), None)

    def place(key):
        """1 = inside Iran, 0 = abroad, None = nobody can tell from here."""
        h = name(key)
        ips = [h] if N.is_ip(h) else resolve(h) or []
        return 1 if h.endswith(".ir") or any(inside(i, iran) for i in ips) else 0 if ips else None
    # a record without a link (history, dead) is never cleared: its id cannot be compared
    ok = {of[u] for u in of if (place(of[u]) != 0 if u in links else place(of[u]))} - own
    ok = {k for k in ok if name(k) not in late or sha(k) in before}       # not asked is not the same as no answer

    worked = {of[u] for u in last if u in of}
    ok = {k for k in ok if k in worked or not held_back(name(k))}

    def both(key):          # national.pin publishes the address instead of the name
        host, port = V.split_key(key)
        return {key, *(f"{h}:{port}" for h in ([] if N.is_ip(host) else resolve(host) or []))} - own
    here = {}
    for u, at in last.items():
        for k in both(of[u]) if u in of and of[u] not in own else ():
            here[sha(k)] = max(at, here.get(sha(k), 0))
    done = sorted({sha(k) for key in ok for k in both(key)})
    H.save_json(out or APPROVED, {"v": 1, "keys": done, "passed": dict(sorted(here.items()))})
    print(f"guard: {len(links)} published and {len(pool)} collected links, {len(own)} private servers, {len(ok)} cleared, {len(here)} passed here")
    return 0


def passes(results):
    """link -> when it last opened YouTube in this machine's own tests."""
    last = {}
    for f in results:
        for line in open(f, encoding="utf-8"):
            r = json.loads(line)
            if r.get("st") == "ok" and r.get("yt") == "204":
                u = r["u"].split("#")[0]
                last[u] = max(int(r.get("at") or 0), last.get(u, 0))
    return last


def passed():
    """hash -> when that server last opened YouTube on the machine in Iran."""
    return H.load_json(APPROVED, {}).get("passed", {})


def order(top, last=None):
    """Servers that passed inside Iran first, the newest pass on top; the others keep their order. The scores move with
    the places, because the app sorts by them."""
    last = passed() if last is None else last
    new = sorted(top, key=lambda e: -last.get(sha(e["k"]), 0))
    scores = sorted((e["s"] for e in top if "s" in e), reverse=True)
    return [{**e, "s": s} for e, s in zip(new, scores)] if len(scores) == len(top) else new


if __name__ == "__main__":
    cmd, *rest = sys.argv[1:] or ["clean"]
    try:
        sys.exit({"clean": lambda: clean([Path(p).resolve() for p in rest]), "clean-own": lambda: clean([Path(p).resolve() for p in rest], own=True), "approve": lambda: approve(*[[f for f in rest if f.endswith(".jsonl") == r] for r in (False, True)])}[cmd]())
    except Exception as e:      # an unfinished guard means: publish nothing
        print(f"guard: FAILED, nothing may be published: {type(e).__name__}: {e}", file=sys.stderr)
        sys.exit(1)
