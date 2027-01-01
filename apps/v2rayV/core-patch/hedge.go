package outbound

import (
	"context"
	"io"
	"sync"
	"time"

	"github.com/xtls/xray-core/common"
	"github.com/xtls/xray-core/common/buf"
	"github.com/xtls/xray-core/common/errors"
	"github.com/xtls/xray-core/common/net"
	"github.com/xtls/xray-core/common/pipe"
	"github.com/xtls/xray-core/common/session"
	"github.com/xtls/xray-core/transport/internet"
)

// Hedged first flight.
//
// On filtered lines about half of the connections to a healthy server are accepted and then go silent for good,
// while a connection that answers once stays fine. So when the server has not answered the client's TLS
// ClientHello in time, the same hello is sent again over a new connection, and the first one to answer carries
// the stream. Only a ClientHello is ever repeated: a destination just sees an abandoned handshake, nothing runs twice.
const (
	hedgeMax      = 4
	hedgeFirst    = 900 * time.Millisecond
	hedgeMin      = 500 * time.Millisecond
	hedgeMaxDelay = 1500 * time.Millisecond
	hedgePipe     = 64 * 1024
)

var hedgeProxies = map[string]bool{
	"vless": true, "vmess": true, "trojan": true, "shadowsocks": true, "shadowsocks-2022": true, "socks": true, "http": true,
}

// flat joins the payload. Readers may hand over nil buffers together with an error (the phone's TUN does).
func flat(mb buf.MultiBuffer) []byte {
	var out []byte
	for _, b := range mb {
		if b != nil {
			out = append(out, b.Bytes()...)
		}
	}
	return out
}

func isClientHello(b []byte) bool {
	return len(b) >= 6 && b[0] == 0x16 && b[1] == 0x03 && b[5] == 0x01
}

// prefixReader gives back a payload that was read to look at it.
type prefixReader struct {
	buf.Reader
	first buf.MultiBuffer
}

func (r *prefixReader) ReadMultiBuffer() (buf.MultiBuffer, error) {
	if mb := r.first; mb != nil {
		r.first = nil
		return mb, nil
	}
	return r.Reader.ReadMultiBuffer()
}

func (r *prefixReader) ReadMultiBufferTimeout(d time.Duration) (buf.MultiBuffer, error) {
	if r.first == nil {
		if t, ok := r.Reader.(buf.TimeoutReader); ok {
			return t.ReadMultiBufferTimeout(d)
		}
	}
	return r.ReadMultiBuffer()
}

func (r *prefixReader) Interrupt() {
	r.first = buf.ReleaseMulti(r.first)
	common.Interrupt(r.Reader)
}

type hedgeRace struct {
	sync.Mutex
	link   *buf.Link
	sent   []byte // everything the client said before a winner was known
	tries  []*hedgeTry
	winner *hedgeTry
	eof    bool
	won    chan struct{}
}

type hedgeTry struct {
	race   *hedgeRace
	up     *pipe.Writer
	cancel context.CancelFunc
}

// claim makes t the winner if there is none yet, and reports whether t is the winner.
func (t *hedgeTry) claim() bool {
	r := t.race
	r.Lock()
	defer r.Unlock()
	if r.winner == nil {
		r.winner = t
		r.sent = nil
		for _, o := range r.tries {
			if o != t {
				o.cancel()
				o.up.Interrupt()
			}
		}
		close(r.won)
	}
	return r.winner == t
}

func (t *hedgeTry) WriteMultiBuffer(mb buf.MultiBuffer) error {
	if mb.IsEmpty() {
		buf.ReleaseMulti(mb)
		return nil
	}
	if !t.claim() {
		buf.ReleaseMulti(mb)
		return io.ErrClosedPipe
	}
	return t.race.link.Writer.WriteMultiBuffer(mb)
}

func (t *hedgeTry) isWinner() bool {
	t.race.Lock()
	defer t.race.Unlock()
	return t.race.winner == t
}

func (t *hedgeTry) Close() error {
	if t.isWinner() {
		return common.Close(t.race.link.Writer)
	}
	return nil
}

func (t *hedgeTry) Interrupt() {
	if t.isWinner() {
		common.Interrupt(t.race.link.Writer)
	}
}

// pump copies the client's stream to every try, and to the winner alone once there is one.
func (r *hedgeRace) pump(ctx context.Context) {
	for {
		r.Lock()
		full := len(r.sent) > hedgePipe/2
		r.Unlock()
		if full { // never fill a silent try's pipe: that would block the winner
			select {
			case <-r.won:
			case <-ctx.Done():
				return
			}
		}
		mb, err := r.link.Reader.ReadMultiBuffer()
		r.Lock()
		w := r.winner
		if w == nil {
			data := flat(mb)
			r.sent = append(r.sent, data...)
			for _, t := range r.tries {
				if len(data) > 0 {
					t.up.WriteMultiBuffer(buf.MergeBytes(nil, data))
				}
				if err != nil {
					t.up.Close()
				}
			}
			r.eof = err != nil
			buf.ReleaseMulti(mb)
		}
		r.Unlock()
		if w != nil {
			if !mb.IsEmpty() {
				if e := w.up.WriteMultiBuffer(mb); e != nil {
					common.Interrupt(r.link.Reader)
					return
				}
			}
			if err != nil {
				w.up.Close()
			}
		}
		if err != nil {
			return
		}
	}
}

// process runs the proxy, hedged when the stream starts with a TLS ClientHello.
func (h *Handler) process(ctx context.Context, link *buf.Link) error {
	ob := session.OutboundFromContext(ctx)
	tr, ok := link.Reader.(buf.TimeoutReader)
	if !ok || ob.Target.Network != net.Network_TCP || !hedgeProxies[h.Proxy.Name()] {
		return h.Proxy.Process(ctx, link)
	}
	first, err := tr.ReadMultiBufferTimeout(100 * time.Millisecond)
	if err != nil && first.IsEmpty() {
		if err == buf.ErrReadTimeout || err == buf.ErrNotTimeoutReader {
			return h.Proxy.Process(ctx, link)
		}
		return err
	}
	hello := flat(first)
	if !isClientHello(hello) {
		return h.Proxy.Process(ctx, &buf.Link{Reader: &prefixReader{Reader: link.Reader, first: first}, Writer: link.Writer})
	}

	r := &hedgeRace{link: link, sent: hello, won: make(chan struct{})}
	buf.ReleaseMulti(first)

	type result struct {
		t   *hedgeTry
		err error
	}
	results := make(chan result, hedgeMax)
	start := func() {
		tctx, cancel := context.WithCancel(ctx)
		o := *ob
		tctx = session.ContextWithOutbound(tctx, &o)
		if in := session.InboundFromContext(ctx); in != nil {
			c := *in
			c.CanSpliceCopy = 3 // the client's stream is shared until there is a winner
			tctx = session.ContextWithInbound(tctx, &c)
		}
		pr, pw := pipe.New(pipe.WithSizeLimit(hedgePipe))
		t := &hedgeTry{race: r, up: pw, cancel: cancel}
		r.Lock()
		if r.winner != nil {
			r.Unlock()
			cancel()
			return
		}
		pw.WriteMultiBuffer(buf.MergeBytes(nil, r.sent))
		if r.eof {
			pw.Close()
		}
		r.tries = append(r.tries, t)
		r.Unlock()
		go func() {
			err := h.Proxy.Process(tctx, &buf.Link{Reader: pr, Writer: t})
			pr.Interrupt()
			results <- result{t, err}
		}()
	}
	ctx, stop := context.WithCancel(ctx)
	defer stop()
	defer func() {
		r.Lock()
		defer r.Unlock()
		for _, t := range r.tries {
			t.cancel()
		}
	}()

	began := time.Now()
	start()
	go r.pump(ctx)
	started, running, won := 1, 1, r.won
	wait := time.Duration(h.hedgeDelay.Load())
	if wait == 0 {
		wait = hedgeFirst
	}
	timer := time.NewTimer(wait)
	defer timer.Stop()
	for {
		select {
		case <-won:
			won = nil
			timer.Stop()
			if started == 1 { // learn this server's usual answer time
				d := min(max(time.Since(began)*3/2, hedgeMin), hedgeMaxDelay)
				h.hedgeDelay.Store(int64((wait*3 + d) / 4))
			} else {
				errors.LogInfo(ctx, "hedged stream to ", ob.Target, " answered after ", started, " tries, ", time.Since(began).Milliseconds(), " ms")
			}
		case <-timer.C:
			if started < hedgeMax && internet.DialsBusy(ctx) {
				timer.Reset(wait / 4)
			} else if started < hedgeMax {
				start()
				started, running = started+1, running+1
				timer.Reset(wait)
			}
		case res := <-results:
			running--
			if res.t.isWinner() {
				return res.err
			}
			if won == nil {
				continue
			}
			if started == 1 && ctx.Err() == nil { // a reset may be the filter; a second one is the server
				start()
				started, running = started+1, running+1
			} else if running == 0 {
				return res.err
			}
		}
	}
}
