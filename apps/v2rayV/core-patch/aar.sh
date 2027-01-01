#!/usr/bin/env bash
# aar.sh: libv2ray.aar with the hedged first flight, all ABIs. Output: core/libv2ray.aar
set -e
C=~/server/projects/v2rayV-work/core; . $C/env.sh
export ANDROID_HOME=~/server/sdk/android ANDROID_NDK_HOME=~/server/sdk/android/ndk/27.1.12297006 GOBIN=$C/bin PATH=$C/bin:$PATH
cd $C/AndroidLibXrayLite
retry() { for i in $(seq 12); do "$@" && return; sleep 2; done; return 1; }
export JAVA_HOME=$HOME/server/sdk/jdk-21; PATH=$JAVA_HOME/bin:$PATH
grep -q 'replace github.com/xtls/xray-core' go.mod || echo "replace github.com/xtls/xray-core => ../Xray-core" >> go.mod
[ -x $C/bin/gomobile ] || retry go install golang.org/x/mobile/cmd/gomobile@latest golang.org/x/mobile/cmd/gobind@latest
retry go get golang.org/x/mobile/bind@latest
retry go mod tidy
retry go mod download
set -o pipefail
bind() { gomobile bind -v -target=${T:-android/arm64,android/arm,android/amd64,android/386} -androidapi 24 -trimpath -ldflags='-s -w -buildid= -checklinkname=0' -o $C/libv2ray.aar ./ 2>&1 | tail -15; }
retry bind
# geo files of the release we ship; without geoip-only-cn-private.dat the live config does not start
(cd $C/geo && mkdir -p assets && cp geo* assets/ && zip -q $C/libv2ray.aar assets/*; rm -rf assets)
ls -la $C/libv2ray.aar
