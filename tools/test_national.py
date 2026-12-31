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
new = N.update_archive(old, {"a:1": "vless://a", "d:1": "vless://d"}, {"a:1": "d", "d:1": "o"}, {"d:1": 5}, {"d:1": 9}, t)
assert set(new) == {"a:1", "d:1"} and new["d:1"]["ok"] == 1 and new["a:1"]["lastOk"] == ago(30)
# A runner with no network must not age anything out or count a failure.
dead = N.update_archive(old, {"a:1": "vless://a"}, {"a:1": "d"}, {}, {}, t)
assert set(dead) == set(old) and dead["a:1"]["n"] == 5

feed = [{"u": "x", "k": "x:1", "s": 90, "tierTag": "cdn"}, {"u": "y", "k": "y:1", "s": 50, "tierTag": "cdn", "ir": True},
        {"u": "a", "k": "a:1", "s": 1, "tierTag": "reality"}, {"u": "z", "k": "z:1", "s": 1, "tierTag": "other"}]
top = N.build_top(new, feed, t)
assert [e["k"] for e in top] == ["d:1", "a:1", "y:1", "x:1"], top
assert [e["s"] for e in top] == sorted((e["s"] for e in top), reverse=True)
print("PASS national")
