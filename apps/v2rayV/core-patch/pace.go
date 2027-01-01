package internet

import (
	"context"
	"sync"
	"time"

	"github.com/xtls/xray-core/common/net"
	"github.com/xtls/xray-core/common/session"
)

// Small home modems drop every new connection of a phone for some seconds once it opens more than about 20 a
// second, good ones included. While a search runs the app sets a rate, and its probes wait for their turn.
// The user's own traffic never waits.
type pacer struct {
	sync.Mutex
	gap  time.Duration
	next time.Time
}

const paceBurst = 6

var dials pacer

// SetDialRate limits new outbound TCP connections to perSecond; 0 lifts the limit.
func SetDialRate(perSecond int) {
	dials.Lock()
	defer dials.Unlock()
	dials.gap = 0
	if perSecond > 0 {
		dials.gap = time.Second / time.Duration(perSecond)
	}
}

// slot books the next turn and returns how long to wait for it.
func (p *pacer) slot(now time.Time) time.Duration {
	p.Lock()
	defer p.Unlock()
	if p.gap == 0 {
		return 0
	}
	if floor := now.Add(-paceBurst * p.gap); p.next.Before(floor) {
		p.next = floor
	}
	p.next = p.next.Add(p.gap)
	return p.next.Sub(now)
}

// inbound tells where a connection comes from: the user (live tunnel), the last check before a server goes live
// ("socks-speedtest"), or a plain probe ("").
func inbound(ctx context.Context) string {
	if in := session.InboundFromContext(ctx); in != nil {
		return in.Tag
	}
	return ""
}

// DialsBusy reports whether a dial would have to wait now; optional ones are better skipped then.
func DialsBusy(ctx context.Context) bool {
	if inbound(ctx) != "" {
		return false
	}
	dials.Lock()
	defer dials.Unlock()
	return dials.gap > 0 && dials.next.After(time.Now())
}

func paceDial(ctx context.Context, dest net.Destination) error {
	if dest.Network != net.Network_TCP || dest.Address.Family().IsIP() && dest.Address.IP().IsLoopback() {
		return nil
	}
	from := inbound(ctx)
	if from == "socks" || from == "http" || from == "tun" {
		return nil
	}
	wait := dials.slot(time.Now())
	if wait <= 0 || from != "" { // the last check goes first: it takes its turn and the probes wait for it
		return nil
	}
	t := time.NewTimer(wait)
	defer t.Stop()
	select {
	case <-t.C:
		return nil
	case <-ctx.Done():
		return ctx.Err()
	}
}
