# app/crowd.json (optional input)

Aggregated, anonymous connection reports from app users, read by `verify.py` when present.
If the file is missing or malformed it is ignored (the feed is built as before).

```json
{"v": 1, "updatedAt": "2026-12-24T12:00:00Z",
 "keys": {"1.2.3.4:443": {"ok": 12, "fail": 3, "isps": 4}}}
```

- **key**: `host:port`, host lowercased, exactly the key the app uses for feed matching
  (`RemoteFeed.keyOf`) and `verify.py` uses (`key_of`). IPv6 hosts are written without brackets
  by `verify.py` keys; keep the same form.
- `ok` / `fail`: successful / failed connection reports; `isps`: distinct ISPs reporting.
- **Quorum**: a key needs `ok + fail >= 5`, otherwise it is ignored.
- **Effect**: score is multiplied by `0.8 + 0.4 * (ok+1)/(ok+fail+2)` (Laplace smoothing),
  so the factor is always within 0.8..1.2 (about 1.0 at a 50 % rate).
- The file is produced by a future collector; no real or fake data is committed.

# New optional feed.json fields (schema stays v1)

Per top entry: `"cdn"` (bool: Cloudflare IP range, or a TLS domain host on ws/xhttp/grpc/httpupgrade/h2)
and `"tierTag"` (`"cdn"` | `"reality"` | `"other"`). Older apps ignore them.
Scoring adds `iran_reach` (0.85..1.15): CDN boost, Reality with a popular SNI small boost, plain TLS
direct to an unknown non-CDN IP slight penalty. The top 10 holds at least 2 cdn and 2 reality entries
when candidates exist.
