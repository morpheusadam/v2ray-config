# Proxy status

Generated 2026-12-06T21:17:44Z by `harvest.py`.

- **1531** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3239** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23936** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 164/600 (27%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2967 |
| socks5 | 264 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 966 |
| ?? | 220 |
| PH | 178 |
| MX | 156 |
| CO | 155 |
| TH | 103 |
| VE | 97 |
| US | 91 |
| BR | 86 |
| RU | 82 |
| TR | 77 |
| CN | 76 |
| BD | 67 |
| EC | 63 |
| IN | 59 |
| DO | 55 |
| AR | 49 |
| PK | 48 |
| VN | 38 |
| PE | 32 |
| CL | 28 |
| ZA | 26 |
| EG | 24 |
| LY | 24 |
| JP | 22 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 53 | 53 | 3 | 2026-12-06 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 138 | 138 | 24 | 2026-12-06 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 38 | 2026-12-06 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 81 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 166 | 166 | 48 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 279 | 279 | 26 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 342 | 342 | 262 | 2026-12-06 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-06 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1423 | 1423 | 137 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1142 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1708 | 1708 | 150 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1739 | 1739 | 288 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1582 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2004 | 2004 | 1302 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2025 | 2025 | 678 | 2026-12-06 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6051 | 6051 | 4832 | 2026-12-06 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12541 | 12541 | 2009 | 2026-12-06 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1428 | 104 | 214/233 |
| http://45.155.226.177:3128 | HK | 802 | 42 | 47/49 |
| http://20.98.234.24:8080 | US | 270 | 37 | 37/37 |
| http://45.135.95.185:3128 | RU | 3099 | 31 | 31/31 |
| http://43.155.62.157:443 | HK | 2734 | 18 | 115/136 |
| http://15.229.149.81:1080 | BR | 2610 | 16 | 82/135 |
| http://15.229.149.81:3128 | BR | 5247 | 16 | 99/143 |
| http://141.94.22.37:3128 | FR | 667 | 15 | 46/49 |
| http://45.186.6.104:3128 | EC | 613 | 14 | 200/211 |
| http://203.86.122.227:3128 | HK | 2172 | 11 | 11/11 |
| http://77.238.247.132:3128 | NL | 667 | 10 | 16/25 |
| http://190.12.150.244:999 | EC | 3149 | 9 | 174/229 |
| socks5://101.36.104.46:10808 | JP | 1025 | 9 | 191/233 |
| http://177.234.217.92:999 | EC | 3756 | 8 | 57/82 |
| http://144.79.136.157:8181 | ID | 7254 | 8 | 8/8 |
| http://20.235.56.94:8080 | IN | 1246 | 8 | 18/19 |
| http://137.31.54.52:80 | US | 345 | 7 | 8/13 |
| http://137.31.54.52:9443 | US | 392 | 7 | 8/13 |
| http://137.31.54.52:9480 | US | 394 | 7 | 8/13 |
| socks5://103.88.234.239:40011 | MX | 1019 | 6 | 6/6 |
| http://102.244.78.61:8082 | CM | 1259 | 5 | 95/122 |
| http://123.113.149.18:8888 | CN | 2096 | 5 | 15/23 |
| http://45.65.137.218:999 | CO | 6929 | 5 | 109/198 |
| http://177.234.217.84:999 | EC | 7176 | 5 | 48/80 |
| http://103.179.218.5:8080 | ID | 3763 | 5 | 22/71 |
| http://163.227.252.3:8080 | ID | 4259 | 5 | 22/64 |
| http://34.43.46.91:443 | US | 2161 | 5 | 214/233 |
| http://190.123.83.137:999 | AR | 5632 | 4 | 57/70 |
| http://190.102.233.100:999 | CL | 4326 | 4 | 36/210 |
| http://177.234.217.43:999 | EC | 7686 | 4 | 81/206 |
| http://103.54.171.46:8080 | ID | 5739 | 4 | 36/114 |
| http://103.175.238.206:8082 | ID | 3457 | 4 | 44/170 |
| http://103.229.14.82:8080 | ID | 3065 | 4 | 16/73 |
| http://210.79.146.82:8085 | ID | 3548 | 4 | 27/136 |
| http://103.244.243.155:3128 | IN | 5385 | 4 | 8/11 |
| http://180.34.95.17:8080 | JP | 726 | 4 | 7/10 |
| http://49.156.44.114:8080 | KH | 7493 | 4 | 8/15 |
| http://38.56.251.27:999 | MX | 3700 | 4 | 23/64 |
| http://206.135.47.108:999 | MX | 2260 | 4 | 51/101 |
| http://180.190.80.43:5050 | PH | 1633 | 4 | 9/33 |
| http://180.191.125.45:8081 | PH | 6426 | 4 | 6/10 |
| http://185.238.238.169:58080 | PL | 3576 | 4 | 79/155 |
| http://23.173.160.140:8080 | PR | 6496 | 4 | 7/10 |
| http://93.171.218.52:8080 | UA | 3624 | 4 | 27/95 |
| socks5://103.82.246.255:1080 | ID | 6774 | 4 | 12/33 |
| socks5://103.88.234.239:40004 | MX | 530 | 4 | 5/7 |
| http://45.175.171.71:8085 | BR | 1254 | 3 | 38/231 |
| http://45.181.122.193:999 | CL | 5230 | 3 | 10/21 |
| http://111.192.24.231:8888 | CN | 2681 | 3 | 6/13 |
| http://45.173.7.10:999 | CO | 1032 | 3 | 48/228 |
| http://190.2.213.169:999 | CO | 6160 | 3 | 25/155 |
| http://190.121.157.41:999 | CO | 3465 | 3 | 37/205 |
| http://217.52.247.88:1976 | EG | 1987 | 3 | 8/42 |
| http://217.52.247.88:1981 | EG | 4184 | 3 | 9/43 |
| http://34.96.238.40:8080 | HK | 1030 | 3 | 32/164 |
| http://31.58.57.82:1111 | ID | 6519 | 3 | 10/29 |
| http://103.156.17.40:8085 | ID | 7507 | 3 | 8/32 |
| http://103.156.74.231:8080 | ID | 6203 | 3 | 22/72 |
| http://103.162.54.147:8080 | ID | 3021 | 3 | 26/139 |
| http://103.176.96.123:8082 | ID | 4359 | 3 | 52/178 |
| http://103.180.123.103:8090 | ID | 6272 | 3 | 35/193 |
| http://103.188.173.66:8080 | ID | 4874 | 3 | 30/90 |
| http://113.192.12.227:8080 | ID | 3408 | 3 | 4/21 |
| http://144.79.241.247:3128 | ID | 3110 | 3 | 6/10 |
| http://151.158.133.157:8080 | ID | 6682 | 3 | 23/97 |
| http://160.22.45.114:8080 | ID | 1787 | 3 | 60/92 |
| http://160.187.174.34:8080 | ID | 6136 | 3 | 23/109 |
| http://165.99.192.105:1111 | ID | 4943 | 3 | 58/228 |
| http://165.101.43.125:8080 | ID | 2426 | 3 | 28/110 |
| http://103.136.82.252:83 | IN | 4911 | 3 | 13/64 |
| http://38.210.179.7:999 | MX | 6462 | 3 | 8/19 |
| http://38.43.158.7:8080 | PE | 2962 | 3 | 7/16 |
| http://175.107.30.110:8080 | PK | 3400 | 3 | 22/111 |
| http://45.177.16.135:999 | PY | 3522 | 3 | 46/198 |
| http://154.0.153.87:8080 | TZ | 6610 | 3 | 7/27 |
| http://167.99.8.113:8016 | US | 279 | 3 | 11/68 |
| http://90.156.160.234:3128 | UZ | 3270 | 3 | 58/121 |
| http://195.158.8.123:3128 | UZ | 4125 | 3 | 150/231 |
| http://104.129.203.85:9480 | ?? | 304 | 3 | 3/3 |
| socks5://202.91.41.102:1080 | BD | 2576 | 3 | 68/232 |
| socks5://101.36.104.239:10808 | JP | 1021 | 3 | 188/233 |
| socks5://46.174.120.163:8090 | UA | 2278 | 3 | 18/36 |
| socks5://45.61.188.134:44499 | US | 7392 | 3 | 106/200 |
| socks5://104.222.245.104:20118 | US | 4382 | 3 | 3/3 |
| socks5://91.199.137.21:10000 | ?? | 1348 | 3 | 3/3 |
| http://79.106.79.154:8989 | AL | 7720 | 2 | 53/189 |
| http://168.194.34.196:9001 | AR | 7972 | 2 | 97/231 |
| http://177.87.15.141:8080 | BR | 2948 | 2 | 21/66 |
| http://187.86.161.2:8080 | BR | 6726 | 2 | 31/69 |
| http://56.112.93.245:8142 | CA | 4912 | 2 | 52/149 |
| http://102.244.78.61:8080 | CM | 1265 | 2 | 93/122 |
| http://102.244.78.61:8081 | CM | 1258 | 2 | 91/119 |
| http://102.244.78.61:8083 | CM | 1243 | 2 | 95/121 |
| http://102.244.78.61:8084 | CM | 1236 | 2 | 89/121 |
| http://102.244.78.61:8085 | CM | 1248 | 2 | 91/123 |
| http://102.244.78.61:8086 | CM | 1276 | 2 | 87/121 |
| http://102.244.78.61:8087 | CM | 1220 | 2 | 91/123 |
| http://102.244.78.61:8088 | CM | 1219 | 2 | 90/121 |
| http://102.244.78.61:8089 | CM | 1243 | 2 | 90/121 |
| http://102.244.78.61:8090 | CM | 1261 | 2 | 93/125 |
