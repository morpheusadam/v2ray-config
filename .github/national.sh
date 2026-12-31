#!/usr/bin/env bash
# National-internet pool (see national.py). Runs after verify.sh, which installs xray-knife.
# Never fails the job: a broken check must not block the rest from being committed.
set -uo pipefail
WORK=".cache/verify"
[ -x "$WORK/bin/xray-knife" ] || { echo "::warning::no xray-knife, national pool skipped"; exit 0; }
timeout 900 python national.py select || { echo "::warning::national select failed"; exit 0; }
rm -f "$WORK/national.jsonl" "$WORK/national.jsonl.partial"
if [ -s "$WORK/national.txt" ]; then
  timeout -s INT --kill-after=60 600 "$WORK/bin/xray-knife" http \
    -f "$WORK/national.txt" -t 100 -z auto \
    --test-urls "https://www.gstatic.com/generate_204,https://www.youtube.com/generate_204,https://www.wikipedia.org/,https://www.bbc.com/" \
    --url-success-threshold 0.5 -d 6000 --timeout 8000 \
    --carry --carry-amount 512 --carry-timeout 9000 \
    --dedup-semantic=false --diagnose=false --rip=true \
    -x jsonl -o "$WORK/national.jsonl" > "$WORK/national.log" 2>&1
  [ -s "$WORK/national.jsonl" ] || mv "$WORK/national.jsonl.partial" "$WORK/national.jsonl" 2>/dev/null
fi
touch "$WORK/national.jsonl"
python national.py apply --results "$WORK/national.jsonl" || echo "::warning::national apply skipped"
exit 0
