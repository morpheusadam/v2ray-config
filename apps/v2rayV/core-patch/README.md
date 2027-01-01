# Core patch: hedged first flight

`libv2ray.aar` in this app is AndroidLibXrayLite built on Xray-core v26.12.31 with one change: a new
connection through a server that has not answered yet is tried a second time after a short wait, and the
first answer wins. On lines that drop some connections silently this saves the long wait for a timeout.

Build: put `hedge.go` and `hedge_test.go` in `Xray-core/app/proxyman/outbound/`, apply `handler.patch`, run `aar.sh`
(adjust its paths). The geo files of the release must be inside the AAR; without `geoip-only-cn-private.dat`
the live config does not start.
