"""Reads the public lists and keeps only servers with an entry inside Iran -> pool.jsonl ({u, s}). Runs on a GitHub runner; the result is encrypted before upload."""
import collections, html, json, os, re, sys, time, urllib.parse, urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
sys.path.insert(0, os.getcwd())
import guard as G, harvest as H, verify as V
T0 = time.time(); LIMIT = 540; best = {}; n = collections.Counter(); TOK = os.environ.get("GITHUB_TOKEN", "")
GOOD = re.compile(r"iran|[/_.-]ir\b|melli|national|tunnel|white|sni|bypass|cidr|reality|vless|all|mix|sub", re.I)
BAD = re.compile(r"\.(py|js|ts|go|png|jpg|svg|ya?ml|html|css|sh|md|exe|apk|zip|gz|mmdb|dat|lock|toml)$", re.I)
def get(u, big=6_000_000, head=None):
    if time.time() - T0 > LIMIT: return ""
    r = H.http_get(u, max_bytes=big, timeout=15, headers=head)
    return r.text() if r and r.ok else ""
def links(t):
    t = html.unescape(re.sub(r"<br/?>", "\n", t)); return H.CONFIG_URI_RE.findall(H.try_base64(t) or t)
def keep(src, L):
    n["sources"] += 1; n["links"] += len(L)
    for u in L:
        u = u.split("#")[0].strip()
        if len(u) < 2500 and "…" not in u: best.setdefault(u, src)
def url(u): keep(u, links(get(u)))
def tg(c):
    b = ""; 
    for _ in range(3):
        t = get(f"https://t.me/s/{c}" + b); keep("tg_" + c, links(t)); m = re.search(r'data-before="(\d+)"', t)
        if not m: break
        b = "?before=" + m[1]
def api(p):
    try: return json.loads(get("https://api.github.com" + p, head={"Authorization": "Bearer " + TOK} if TOK else None) or "{}")
    except ValueError: return {}
def repo(r):
    F = [f for f in api(f"/repos/{r}/git/trees/HEAD?recursive=1").get("tree", []) if f["type"] == "blob" and 300 < f.get("size", 0) < 6_000_000 and not BAD.search(f["path"])]
    F.sort(key=lambda f: (not GOOD.search(f["path"]), -f["size"]))
    for f in F[:8]: keep(f"gh_{r}/{f['path']}", links(get(f"https://raw.githubusercontent.com/{r}/HEAD/" + urllib.parse.quote(f["path"]))))
def main():
    src = json.load(open("pool-sources.json")); repos = list(src["gh"]); day = time.strftime("%Y-%m-%d", time.gmtime(T0 - 4 * 86400))
    for q in ("v2ray", "vless", "reality vpn", "v2ray iran", "vless iran", "free v2ray", "config collector", "proxy collector", "hiddify", "telegram configs"):
        for p in (1, 2):
            repos += [x["full_name"] for x in api(f"/search/repositories?q={urllib.parse.quote(q)}+pushed:>{day}&sort=updated&per_page=100&page={p}").get("items", [])]
        time.sleep(2)
    repos = list(dict.fromkeys(repos)); urls = list(json.load(open("subs/verify/sources.json"))["sources"]); print("urls", len(urls), "channels", len(src["tg"]), "repos", len(repos), flush=True)
    with ThreadPoolExecutor(48) as ex:
        J = [ex.submit(f, a) for f, L in ((tg, src["tg"]), (url, urls), (repo, repos[:900])) for a in L]
        for j in as_completed(J):
            if j.exception(): n["errors"] += 1
    by = collections.defaultdict(list)
    for u, s in best.items():
        try: k = V.key_of(u)
        except Exception: k = None
        if k: by[k].append((u, s))
    iran = G.load_iran(); G.RETRY = (0,)
    def typ(u):
        """links a CDN can carry: ws, grpc, httpupgrade, xhttp, not reality -> the names in them"""
        q = {k.lower(): v[0] for k, v in urllib.parse.parse_qs(urllib.parse.urlsplit(u).query).items()}
        if u.startswith("vmess://"):
            try: j = json.loads(H.try_base64(u[8:]))
            except Exception: return ()
            net, sec, hs = str(j.get("net")), str(j.get("tls")), (j.get("sni"), j.get("host"), j.get("add"))
        else: net, sec, hs = q.get("type", ""), q.get("security", ""), (q.get("sni"), q.get("host"), V.split_key(V.key_of(u))[0])
        if sec == "reality" or net not in ("ws", "grpc", "httpupgrade", "xhttp", "splithttp", "http", "h2"): return ()
        return [str(h).lower().rstrip(".") for h in hs if h and re.fullmatch(r"[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}", str(h)) and not re.search(r"(workers|pages)\.dev$", str(h), re.I)]
    X = {}
    for k, L in by.items():
        for u, s in L[:6]:
            try: hs = typ(u)
            except Exception: hs = ()
            if hs: X[u] = (s, hs)
    names = list({h for s, hs in X.values() for h in hs})
    with ThreadPoolExecutor(200) as ex: A = dict(zip(names, ex.map(lambda h: G.resolve(h) or [], names)))
    home = {h: a for h, a in A.items() if any(G.inside(i, iran) for i in a)}; inside = set()
    with open("pool.jsonl", "w") as f:
        for u, (s, hs) in X.items():
            at = {h: home[h] for h in hs if h in home}
            if at: inside.add(V.key_of(u)); f.write(json.dumps({"u": u, "s": s, "at": at}) + "\n")
    print("cdn-type links", len(X), "names", len(names), "no address", sum(not a for a in A.values()), "names in Iran", len(home), flush=True)
    print(dict(n), "servers", len(by), "inside Iran", len(inside), "took", int(time.time() - T0), flush=True)
main()
