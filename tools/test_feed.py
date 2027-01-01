"""Offline synthetic test of the feed builder (no xray-knife, no network).
Run: python3 tools/test_feed.py   (from the repo root or anywhere)"""
import json, random, sys, tempfile, pathlib
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import verify as V

random.seed(7)
ok = True
def check(name, cond):
    global ok
    print(("PASS " if cond else "FAIL ") + name)
    ok &= bool(cond)

uri_of, hist, verdicts = {}, {}, {}
def add(i, uri, host, d, sp):
    key = f"{host}:443"
    uri_of[key] = uri
    hist[key] = {"d": d, "sp": sp, "ok": 8, "n": 10, "st": 3, "lastOk": "2026-12-24T00:00:00Z"}
    verdicts[key] = "o"
for i in range(60):   # strong plain-tls direct IPs
    add(i, f"vless://u@10.{i}.1.1:443?security=tls&type=tcp&sni=h{i}.ex.com#x", f"45.{i}.{i}.9", 300 + i, 2000)
for i in range(15):   # more families so the top-10 family cap is satisfiable
    add(i, f"trojan://p@10.{i}.2.2:443?security=tls&type=tcp&sni=t{i}.ex.com#x", f"46.{i}.{i}.9", 400 + i, 1800)
    add(i, f"hy2://p@10.{i}.3.3:443?sni=y{i}.ex.com#x", f"47.{i}.{i}.9", 400 + i, 1800)
    add(i, f"vless://u@10.{i}.4.4:443?security=none&type=tcp#x", f"48.{i}.{i}.9", 400 + i, 1800)
for i in range(6):    # cdn: cloudflare IPs, weaker raw numbers
    add(i, f"vless://u@104.16.{i}.5:443?security=tls&type=ws&sni=c{i}.ex.com#x", f"104.16.{i}.5", 900, 300)
for i in range(6):    # reality, weaker raw numbers
    add(i, f"vless://u@77.{i}.{i}.7:443?security=reality&type=tcp&sni=r{i}.ex.com#x", f"77.{i}.{i}.7", 900, 300)
pool = [k for k in verdicts]
info = {k: V.proto_of(uri_of[k]) for k in pool}
reach = {k: V.reach_of(V.split_key(k)[0], V.sni_of(uri_of[k]), *info[k]) for k in pool}
tags = {k: reach[k][1] for k in pool}
check("reach bounded 0.85..1.15", all(0.85 <= r[0] <= 1.15 for r in reach.values()))
check("tags present", {"cdn", "reality", "other"} <= set(tags.values()))
tmp = pathlib.Path(tempfile.mkdtemp())
(tmp / "c.json").write_text(json.dumps({"v": 1, "keys": {
    pool[0]: {"ok": 100, "fail": 0, "isps": 3}, pool[1]: {"ok": 0, "fail": 100, "isps": 3},
    pool[2]: {"ok": 3, "fail": 0, "isps": 1}, pool[3]: {"ok": "x"}}}))
crowd = V.load_crowd(tmp / "c.json")
f0, f1, f2, f3 = (V.crowd_factor(pool[i], crowd) for i in range(4))
check("crowd max <=1.2 and >1", 1.0 < f0 <= 1.2)
check("crowd min >=0.8 and <1", 0.8 <= f1 < 1.0)
check("below quorum ignored", f2 == 1.0)
check("malformed entry ignored", f3 == 1.0 and V.crowd_factor("nokey:1", crowd) == 1.0)
(tmp / "bad.json").write_text("{nope")
check("missing/malformed crowd file ok", V.load_crowd(tmp / "missing.json") == {} and V.load_crowd(tmp / "bad.json") == {})
sc = {k: round(V.feed_score(hist[k]) * V.iran_fit(*info[k]) * reach[k][0], 1) for k in pool}
pool.sort(key=lambda k: -sc[k])
top = V.select_top(pool, sc, info, uri_of, tags)
t10 = top[:10]
check("top10 has >=2 cdn", sum(tags[k] == "cdn" for k in t10) >= 2)
check("top10 has >=2 reality", sum(tags[k] == "reality" for k in t10) >= 2)
check("size <= FEED_MAX", len(top) <= V.FEED_MAX)
check("family cap top10", max(__import__("collections").Counter(V.family_of(*info[k]) for k in t10).values()) <= V.FEED_FAMILY_TOP10)
check("family cap overall", max(__import__("collections").Counter(V.family_of(*info[k]) for k in top).values()) <= V.FEED_FAMILY_MAX)
# quota absent candidates: no crash
sub = [k for k in pool if tags[k] == "other"]
check("no quota candidates ok", len(V.select_top(sub, sc, info, uri_of, tags)) > 0)
_fl = {"a": {"ok": 1, "fail": 0}, "b": {"ok": 0, "fail": 1}}
check("field: worked > untested > failed", V.field_factor("a", _fl) > V.field_factor("c", _fl) > V.field_factor("b", _fl) == 0)
_r = lambda ok, fail, d=900, sp=900: V.field_rank({"ok": ok, "fail": fail, "d": d, "sp": sp})
check("field: 3 of 3 > 1 of 3, proven twice > once, fast > slow", _r(3, 0) > _r(1, 2) and _r(6, 0) > _r(3, 0) and _r(3, 0) > _r(3, 0, 4200, 40))
_u = [k for k in pool][:6]
_ir = V.iran_first([{"u": uri_of[k], "k": k, "s": 150.0, "ir": True} for k in _u[:5]],
                   {_u[5]: {"ok": 3, "fail": 0, "d": 900, "sp": 900, "u": uri_of[_u[5]]}, _u[0]: {"ok": 0, "fail": 2}}, "x")
check("iran_first: proven on top even when GitHub did not list it, failed one gone, rest kept below",
      [e["k"] for e in _ir] == [_u[5]] + _u[1:5] and _ir[0]["ir"] and "ir" not in _ir[1] and _ir[0]["s"] > _ir[1]["s"])
check("field: no fresh run changes nothing", V.field_factor("c", {}) == 1.0)

# schema: write a feed to temp and compare keys with the v1 field set
V.FEED_PATH = tmp / "feed.json"
V.write_bundle = lambda *a, **k: None
V.CROWD_PATH = tmp / "none.json"
import datetime as dt
n = V.write_feed(verdicts, hist, uri_of, dt.datetime.now(dt.timezone.utc), "2026-12-24T00:00:00Z", set())
fj = json.loads(V.FEED_PATH.read_text())
need = {"u", "k", "s", "d", "sp", "ok", "n", "st", "lastOk", "p", "net", "sec", "tier"}
check("feed v1 + top-level keys", fj["v"] == 1 and {"top", "families", "dead", "updatedAt"} <= set(fj))
check("entries keep all v1 fields", all(need <= set(e) for e in fj["top"]))
check("extra fields cdn/tierTag", all(isinstance(e["cdn"], bool) and e["tierTag"] in ("cdn", "reality", "other") for e in fj["top"]))
print("cdn/reality top10:", sum(e["tierTag"] == "cdn" for e in fj["top"][:10]), sum(e["tierTag"] == "reality" for e in fj["top"][:10]),
      "top60:", sum(e["tierTag"] == "cdn" for e in fj["top"]), sum(e["tierTag"] == "reality" for e in fj["top"]))
print("ALL PASS" if ok else "SOME FAILED")
sys.exit(0 if ok else 1)
