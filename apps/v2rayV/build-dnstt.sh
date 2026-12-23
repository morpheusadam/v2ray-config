#!/bin/sh
# Rebuilds the bundled dnstt-client for Android arm64 (standalone Go executable, no cgo, no second gomobile AAR).
# usage: build-dnstt.sh <dnstt source dir containing dnstt-client/>
set -e
SRC="${1:?dnstt source dir}"
OUT="$(cd "$(dirname "$0")" && pwd)/V2rayNG/app/src/main/jniLibs/arm64-v8a"
mkdir -p "$OUT"
cd "$SRC/dnstt-client"
GOOS=android GOARCH=arm64 CGO_ENABLED=0 go build -trimpath -ldflags "-s -w -buildid=" -o "$OUT/libdnstt.so" .
