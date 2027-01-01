package libv2ray

import (
	"context"
	"fmt"
	"io"
	"net"
	"net/http"
	"net/http/httptrace"
	"time"

	corenet "github.com/xtls/xray-core/common/net"
	core "github.com/xtls/xray-core/core"
)

// OpenPage loads url once through the outbound of the given config and reads its first minBytes, uncompressed: a server
// that passes opens a real page, not only a short answer. Returns the wait for the first byte in milliseconds.
func OpenPage(configContent string, url string, minBytes int64, timeoutSec int64) (int64, error) {
	ctx, cancel := context.WithTimeout(context.Background(), resolveDelayTimeout(timeoutSec))
	inst, err := newProbeInstance(ctx, configContent)
	if err != nil {
		cancel()
		return -1, err
	}
	defer func() {
		cancel()
		inst.Close()
	}()
	if err := inst.Start(); err != nil {
		return -1, fmt.Errorf("startup failed: %w", err)
	}
	tr := &http.Transport{
		DisableCompression: true,
		DialContext: func(_ context.Context, network, addr string) (net.Conn, error) {
			dest, err := corenet.ParseDestination(fmt.Sprintf("%s:%s", network, addr))
			if err != nil {
				return nil, err
			}
			return core.Dial(ctx, inst, dest)
		},
	}
	defer tr.CloseIdleConnections()
	var sent, first time.Time
	req, err := http.NewRequestWithContext(httptrace.WithClientTrace(ctx, &httptrace.ClientTrace{
		WroteRequest:         func(httptrace.WroteRequestInfo) { sent = time.Now() },
		GotFirstResponseByte: func() { first = time.Now() },
	}), http.MethodGet, url, nil)
	if err != nil {
		return -1, err
	}
	req.Header.Set("Cookie", "SOCS=CAI") // skips the consent page YouTube shows in Europe
	req.Header.Set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
	resp, err := (&http.Client{Transport: tr}).Do(req)
	if err != nil {
		return -1, err
	}
	defer resp.Body.Close()
	if resp.StatusCode < 200 || resp.StatusCode > 399 {
		return -1, fmt.Errorf("invalid status: %s", resp.Status)
	}
	if n, err := io.CopyN(io.Discard, resp.Body, minBytes); err != nil && (err != io.EOF || n == 0) {
		return -1, fmt.Errorf("failed to read response body: %w", err)
	}
	return max(first.Sub(sent).Milliseconds(), 1), nil
}
