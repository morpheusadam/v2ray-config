"""Offline test of the national pool. Run: python3 tools/test_national.py"""
import pathlib, sys
from datetime import timedelta
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import national as N, verify as V

rg = N.parse_ranges("98.97.0.0/16,US\n# x\n9.170.0.0/16\n2605::/32,US\n")
assert len(rg) == 2
assert N.in_ranges("98.97.3.4", rg) and N.in_ranges("9.170.255.255", rg)
assert not N.in_ranges("98.98.0.0", rg) and not N.in_ranges("8.8.8.8", rg) and not N.in_ranges("a.com", rg)
assert len(N.parse_ranges(N.RANGES_KT.read_text())) > 50

t = V.now()
ago = lambda d: V.iso(t - timedelta(days=d))
old = {"a:1": {"u": "vless://a", "first": ago(90), "n": 5, "ok": 3, "lastOk": ago(30)},
       "b:1": {"u": "vless://b", "first": ago(90), "n": 5, "ok": 1, "lastOk": ago(61)},
       "c:1": {"u": "vless://c", "first": ago(8), "n": 5, "ok": 0}}
new = N.update_archive(old, {"a:1": "vless://a", "d:1": "vless://d", "e:1": "vless://e"}, {"a:1": "d", "d:1": "o", "e:1": "d"}, {"d:1": 5}, {"d:1": 9}, t)
assert set(new) == {"a:1", "d:1"} and new["d:1"]["ok"] == 1 and new["a:1"]["lastOk"] == ago(30)
# A runner with no network must not age anything out or count a failure.
dead = N.update_archive(old, {"a:1": "vless://a"}, {"a:1": "d"}, {}, {}, t)
assert set(dead) == set(old) and dead["a:1"]["n"] == 5

feed = [{"u": "x", "k": "x:1", "s": 90, "tierTag": "cdn"}, {"u": "y", "k": "y:1", "s": 50, "tierTag": "cdn", "ir": True},
        {"u": "a", "k": "a:1", "s": 1, "tierTag": "reality"}, {"u": "z", "k": "z:1", "s": 1, "tierTag": "other"}]
top = N.build_top(new, feed, t)
assert [e["k"] for e in top] == ["d:1", "a:1", "y:1", "x:1"], top
assert [e["s"] for e in top] == sorted((e["s"] for e in top), reverse=True)

ir = N.parse_iran("ripencc|IR|ipv4|5.22.0.0|768|2012|allocated|x\nripencc|DE|ipv4|5.23.0.0|256|2012|allocated|x\n")
assert N.in_ranges("5.22.2.255", ir) and not N.in_ranges("5.22.3.0", ir) and not N.in_ranges("5.23.0.1", ir)
assert N.tag_of("iran", "1.1.1.1", "DE", rg) == "relay"
assert N.tag_of("iran", "5.22.0.1", "IR", rg) is None and N.tag_of("iran", "", "", rg) is None
assert N.tag_of("label", "98.97.1.1", "US", rg) == "starlink" and N.tag_of("label", "1.1.1.1", "US", rg) is None
assert N.STAR_LABEL.search(N.label_of("vless://x@h:1#%D8%A7%D8%B3%D8%AA%D8%A7%D8%B1%D9%84%DB%8C%D9%86%DA%A9"))
mixed = {"s:1": {"u": "s", "lastOk": ago(0), "ok": 9, "tag": "starlink"}, "r:1": {"u": "r", "lastOk": ago(1), "ok": 1, "tag": "relay"}}
assert [e["tierTag"] for e in N.build_top(mixed, [], t)] == ["relay", "starlink"]
two = {k: {"u": k, "lastOk": ago(d), "ok": 1, "tag": "relay"} for k, d in (("new:1", 0), ("ir:1", 2))}
assert [e["k"] for e in N.build_top(two, [], t, {"ir:1": {"ok": 1, "fail": 0}, "new:1": {"ok": 0, "fail": 1}})] == ["ir:1", "new:1"]
# A Reality server that opened from Iran is published though the feed has no room for it; one that failed there is not.
R = "vless://id@%s:443?security=reality&sni=www.apple.com&pbk=x&type=tcp"
fld = {"9.9.9.1:443": {"ok": 2, "fail": 0, "u": R % "9.9.9.1"}, "9.9.9.2:443": {"ok": 0, "fail": 1, "u": R % "9.9.9.2"}}
got = N.build_top({}, [{"u": "w", "k": "9.9.9.2:443", "s": 99, "tierTag": "reality"}, {"u": "q", "k": "q:1", "s": 99, "tierTag": "reality"}], t, fld)
assert [(e["k"], e.get("ir")) for e in got] == [("9.9.9.1:443", True), ("q:1", None)], got
keep, N.resolve = N.resolve, lambda h: ["5.22.0.9"]
pinned = N.pin({"u": "vless://i@Menu.x.ir:69?security=reality&sni=aparat.com&type=xhttp#a@Menu.x.ir:69", "k": "menu.x.ir:69"})
assert pinned == {"u": "vless://i@5.22.0.9:69?security=reality&sni=aparat.com&type=xhttp#a@Menu.x.ir:69", "k": "5.22.0.9:69"}, pinned
for u in ("vless://i@a.ir:1?security=tls&type=ws", "vless://i@a.ir:1?security=tls&type=ws&sni=a.ir"):
    assert N.pin({"u": u, "k": "a.ir:1"})["u"] == u
N.resolve = keep
import socket
srv = socket.create_server(("127.0.0.1", 0)); p = srv.getsockname()[1]
assert N.port_open(f"127.0.0.1:{p}", "vless://x"); srv.close()
assert not N.port_open(f"127.0.0.1:{p}", "vless://x") and N.port_open(f"127.0.0.1:{p}", "hysteria2://x")
print("PASS national")
