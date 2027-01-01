package outbound

import (
	"context"
	"io"
	"sync/atomic"
	"testing"
	"time"

	"github.com/xtls/xray-core/common/buf"
	"github.com/xtls/xray-core/common/net"
	"github.com/xtls/xray-core/common/pipe"
	"github.com/xtls/xray-core/common/session"
	"github.com/xtls/xray-core/transport/internet"
)

// silentProxy never answers its first [silent] streams, then echoes.
type silentProxy struct{ silent, calls atomic.Int32 }

func (*silentProxy) Name() string { return "vless" }
func (*silentProxy) Close() error { return nil }
func (p *silentProxy) Process(ctx context.Context, link *buf.Link, _ ...internet.Dialer) error {
	if p.calls.Add(1) <= p.silent.Load() {
		<-ctx.Done()
		return ctx.Err()
	}
	for {
		mb, err := link.Reader.ReadMultiBuffer()
		if err != nil {
			return nil
		}
		if err := link.Writer.WriteMultiBuffer(mb); err != nil {
			return err
		}
	}
}

func hedgeEcho(t *testing.T, silent int32, first []byte) (calls int32, took time.Duration) {
	t.Helper()
	p := &silentProxy{}
	p.silent.Store(silent)
	h := &Handler{Proxy: p}
	ctx, cancel := context.WithTimeout(context.Background(), 8*time.Second)
	defer cancel()
	ctx = session.ContextWithOutbound(ctx, &session.Outbound{Target: net.TCPDestination(net.DomainAddress("x.test"), 443)})
	upR, upW := pipe.New()
	downR, downW := pipe.New()
	upW.WriteMultiBuffer(buf.MergeBytes(nil, first))
	done := make(chan error, 1)
	began := time.Now()
	go func() { done <- h.process(ctx, &buf.Link{Reader: upR, Writer: downW}) }()
	read := func(want string) {
		got := ""
		for len(got) < len(want) {
			mb, err := downR.ReadMultiBufferTimeout(7 * time.Second)
			if err != nil {
				t.Fatal("no answer: ", err)
			}
			got += mb.String()
			buf.ReleaseMulti(mb)
		}
		if got != want {
			t.Fatalf("got %q want %q", got, want)
		}
	}
	read(string(first))
	took = time.Since(began)
	upW.WriteMultiBuffer(buf.MergeBytes(nil, []byte("later")))
	read("later")
	upW.Close()
	if err := <-done; err != nil && err != io.EOF {
		t.Fatal(err)
	}
	return p.calls.Load(), took
}

var hello = []byte("\x16\x03\x01\x00\x05\x01hello")

func TestHedge(t *testing.T) {
	if n, _ := hedgeEcho(t, 0, hello); n != 1 {
		t.Fatal("a healthy server got ", n, " streams")
	}
	if n, d := hedgeEcho(t, 2, hello); n != 3 || d > 2500*time.Millisecond {
		t.Fatal("tries ", n, " took ", d)
	}
	if n, _ := hedgeEcho(t, 0, []byte("GET / HTTP/1.1")); n != 1 {
		t.Fatal("plain stream repeated ", n)
	}
}

// tunReader ends like the phone's TUN connection: a nil buffer together with the error.
type tunReader struct{ buf.TimeoutReader }

func (r tunReader) ReadMultiBuffer() (buf.MultiBuffer, error) {
	return buf.MultiBuffer{nil}, io.EOF
}

func TestHedgeNilBuffer(t *testing.T) {
	h := &Handler{Proxy: &silentProxy{}}
	ctx := session.ContextWithOutbound(context.Background(), &session.Outbound{Target: net.TCPDestination(net.DomainAddress("x.test"), 443)})
	upR, upW := pipe.New()
	_, downW := pipe.New()
	upW.WriteMultiBuffer(buf.MergeBytes(nil, hello))
	if err := h.process(ctx, &buf.Link{Reader: tunReader{upR}, Writer: downW}); err != nil && err != io.EOF {
		t.Fatal(err)
	}
}
