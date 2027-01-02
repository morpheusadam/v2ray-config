#!/usr/bin/env python3
"""Writes app/telegram.json: MTProto proxies for the Telegram app, newest first.

Only links that were already published for everyone: public channel pages (t.me/s/...) and public
GitHub lists. Nothing is tested here; what opens from a data centre says little about a phone in
Iran, so the app tests every one of them on the phone before showing it.
"""
import base64, html, json, re, sys, urllib.request
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timedelta, timezone
from pathlib import Path
from urllib.parse import unquote

OUT = Path(__file__).resolve().parent / "app" / "telegram.json"
KEEP, PAGES, MAX_AGE_H = 400, 4, 72
CHANNELS = """ProxyMTProto MTProxyStar proxymtprotoir MTProtoProxies_ir tgmtproxy webproxy mtpro_xyz ProxyMTProtoir
TelMTProto MTProxy_Iran Proxy_Qavi DailyMTProto NewMTProxy hiproxy PyroProxy ProxyHagh_ir iMTProtoProxy MTProtoTG
proxy_mtm mtproxyz""".split()
LISTS = ["SoliSpirit/mtproto/master/all_proxies.txt", "Grim1313/mtproto-for-telegram/master/all_proxies.txt",
         "ALIILAPRO/MTProtoProxy/main/mtproto.txt"]
LINK = re.compile(r"(?:tg://|(?:https?://)?(?:t|telegram)\.me/)proxy\?([^\s\"'<>`)\]|]+)", re.I)
HOST = re.compile(r"(?=.*[a-z0-9])[a-z0-9-]+(\.[a-z0-9-]+)+")


def get(url):
    try:
        req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
        with urllib.request.urlopen(req, timeout=25) as r:
            return r.read(2_000_000).decode("utf-8", "replace")
    except OSError:
        return ""


def good_secret(s):
    try:
        b = bytes.fromhex(s) if re.fullmatch(r"([0-9a-fA-F]{2})+", s) else \
            base64.urlsafe_b64decode(s.rstrip("=") + "=" * (-len(s.rstrip("=")) % 4))
    except ValueError:
        return False
    return len(b) == 16 or (len(b) == 17 and b[0] == 0xDD) or (17 < len(b) < 200 and b[0] == 0xEE)


def links(text):
    """(host, port) -> link, for every well-formed proxy link in [text]."""
    for m in LINK.finditer(text):
        q = {k.lower(): unquote(v).strip() for k, _, v in (p.partition("=") for p in re.split(r"&(?:amp;)?", m[1]))}
        host, port = q.get("server", "").rstrip(".").lower(), q.get("port", "")
        sec = q.get("secret", "").replace(" ", "+").replace("+", "-").replace("/", "_")
        if not HOST.fullmatch(host) or re.match(r"(127|10|0|192\.168)\.", host) or not port.isdigit() \
                or not 0 < int(port) < 65536 or not re.fullmatch(r"[\w=-]{22,300}", sec, re.A) or not good_secret(sec):
            continue
        yield (host, int(port)), f"tg://proxy?server={host}&port={int(port)}&secret={sec}"


def channel(name):
    out, before, oldest = [], "", (datetime.now(timezone.utc) - timedelta(hours=MAX_AGE_H)).isoformat()
    for _ in range(PAGES):
        page = get(f"https://t.me/s/{name}" + (f"?before={before}" if before else ""))
        stamps = []
        for block in page.split("tgme_widget_message_wrap")[1:]:
            t = re.findall(r'datetime="([^"]+)"', block)
            if t and t[-1] >= oldest:
                stamps.append(t[-1])
                out += [(t[-1], k, l) for k, l in links(html.unescape(block))]
        more = re.search(r'data-before="(\d+)"', page)
        if not stamps or not more:
            break
        before = more[1]
    return out


def main():
    with ThreadPoolExecutor(6) as ex:
        dated = [x for r in ex.map(channel, CHANNELS) for x in r]
        lists = list(ex.map(lambda p: get("https://raw.githubusercontent.com/" + p), LISTS))
    best = {}
    for _, key, link in sorted(dated, reverse=True):
        best.setdefault(key, link)
    channels = len(best)
    for text in lists:      # no dates in these: behind every dated one
        for key, link in links(html.unescape(text)):
            best.setdefault(key, link)
    print(f"telegram: {channels} from channels, {len(best)} in all")
    if len(best) < 50:      # a bad hour must not replace a good list
        print("telegram: too few, the old list stays")
        return 0
    stamp = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    OUT.write_text(json.dumps({"v": 1, "updatedAt": stamp, "top": list(best.values())[:KEEP]}, indent=0) + "\n", encoding="utf-8")
    return 0


def check():
    k = "00112233445566778899aabbccddeeff"
    t = f'<a href="https://t.me/proxy?server=A.b.com.&amp;port=443&amp;secret=ee{k}61"> tg://proxy?server=1.2.3.4&port=0&secret={k} tg://proxy?server=10.1.1.1&port=1&secret={k} tg://proxy?server=1.2.3.4&port=8&secret=zz'
    assert [l for _, l in links(t)] == [f"tg://proxy?server=a.b.com&port=443&secret=ee{k}61"]


if __name__ == "__main__":
    check()
    sys.exit(0 if "--check" in sys.argv else main())
