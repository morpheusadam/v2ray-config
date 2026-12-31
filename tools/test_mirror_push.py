"""mirror_push.py while GitHub is cut: working servers first, fresh stamp, nothing sent when nothing opens."""
import contextlib, sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import mirror_push as M

DOC = {"v": 1, "updatedAt": "2026-12-31T10:00:00Z", "top": [{"k": k, "u": f"vless://{k}"} for k in "abc"]}
M.newest = lambda n: DOC
M.F.tunnel = lambda uri: contextlib.nullcontext("127.0.0.1:1")

M.F.test = lambda uri, t: ("OK" if uri.endswith("c") else "FAIL", 1, "")
M.fetch = lambda n, proxy=None: None
out = M.cut_run()
assert [e["k"] for e in out["national"]["top"]] == ["c", "a", "b"]
assert M.when(out["national"]) > M.when(DOC)

fresh = {**DOC, "top": [{"k": "d", "u": "vless://d"}, {"k": "c", "u": "vless://c"}]}
M.fetch = lambda n, proxy=None: fresh if n == "national" else None
out = M.cut_run()
assert [e["k"] for e in out["national"]["top"]] == ["c", "d"] and len(out["feed"]["top"]) == 3

M.F.test = lambda uri, t: ("FAIL", 1, "")
assert M.cut_run() == {}
assert M.when({}) == 0 and M.when({"updatedAt": "x", "top": [1]}) == 0
print("ok")
