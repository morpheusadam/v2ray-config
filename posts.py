"""public Telegram channel pages of the last 4 days: posts that talk about VPN apps -> report/posts.jsonl"""
import html, json, re, sys, time, urllib.request
from concurrent.futures import ThreadPoolExecutor
T = time.time() - 4 * 86400; W = re.compile(r"vpn|وی ?پی ?ان|فیلتر ?شکن|فیلترشکن|متصل|وصل|نت ملی|اینترنت ملی|nora|نورا", re.I); n = [0, 0]
def page(c, b=""):
    try: return urllib.request.urlopen(urllib.request.Request(f"https://t.me/s/{c}{b}", headers={"User-Agent": "Mozilla/5.0"}), timeout=15).read().decode("utf-8", "ignore")
    except Exception: return ""
def one(c):
    R = []; b = ""
    for _ in range(4):
        h = page(c, b); old = False
        for m in re.split(r'<div class="tgme_widget_message_wrap', h)[1:]:
            d = re.search(r'datetime="([^"]+)"', m); x = re.search(r'tgme_widget_message_text[^>]*>(.*?)</div>', m, re.S)
            if not d or not x: continue
            at = time.mktime(time.strptime(d[1][:19], "%Y-%m-%dT%H:%M:%S"))
            if at < T: old = True; continue
            n[0] += 1; t = html.unescape(re.sub(r"<[^>]+>", " ", x[1])); t = re.sub(r"\b(vless|vmess|trojan|ss|hysteria2|hy2|tuic)://\S+", "<link>", t)
            if W.search(t): n[1] += 1; R.append(dict(c=c, at=d[1], t=t[:700]))
        m = re.search(r'data-before="(\d+)"', h)
        if old or not m: break
        b = "?before=" + m[1]
    return R
C = json.load(open("pool-sources.json"))["tg"] + "IRCF ircfspace filtershekan filterbaan digiato zoomit vahidonline persianvpnhub filternet_ir NetBlocks IranIntlTV bbcpersian proxymtproto iRoProxy v2ray_configs_pool".split()
with ThreadPoolExecutor(24) as ex, open("report/posts.jsonl", "w") as f:
    for R in ex.map(one, dict.fromkeys(C)):
        for r in R: f.write(json.dumps(r, ensure_ascii=False) + "\n")
print("channels", len(C), "posts", n[0], "about it", n[1])
