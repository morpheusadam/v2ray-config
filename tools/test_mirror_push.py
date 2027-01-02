"""mirror_push.py while GitHub is cut: working servers first, fresh stamp, nothing sent when nothing opens."""
import contextlib, sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import mirror_push as M

DOC = {"v": 1, "updatedAt": "2026-12-31T10:00:00Z", "top": [{"k": k, "u": f"vless://{k}"} for k in "abc"]}
M.newest = lambda n: DOC
M.F.tunnel = lambda uri: contextlib.nullcontext("127.0.0.1:1")

M.F.test = lambda uri, t: (2, 1, 900, 80.0) if uri.endswith("c") else None if uri.endswith("a") else (0, 2, 0, 0.0)     # as field.test answers
M.fetch = lambda n, proxy=None: None
out = M.cut_run()
assert [e["k"] for e in out["national"]["top"]] == ["c", "a", "b"]
assert M.when(out["national"]) > M.when(DOC)

fresh = {**DOC, "top": [{"k": "d", "u": "vless://d"}, {"k": "c", "u": "vless://c"}]}
M.fetch = lambda n, proxy=None: fresh if n == "national" else None
out = M.cut_run()
assert [e["k"] for e in out["national"]["top"]] == ["c", "d"] and len(out["feed"]["top"]) == 3

M.F.test = lambda uri, t: (0, 2, 0, 0.0)
assert M.cut_run() == {}
assert M.when({}) == 0 and M.when({"updatedAt": "x", "top": [1]}) == 0

# what goes to the mirror: nothing private, nothing Iranian without approval; a name that does not resolve in a cut stays
import json, os, subprocess, tempfile, time
tmp = Path(tempfile.mkdtemp()); G = M.guard
(tmp / "p.txt").write_text("mine.com"); G.PRIVATE = tmp / "p.txt"; (tmp / "v.txt").write_text("Fake-id-1"); G.VALUES = tmp / "v.txt"
G.DNS = tmp / "dns.json"; G.ask = lambda h: {"mine.com": ["9.9.9.50"], "in.com": ["2.144.0.5"]}.get(h)
e = lambda host, i: {"k": f"{host}:443", "u": f"vless://{i * 36}@{host}:443?security=tls"}
doc = {"top": [e("abroad.com", "a"), e("mine.com", "b"), e("9.9.9.50", "c"), e("9.9.9.1", "b"), e("2.144.0.1", "d"), e("2.144.0.2", "e"), e("in.com", "f"), e("x.ir", "g")],
       "dead": ["mine.com:443", "2.144.0.9:1", "9.9.9.2:1"]}
G.approved = lambda: {G.sha("2.144.0.2:443")}
out = G.for_mirror(doc)
assert [x["k"] for x in out["top"]] == ["abroad.com:443", "2.144.0.2:443"] and out["dead"] == ["9.9.9.2:1"], out

# age alarm
(tmp / "m.json").write_text(json.dumps({"url": "https://iran/", "key": "x"})); os.environ["V2RV_MIRROR"] = str(tmp / "m.json"); M.STATE = tmp
feed = json.dumps({"updatedAt": "2027-01-01T00:00:00Z", "top": [1]}).encode(); at = M.when(json.loads(feed))
M.curl = lambda *a: subprocess.CompletedProcess(a, 0, feed) if "iran" in a[-1] else subprocess.CompletedProcess(a, 28, b"")
told = []; M.tell = lambda text: told.append(text) or len(told) > 1        # the first message does not go out
assert M.age_check(at + 5 * 3600) == 0 and not (tmp / "ALERT").exists()
assert M.age_check(at + 7 * 3600) == 1 and not (tmp / "ALERT").exists()
assert M.age_check(at + 7 * 3600) == 1 and (tmp / "ALERT").read_text() == "iran 7 h"
assert M.age_check(at + 8 * 3600) == 1 and len(told) == 2        # once per event
assert M.age_check(at + 3600) == 0 and not (tmp / "ALERT").exists()
M.curl = lambda *a: subprocess.CompletedProcess(a, 22, b"") if "bineret" in a[-1] else subprocess.CompletedProcess(a, 0, feed)
assert M.age_check(at + 3600) == 1 and (tmp / "ALERT").read_text() == "bineret no feed"
# our own line is down for a moment: the last answer counts, so no false alarm, but a long silence is one
(tmp / "ALERT").unlink(); told.clear(); online, M.curl = M.curl, lambda *a: subprocess.CompletedProcess(a, 28, b"\x1f\x8b")
assert M.age_check(at + 3600) == 0 and not told
assert M.age_check(at + 7 * 3600) == 1 and len(told) == 1
M.curl = online

# main: after the own way the servers that passed here lead, without a test
(tmp / "r.jsonl").write_text(json.dumps({"u": e("9.9.9.1", "b")["u"], "st": "ok", "yt": "204", "at": 5}) + "\n"); os.environ["V2RV_RESULTS"] = str(tmp / "r.jsonl")
sent = {}; M.push = lambda n, d, m: sent.update({n: d}) or "ok"; M.fetch = lambda n, proxy=None: None; M.cut_run = lambda: 1 / 0
M.own_way = lambda: {"national": {"updatedAt": "2027-01-01T00:00:00Z", "top": [{**e("abroad.com", "a"), "s": 9}, {**e("9.9.9.1", "b"), "s": 3}]}}
assert M.main() == 0 and [(x["k"], x["s"]) for x in sent["national"]["top"]] == [("9.9.9.1:443", 9), ("abroad.com:443", 3)]
assert sent["national"]["updatedAt"] == "2027-01-01T00:00:01Z"        # newer than the copy the host pulls itself
print("ok")
