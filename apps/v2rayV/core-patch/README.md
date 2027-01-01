# Core patch: hedged first flight and paced dials and paced dials

`libv2ray.aar` in this app is AndroidLibXrayLite built on Xray-core v26.12.31 with two changes.

**Hedge.** A new
connection through a server that has not answered yet is tried a second time after a short wait, and the
first answer wins. On lines that drop some connections silently this saves the long wait for a timeout.

**Pace.** `SetDialRate(n)` lets the probes of a search open at most `n` new connections a second. Small home
modems drop every new connection of the phone when it opens many more than that. The user's own traffic never waits.

**Pace.** `SetDialRate(n)` lets the probes of a search open at most `n` new connections a second. Small home
modems drop every new connection of the phone when it opens many more than that. The user's own traffic never waits.

Build: put `hedge.go` and `hedge_test.go` in `Xray-core/app/proxyman/outbound/`, `pace.go` and `pace_test.go` in
`Xray-core/transport/internet/`, apply `handler.patch` and `dialer.patch` there and `libv2ray.patch` in AndroidLibXrayLite, run `aar.sh`
(adjust its paths). The geo files of the release must be inside the AAR; without `geoip-only-cn-private.dat`
the live config does not start.
