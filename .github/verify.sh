#!/usr/bin/env bash
# Real-traffic check of the harvested configs (see verify.py). Runs inside GitHub Actions.
# Never fails the job: a broken check must not block the harvest from being committed.
set -uo pipefail

KNIFE_VERSION="v11.6.0"
KNIFE_SHA256="6bc5050868db3df6bb11235264de24691236c6b862f1c83f3e4a698864bb2975"
BUDGET="${VERIFY_BUDGET:-5000}"
WORK=".cache/verify"
mkdir -p "$WORK/bin"

if [ ! -x "$WORK/bin/xray-knife" ]; then
  url="https://github.com/lilendian0x00/xray-knife/releases/download/${KNIFE_VERSION}/Xray-knife-linux-64.zip"
  curl -fsSL --retry 3 -o "$WORK/knife.zip" "$url" || { echo "::warning::xray-knife download failed"; exit 0; }
  echo "${KNIFE_SHA256}  $WORK/knife.zip" | sha256sum -c --quiet - \
    || { echo "::warning::xray-knife checksum mismatch, skipping verify"; exit 0; }
  unzip -o -q "$WORK/knife.zip" -d "$WORK/bin"
  bin=$(find "$WORK/bin" -maxdepth 2 -type f -iname 'xray-knife*' ! -name '*.zip' | head -1)
  [ -n "$bin" ] || { echo "::warning::no xray-knife binary in the zip"; exit 0; }
  [ "$bin" = "$WORK/bin/xray-knife" ] || mv "$bin" "$WORK/bin/xray-knife"
  chmod +x "$WORK/bin/xray-knife"
fi

python verify.py select --budget "$BUDGET" || exit 0

rm -f "$WORK/results.jsonl" "$WORK/results.jsonl.partial"
# SIGINT (not TERM) lets xray-knife cancel cleanly and still write what it tested.
timeout -s INT --kill-after=60 2700 "$WORK/bin/xray-knife" http \
  -f "$WORK/cand.txt" \
  -t 160 -z auto \
  --test-urls "https://www.gstatic.com/generate_204,https://www.youtube.com/generate_204,https://www.wikipedia.org/,https://www.bbc.com/" \
  --url-success-threshold 0.5 \
  -d 6000 --timeout 8000 \
  --prescan --prescan-timeout 2500 --prescan-workers 512 \
  --carry --carry-amount 512 --carry-timeout 9000 \
  --dedup-semantic=false --diagnose=false --rip=true \
  -x jsonl -o "$WORK/results.jsonl" > "$WORK/knife.log" 2>&1
rc=$?
if [ ! -s "$WORK/results.jsonl" ] && [ -s "$WORK/results.jsonl.partial" ]; then
  mv "$WORK/results.jsonl.partial" "$WORK/results.jsonl"
fi
echo "xray-knife exit $rc ; $(wc -l < "$WORK/results.jsonl" 2>/dev/null || echo 0) results"
tail -n 5 "$WORK/knife.log" || true

[ -s "$WORK/results.jsonl" ] || { echo "::warning::xray-knife produced no results"; exit 0; }
python verify.py apply --results "$WORK/results.jsonl" || echo "::warning::verify apply skipped"
exit 0
