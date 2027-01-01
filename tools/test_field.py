import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import field as F

h = 3600
old = {"good": {"ok": 4, "fail": 2, "at": 0, "u": "x"}, "dead": {"ok": 0, "fail": 2, "at": 0}, "gone": {"ok": 0.06, "fail": 9, "at": 0}}
now = F.fade(old, F.HALF_LIFE_H * h)
assert now["good"]["ok"] == 2 and now["good"]["fail"] == 1
assert now["dead"]["fail"] == 1 and "gone" not in now
assert "dead" not in F.fade(old, 3 * F.HALF_LIFE_H * h) and "good" in F.fade(old, 6 * F.HALF_LIFE_H * h)
assert [u for _, u in F.candidates(1, {"k": {"ok": 1, "u": "trojan://a@1.2.3.4:443"}}, False)] == ["trojan://a@1.2.3.4:443"]
print("PASS field")
