"""Offline test of the publishing guard. Run: python3 tools/test_guard.py"""
import base64, json, pathlib, sys, tempfile
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import guard as G, harvest as H, verify as V

tmp = pathlib.Path(tempfile.mkdtemp())
IRAN = (G.N.parse_iran("ripencc|IR|ipv4|5.22.0.0|65536|2012|allocated|x"), G.iran_v6("ripencc|IR|ipv6|2a01:5ec0::|32|2012|allocated|x"))
DNS = {"abroad.com": ["9.9.9.9"], "hidden.com": ["5.22.0.7"], "both.com": ["9.9.9.9", "5.22.0.8"], "gone.com": [], "mute.com": None,
       "mine.com": ["9.9.9.50"]}
asked = []
G.load_iran, G.ask = lambda: IRAN, lambda h: asked.append(h) or DNS.get(h, [])
G.DNS = tmp / "dns" / "dns.json"
# ordinary servers stay out too, always the same ones, so that a missing one says nothing
G.COVER = pathlib.Path(tempfile.mkdtemp()) / "secrets" / "cover.key"
held = [G.held_back(f"h{i}.ir") for i in range(3000)]
assert 200 < sum(held) < 400 and held == [G.held_back(f"h{i}.ir") for i in range(3000)]
G.held_back = lambda host, share=0: False
G.APPROVED, G.PRIVATE, G.VALUES = tmp / "approved.json", tmp / "none.txt", tmp / "none2.txt"
H.BUNDLE_DIR, V.HISTORY = tmp, tmp / "history.json"
b64 = lambda s: base64.b64encode(s.encode()).decode()
ss = lambda rest: "ss://" + b64("aes-256-gcm:SuperSecretPassw0rd") + rest
L = lambda host, i="11111111-2222-3333-4444-555555555555": f"vless://{i}@{host}:443?security=reality&sni=a.com#x"
vm = lambda host: "vmess://" + base64.b64encode(json.dumps({"add": host, "port": "443", "id": "v" * 36}).encode()).decode()

# the filter's own address is no answer: it must not make blocked names look like one server, or like one abroad
DNS["blocked.com"] = ["10.10.34.35", "2001:4188:2:600:10:10:34:35"]; DNS["half.com"] = ["10.10.34.36", "9.9.9.9"]
assert G.resolve("blocked.com") is None and G.resolve("half.com") == ["9.9.9.9"] and G.resolve("gone.com") == []
del DNS["blocked.com"], DNS["half.com"]

# who is inside: by address, by resolved name, by .ir, by one of several addresses, IPv6, and unknown = inside
assert G.iranian({f"{h}:1" for h in ("5.22.0.1", "9.9.9.9", "x.ir", *DNS, "2a01:5ec0::1", "2a02::1", "::ffff:5.22.0.1")}) == {
    f"{h}:1" for h in ("5.22.0.1", "x.ir", "hidden.com", "both.com", "gone.com", "mute.com", "2a01:5ec0::1", "::ffff:5.22.0.1")}
assert G.inside("2a02::1", (IRAN[0], None))                     # no IPv6 list: nobody can tell

DNS.update({"unseen.com": ["5.22.0.50"], "alias.com": ["5.22.0.50"], "late.com": ["5.22.0.60"], "www.mine.com": ["104.16.0.1"]})
good, bad = [L("9.9.9.9"), L("abroad.com"), vm("9.9.9.8")], [L("5.22.0.1"), L("hidden.com"), vm("5.22.0.2"), L("x.ir"), L("gone.com")]
def files():
    (tmp / "all.txt").write_text(f"# format: v1\n# all — 8 configs, generated now\n\n" + "\n".join(good + bad) + "\n", encoding="utf-8")
    (tmp / "all-base64.txt").write_text("old")
    (tmp / "feed.json").write_text(json.dumps({"v": 1, "top": [{"u": u, "k": V.key_of(u), "s": 1} for u in good + bad], "dead": ["5.22.0.9:80", "9.9.9.7:80"]}, indent=1))
    (tmp / "field.json").write_text(json.dumps({"keys": {"5.22.0.1:443": {"u": bad[0]}, "9.9.9.9:443": {"ok": 1}}}))
    (tmp / "history.json").write_text(json.dumps({"updatedAt": "x", "servers": {"hidden.com:443": {"n": 1}, "abroad.com:443": {"n": 2}}}))
    (tmp / "owners.tsv").write_text("5.22.0.1:443\t3\n9.9.9.9:443\t4\n")
    (tmp / "README.md").write_text("top\n" + "\n".join(good + bad) + "\nend\n")
    return [tmp / n for n in ("all.txt", "feed.json", "field.json", "history.json", "owners.tsv", "README.md")]
read = lambda n: (tmp / n).read_text(encoding="utf-8")

G.clean(files())
assert [l for l in read("all.txt").splitlines() if "://" in l] == good and "— 3 configs" in read("all.txt")
assert base64.b64decode(read("all-base64.txt")).decode().split("\n") == good
f = json.loads(read("feed.json")); assert [e["u"] for e in f["top"]] == good and f["dead"] == ["9.9.9.7:80"]
assert list(json.loads(read("field.json"))["keys"]) == ["9.9.9.9:443"] and list(json.loads(read("history.json"))["servers"]) == ["abroad.com:443"]
assert read("owners.tsv") == "9.9.9.9:443\t4\n" and read("README.md") == "top\n" + "\n".join(good) + "\nend\n"
everything = "".join(p.read_text(encoding="utf-8") for p in tmp.iterdir())
assert "5.22.0." not in everything and "hidden.com" not in everything

# approval asks only whose server it is: cleared without a pass, by name too when nothing resolves; private ones never
row = lambda u, at, st="ok": json.dumps({"u": u, "st": st, "yt": "204" if st == "ok" else "", "at": at}) + "\n"
(tmp / "private.txt").write_text("\ufeffmine.com\n5.22.0.66\nunseen.com\n"); G.PRIVATE = tmp / "private.txt"
(tmp / "values.txt").write_text("FAKE-id-0000-1111\nFakeKey_abc123\n"); G.VALUES = tmp / "values.txt"
own = L("mine.com", "99999999-8888-7777-6666-555555555555"); twin = L("5.22.0.44", "99999999-8888-7777-6666-555555555555"); same = L("9.9.9.50", "0")
fs = files(); (tmp / "all.txt").write_text("\n".join([*good, *bad, own, twin, same, L("5.22.0.66", "0"), L("mute.com"), L("5.22.0.50", "1"), L("alias.com", "2"),
    L("5.22.0.44", "3").replace(":443", ":8443"), ss("@mine.com:8388"), "ss://" + b64("aes-256-gcm:SuperSecretPassw0rd@5.22.0.70:8388")]) + "\n")
(tmp / "owners.tsv").write_text("5.22.0.66:80\t1\n5.22.0.77:80\t1\n")
G.published = lambda: fs
(tmp / "pool.txt").write_text(L("5.22.0.30") + "\n" + L("nobody-knows.com") + "\n" + L("9.9.9.3") + "\n")
res = tmp / "res.jsonl"
res.write_text(row(bad[1], 100) + row(bad[0], 50) + row(own, 99) + row(twin, 99) + row(L("5.22.0.5"), 70, "closed") + row(good[0], 20))
G.approve([tmp / "pool.txt"], [res])
# unseen.com is in no link: known by its address only. A twin's address on another port is private too. ss in its other shape as well.
yes = ("5.22.0.1", "hidden.com", "5.22.0.7", "5.22.0.2", "x.ir", "gone.com", "mute.com", "5.22.0.30")
assert G.approved() == {G.sha(k) for k in [f"{h}:443" for h in yes]}, len(G.approved())
passed = json.loads(read("approved.json"))["passed"]
assert passed == {G.sha(k + ":443"): at for k, at in (("hidden.com", 100), ("5.22.0.7", 100), ("5.22.0.1", 50), ("9.9.9.9", 20))}
assert "5.22" not in read("approved.json") and "mine" not in read("approved.json")

# again in the same process, with a new alias of the private address: it is asked, and not cleared. No time left: not cleared either.
(tmp / "all.txt").write_text("\n".join([L("5.22.0.1"), L("alias2.com", "4")]) + "\n"); DNS["alias2.com"] = ["5.22.0.50"]
G.approve(); assert "alias2.com" in asked and G.approved() >= {G.sha("5.22.0.1:443")} and G.sha("alias2.com:443") not in G.approved()
(tmp / "all.txt").write_text("\n".join([L("5.22.0.1"), L("late.com", "4")]) + "\n")
G.approve(seconds=-1); assert G.sha("late.com:443") not in G.approved() and G.sha("5.22.0.1:443") in G.approved()
# open proxies follow the same rule, and a README line that only names a scheme stays
G.PROXIES = tmp / "proxies"; G.PROXIES.mkdir(); px = G.PROXIES / "all.txt"
px.write_text("# Format: scheme://host:port\nhttp://5.22.0.50:80 | IR | 9\nsocks5://5.22.0.61:1080 | IR | 9\nhttp://9.9.9.9:80 | DE | 9\n")
(tmp / "README.md").write_text("works with `vless://`, `ss://`\n" + L("5.22.0.50") + "\n")
G.clean([px, tmp / "README.md"], own=True)
assert px.read_text().split("\n") == ["# Format: scheme://host:port", "http://9.9.9.9:80 | DE | 9", ""] and read("README.md") == "works with `vless://`, `ss://`\n"
# a record without a link is compared by address
(tmp / "owners.tsv").write_text("5.22.0.50:80\t1\n9.9.9.50:9\t1\n9.9.9.9:80\t1\n"); G.clean([tmp / "owners.tsv"], own=True); assert read("owners.tsv") == "9.9.9.9:80\t1\n"
# the second list holds ids, keys and passwords: found in the open, in a parameter, percent-written and inside base64
hid = [L("7.7.7.1", "fake-ID-0000-1111"), L("7.7.7.2").replace("sni=", "pbk=FakeKey_abc123&sni="), "trojan://Fake%4Bey_abc123@7.7.7.3:443#t", vm("7.7.7.4"),
       "vmess://" + b64(json.dumps({"add": "7.7.7.5", "port": "443", "id": "FAKE-id-0000-1111"})), "ss://" + b64("aes-256-gcm:FakeKey_abc123") + "@7.7.7.6:8388", "ss://" + b64("aes-256-gcm:FakeKey_abc123@7.7.7.7:8388")]
f = G.owners_filter(hid); assert [f(u) for u in hid] == [True, True, True, False, True, True, True] and f.key("7.7.7.1:9") and not f.key("7.7.7.4:443")
assert f(L("mine.com", "0"))                                    # and the first list still counts
for p in (G.PRIVATE, G.VALUES):                                 # half of the knowledge is none
    old = p.read_text(); p.write_text("\n")
    for call in (lambda: G.owners_filter([]), lambda: G.approve([], [res]), lambda: G.for_mirror({"top": [], "dead": []}), lambda: G.clean([tmp / "owners.tsv"], own=True)):
        try: call(); raise SystemExit("went on with an empty list")
        except RuntimeError: pass
    p.write_text(old)
# an address of Cloudflare is everybody's
assert not G.owners_filter([L("www.mine.com", "7" * 36)])(L("104.16.0.1", "8" * 36)) and G.owners_filter([])(L("www.mine.com", "7"))
(tmp / "approved.json").write_text(json.dumps({"keys": [G.sha("hidden.com:443"), G.sha("5.22.0.1:443")], "passed": {G.sha("hidden.com:443"): 100, G.sha("5.22.0.1:443"): 50}}))

# the newest pass leads and takes the best score; without a pass the order stays
top = [{"k": k, "s": s} for k, s in (("a:1", 9), ("5.22.0.1:443", 8), ("b:1", 7), ("hidden.com:443", 6))]
assert [(e["k"], e["s"]) for e in G.order(top)] == [("hidden.com:443", 9), ("5.22.0.1:443", 8), ("a:1", 7), ("b:1", 6)]
assert G.order(top, {}) == top

# an approved server is published; a private one is not, even when it sits abroad or only shares the id
fs = files(); (tmp / "all.txt").write_text("\n".join([bad[0], own, same, twin, good[0]]) + "\n")
G.clean(fs); assert own in read("all.txt") and twin not in read("all.txt")        # committed: only the public rule, no trace of who is private
G.clean(fs, own=True)
assert read("all.txt").split() == [bad[0], good[0]], read("all.txt")

# no private list, no approval; a dead resolver, no publishing
G.PRIVATE = tmp / "none.txt"
try: G.approve([], [res]); raise SystemExit("approved without the private list")
except FileNotFoundError: pass
G.SAVED.clear(); G.ask = lambda h: None
try: G.iranian({f"n{i}.com:1" for i in range(50)}); raise SystemExit("trusted a dead resolver")
except RuntimeError: pass
print("PASS guard")
