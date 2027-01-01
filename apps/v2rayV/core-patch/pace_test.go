package internet

import (
	"context"
	"testing"
	"time"

	"github.com/xtls/xray-core/common/session"
)

func TestPaceSlots(t *testing.T) {
	p := &pacer{}
	now := time.Now()
	if p.slot(now) != 0 {
		t.Fatal("no limit must not wait")
	}
	p.gap = 100 * time.Millisecond
	var last time.Duration
	for i := 0; i < paceBurst+10; i++ {
		last = p.slot(now)
		if i < paceBurst && last > 0 {
			t.Fatal("burst must not wait", i, last)
		}
	}
	if last != time.Second {
		t.Fatal("10 past the burst at 10/s must wait 1 s, got ", last)
	}
	if w := p.slot(now.Add(time.Minute)); w > 0 {
		t.Fatal("an idle pacer must not wait", w)
	}
}

func TestPaceSparesTheUser(t *testing.T) {
	SetDialRate(1)
	defer SetDialRate(0)
	for i := 0; i < paceBurst+2; i++ {
		dials.slot(time.Now())
	}
	from := func(tag string) context.Context {
		return session.ContextWithInbound(context.Background(), &session.Inbound{Tag: tag})
	}
	if DialsBusy(from("tun")) || DialsBusy(from("socks-speedtest")) {
		t.Fatal("the user and the last check must never wait")
	}
	if !DialsBusy(context.Background()) {
		t.Fatal("probes must wait")
	}
}
