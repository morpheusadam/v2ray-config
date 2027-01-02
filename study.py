"""Static reading of published Android apps: nothing is run. Everything found goes to report/, which is encrypted before upload."""
import collections, hashlib, json, os, re, subprocess, sys, urllib.request, zipfile, pathlib
OUT = pathlib.Path("report"); OUT.mkdir(exist_ok=True); UA = {"User-Agent": "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"}
def get(u, big=300_000_000):
    try:
        with urllib.request.urlopen(urllib.request.Request(u, headers=UA), timeout=60) as r: return r.read(big)
    except Exception as e: note(f"get {u.split('?')[0][:120]}: {e}"); return b""
def note(s): open(OUT / "notes.txt", "a").write(str(s) + "\n")
def fetch(pkg):
    d = pathlib.Path("apk") / pkg; d.mkdir(parents=True, exist_ok=True)
    try: j = json.loads(get("https://ws75.aptoide.com/api/7/app/getMeta?package_name=" + pkg)); f = j["data"]["file"]; note(f"{pkg} aptoide {f['vername']} {f.get('path')}"); b = get(f["path"]); b[:2] == b"PK" and (d / "aptoide.apk").write_bytes(b)
    except Exception as e: note(f"{pkg} aptoide none {e}")
    for s in ("apk-pure",):
        r = subprocess.run(["./apkeep", "-a", pkg, "-d", s, str(d)], capture_output=True, text=True, timeout=400); note(f"{pkg} apkeep {s}: {(r.stdout + r.stderr)[-400:]}")
    for u in (f"https://d.apkpure.com/b/XAPK/{pkg}?version=latest", f"https://d.apkpure.net/b/APK/{pkg}?version=latest"):
        if any(d.iterdir()): break
        b = get(u); b[:2] == b"PK" and (d / "pure.apk").write_bytes(b)
    return [p for p in d.iterdir() if p.is_file()]
URL = re.compile(rb"(?:https?|wss?|vless|vmess|trojan|ss|hysteria2?|hy2|tuic|wg|tg)://[\x21-\x7e]{4,300}"); IPP = re.compile(rb"(?<![\d.])(?:\d{1,3}\.){3}\d{1,3}(?::\d{2,5}|/\d{1,2})?(?![\d.])")
KEY = re.compile(rb"[\x20-\x7e]{0,80}(?:reality|fragment|tlshello|clean.?ip|domain.?front|sni|xhttp|splithttp|wireguard|amnezia|psiphon|openvpn|hysteria|sing-?box|libbox|libv2ray|xray|warp|snowflake|meek|dnstt|slipstream|naive|trojan|shadowsocks|arvan|\.ir\b|iran|cdn|remoteconfig|firebaseio|supabase|workers\.dev|github|telegram|t\.me)[\x20-\x7e]{0,120}", re.I)
def study(pkg, f):
    o = OUT / f"{pkg}-{f.stem}.txt"; w = lambda *a: open(o, "a").write(" ".join(map(str, a)) + "\n")
    w("file", f.name, f.stat().st_size, hashlib.sha256(f.read_bytes()).hexdigest()); work = [f]; z = zipfile.ZipFile(f); tmp = pathlib.Path("un") / pkg / f.stem; tmp.mkdir(parents=True, exist_ok=True)
    for i, n in enumerate(x for x in z.namelist() if x.endswith(".apk")): p = tmp / f"part{i}.apk"; p.write_bytes(z.read(n)); work.append(p); w("inner", n)
    for a in work:
        y = zipfile.ZipFile(a); w("\n##", a.name); ab = collections.defaultdict(list)
        for i in y.infolist():
            if i.filename.endswith(".so"): ab[i.filename.split("/")[1] if i.filename.count("/") > 1 else "?"].append(f"{os.path.basename(i.filename)}:{i.file_size}")
            elif i.filename.startswith(("assets/", "res/raw")) or re.search(r"\.(json|dat|txt|conf|ovpn|js|bundle|properties)$", i.filename): w("asset", i.filename, i.file_size)
        for k, v in ab.items(): w("libs", k, v)
        try: w(subprocess.run("aapt2 dump badging %s | grep -E \"^package|sdkVersion|uses-permission|application-label:\"" % a, shell=True, capture_output=True, text=True).stdout[:3000])
        except Exception as e: w(e)
        for i in y.infolist():
            n = i.filename
            if not (n.endswith(".dex") or n.startswith("assets/") or n.startswith("res/raw") or (n.endswith(".so") and ("arm64" in n))) or i.file_size > 150_000_000: continue
            b = y.read(i); big = n.endswith(".so") and i.file_size > 12_000_000
            U = sorted(set(URL.findall(b))); I = sorted(set(IPP.findall(b))); K = [] if big else list(dict.fromkeys(m.strip() for m in KEY.findall(b)))
            if big: w(f"\n-- {n} big core; go modules:", sorted(set(m.decode() for m in re.findall(rb"(?:github\.com|golang\.zx2c4\.com|gvisor\.dev)/[\w.-]+/[\w.-]+", b)))[:150])
            if U or I or K:
                w(f"\n-- {n}", i.file_size)
                for t, L, c in (("url", U, 400 if not big else 120), ("ip", I, 200 if not big else 60), ("key", K, 500)):
                    for s in L[:c]: w(t, s.decode("latin1")[:300])
            if n.startswith("assets/") and i.file_size < 200_000 and not re.search(r"\.(ttf|otf|png|webp|jpg|svg|lottie)$", n): (OUT / f"{pkg}-asset-{re.sub(r'[^A-Za-z0-9.]+', '_', n)}").write_bytes(b)
        if a.stat().st_size < 200_000_000 and any(n.endswith(".dex") for n in y.namelist()):
            s = tmp / ("src-" + a.stem); subprocess.run(["jadx/bin/jadx", "--no-res", "-q", "-j", "4", "-d", str(s), str(a)], capture_output=True, timeout=700)
            tree = collections.Counter("/".join(p.relative_to(s / "sources").parts[:3]) for p in s.rglob("*.java")); w("packages", tree.most_common(120))
            own = [p for p in s.rglob("*.java") if not re.match(r"(android|androidx|kotlin|kotlinx|com/google|com/facebook|okhttp3|okio|retrofit2|com/bumptech|com/squareup|org/json|io/reactivex|com/unity3d|com/applovin|com/ironsource|com/bytedance|com/vungle|com/mbridge|com/inmobi|io/flutter|com/android|org/jetbrains|com/adjust|com/appsflyer|com/yandex|coil|dagger|javax|j\$|com/airbnb|com/fyber|com/chartboost|com/tapjoy|com/my|ru/|io/bidmachine|com/explorestack|com/amazon)", p.relative_to(s / "sources").as_posix())]
            hit = [p for p in own if re.search(r"https?://|vless|reality|fragment|\bsni\b|RemoteConfig|outbound|inbound|openvpn|wireguard|psiphon|decrypt|Cipher|InetAddress|addDnsServer|libbox|xray|v2ray", p.read_text(errors="ignore"), re.I)]; tot = 0
            with zipfile.ZipFile(OUT / f"{pkg}-{f.stem}-src.zip", "a", zipfile.ZIP_DEFLATED) as q:
                for p in sorted(hit, key=lambda p: p.stat().st_size):
                    tot += p.stat().st_size
                    if tot > 12_000_000: break
                    if p.stat().st_size < 400_000: q.write(p, p.relative_to(s / "sources").as_posix())
            w("own classes", len(own), "with network words", len(hit))
def appteka(q):
    for u in (f"https://appteka.store/search?q={q}", f"https://appteka.store/api/1/app/search?query={q}&offset=0&locale=en"):
        b = get(u); note(f"appteka {u} {len(b)}"); (OUT / f"appteka-{len(u)}.html").write_bytes(b[:150_000])
for pkg in sys.argv[1:]:
    try:
        for f in fetch(pkg): study(pkg, f)
    except Exception as e: note(f"{pkg} failed {type(e).__name__} {e}")
appteka("noravpn")
