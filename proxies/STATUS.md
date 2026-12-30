# Proxy status

Generated 2026-12-30T20:29:17Z by `harvest.py`.

- **976** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3535** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25254** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 83/600 (14%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3144 |
| socks5 | 385 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 961 |
| ?? | 227 |
| PH | 191 |
| CO | 180 |
| MX | 157 |
| BR | 114 |
| TR | 111 |
| VE | 103 |
| TH | 101 |
| BD | 93 |
| IN | 92 |
| RU | 75 |
| US | 69 |
| EC | 67 |
| PK | 59 |
| PE | 51 |
| KE | 50 |
| DO | 49 |
| CL | 41 |
| AR | 39 |
| UA | 39 |
| ZA | 37 |
| VN | 34 |
| IR | 33 |
| CN | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 9 | 9 | 3 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 41 | 41 | 10 | 2026-12-30 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 103 | 103 | 32 | 2026-12-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 234 | 234 | 27 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-30 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 507 | 507 | 285 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 447 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 648 | 648 | 10 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 814 | 814 | 149 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1027 | 1027 | 327 | 2026-12-30 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1381 | 1381 | 183 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1114 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1748 | 1748 | 167 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2040 | 2033 | 638 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2244 | 2237 | 1556 | 2026-12-30 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7971 | 7971 | 6187 | 2026-12-30 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13350 | 13343 | 1345 | 2026-12-30 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 2934 | 41 | 92/97 |
| http://43.212.249.212:3128 | TW | 2158 | 17 | 17/17 |
| socks5://57.128.231.218:1006 | PL | 2179 | 16 | 17/25 |
| socks5://57.128.231.218:1009 | PL | 3511 | 16 | 18/26 |
| http://52.74.26.202:8080 | SG | 1046 | 15 | 15/15 |
| http://42.96.12.16:55555 | VN | 1569 | 15 | 15/15 |
| http://52.195.147.51:3128 | JP | 5250 | 14 | 100/245 |
| http://43.202.114.177:7428 | KR | 6840 | 14 | 105/195 |
| http://35.43.246.3:28152 | ES | 2653 | 12 | 40/96 |
| http://43.216.197.62:26130 | MY | 2685 | 12 | 104/249 |
| http://15.232.45.244:3127 | ID | 6570 | 11 | 86/241 |
| http://131.221.42.249:4040 | CO | 4335 | 9 | 40/80 |
| http://103.130.61.61:8081 | ID | 2412 | 9 | 225/281 |
| http://56.228.13.15:443 | SE | 1714 | 9 | 87/195 |
| http://43.212.249.212:80 | TW | 2297 | 9 | 9/9 |
| http://13.245.183.150:8182 | ZA | 6098 | 9 | 104/249 |
| http://35.43.246.3:31071 | ES | 2816 | 8 | 30/95 |
| http://78.12.246.254:44294 | MX | 1655 | 8 | 10/11 |
| http://154.59.56.74:999 | VE | 4160 | 8 | 169/244 |
| http://38.172.160.16:999 | VE | 2057 | 7 | 138/232 |
| socks5://57.128.231.218:1007 | PL | 5901 | 7 | 15/25 |
| http://15.232.45.244:38353 | ID | 6498 | 6 | 68/236 |
| http://13.209.65.136:18108 | KR | 6374 | 6 | 75/179 |
| http://180.191.233.68:9090 | PH | 3508 | 6 | 44/257 |
| http://102.244.78.61:8081 | CM | 1396 | 5 | 125/167 |
| http://102.244.78.61:8082 | CM | 1472 | 5 | 129/170 |
| http://102.244.78.61:8089 | CM | 1440 | 5 | 125/169 |
| http://102.244.78.61:8090 | CM | 1470 | 5 | 127/173 |
| http://190.12.150.244:999 | EC | 3063 | 5 | 210/277 |
| http://85.137.245.60:8888 | HK | 3478 | 5 | 26/32 |
| http://103.82.246.19:6080 | ID | 5649 | 5 | 65/217 |
| http://103.155.199.228:8080 | ID | 4134 | 5 | 5/5 |
| http://116.80.49.179:6000 | JP | 4809 | 5 | 12/15 |
| http://49.156.44.117:8080 | KH | 6099 | 5 | 24/124 |
| http://190.235.208.63:8081 | PE | 3093 | 5 | 5/5 |
| http://43.156.237.221:80 | SG | 1242 | 5 | 74/279 |
| socks5://121.169.46.116:1090 | KR | 2037 | 5 | 189/281 |
| http://15.229.149.81:3128 | BR | 1855 | 4 | 146/191 |
| http://45.162.132.7:999 | CL | 3598 | 4 | 6/16 |
| http://38.50.165.124:999 | DO | 2687 | 4 | 61/218 |
| http://217.52.247.73:1981 | EG | 1076 | 4 | 8/22 |
| http://103.122.66.221:8080 | ID | 6514 | 4 | 53/226 |
| http://103.165.41.114:3128 | ID | 3415 | 4 | 30/60 |
| http://40.192.70.191:4980 | IN | 4722 | 4 | 51/111 |
| http://116.80.49.77:6000 | JP | 4821 | 4 | 6/8 |
| http://180.191.143.157:8081 | PH | 5509 | 4 | 58/279 |
| http://34.87.80.221:30000 | SG | 4778 | 4 | 11/26 |
| http://38.183.184.15:999 | VE | 3743 | 4 | 24/78 |
| socks5://46.253.140.120:1080 | UA | 3179 | 4 | 4/4 |
| http://16.26.208.68:18596 | AU | 4020 | 3 | 107/246 |
| http://210.8.69.106:808 | AU | 4288 | 3 | 9/12 |
| http://103.161.151.157:8080 | BD | 6509 | 3 | 14/31 |
| http://15.229.149.81:1080 | BR | 1697 | 3 | 121/183 |
| http://200.53.2.161:8402 | BR | 5085 | 3 | 4/15 |
| http://38.191.204.103:999 | CO | 7124 | 3 | 5/48 |
| http://131.100.50.158:3128 | CO | 665 | 3 | 48/163 |
| http://190.0.246.210:4040 | CO | 7281 | 3 | 183/280 |
| http://217.154.195.87:8888 | DE | 4148 | 3 | 29/81 |
| http://38.156.233.173:999 | DO | 6877 | 3 | 43/270 |
| http://177.234.217.45:999 | EC | 4531 | 3 | 80/212 |
| http://41.33.44.155:1976 | EG | 4419 | 3 | 6/9 |
| http://45.186.106.145:3128 | GT | 5767 | 3 | 46/114 |
| http://34.96.238.40:8080 | HK | 3258 | 3 | 51/212 |
| http://38.211.24.66:8080 | ID | 4485 | 3 | 19/56 |
| http://45.158.126.105:8080 | ID | 2185 | 3 | 18/108 |
| http://103.46.8.61:8080 | ID | 1466 | 3 | 40/184 |
| http://103.125.116.126:8080 | ID | 3649 | 3 | 52/246 |
| http://103.129.92.138:8082 | ID | 6584 | 3 | 33/114 |
| http://103.138.14.29:8080 | ID | 2044 | 3 | 56/191 |
| http://103.147.134.37:8082 | ID | 3438 | 3 | 28/75 |
| http://103.175.237.36:8080 | ID | 3537 | 3 | 56/257 |
| http://103.208.103.41:80 | ID | 2338 | 3 | 17/73 |
| http://117.18.21.53:8082 | ID | 5500 | 3 | 14/84 |
| http://144.79.241.253:3128 | ID | 5206 | 3 | 46/267 |
| http://151.158.133.169:8080 | ID | 6475 | 3 | 24/105 |
| http://157.66.36.121:8080 | ID | 5345 | 3 | 16/108 |
| http://203.201.190.51:8080 | ID | 3507 | 3 | 12/40 |
| http://185.138.114.111:8080 | IE | 3018 | 3 | 19/104 |
| http://85.9.87.26:8080 | IR | 1488 | 3 | 4/24 |
| http://15.152.38.117:5773 | JP | 6838 | 3 | 58/221 |
| http://102.0.32.118:8080 | KE | 2404 | 3 | 10/35 |
| http://102.215.79.121:8080 | KE | 6286 | 3 | 19/92 |
| http://154.73.28.161:8080 | LY | 5028 | 3 | 38/179 |
| http://38.19.106.44:999 | MX | 4597 | 3 | 43/154 |
| http://45.174.76.182:999 | MX | 3680 | 3 | 15/72 |
| http://201.159.176.252:999 | MX | 3485 | 3 | 5/8 |
| http://201.230.121.244:999 | PE | 7506 | 3 | 9/24 |
| http://115.147.39.121:8181 | PH | 6453 | 3 | 8/20 |
| http://180.191.98.8:8080 | PH | 3801 | 3 | 27/107 |
| http://180.191.234.194:5050 | PH | 4462 | 3 | 40/199 |
| http://185.238.238.165:58080 | PL | 2050 | 3 | 83/171 |
| http://181.78.95.30:999 | PY | 3192 | 3 | 9/14 |
| http://82.138.122.43:80 | TR | 3232 | 3 | 62/245 |
| http://194.124.36.4:8080 | TR | 4324 | 3 | 9/23 |
| http://201.4.68.252:8080 | TR | 4776 | 3 | 18/67 |
| http://205.234.123.37:8080 | TR | 2414 | 3 | 33/140 |
| http://212.252.71.20:8080 | TR | 3981 | 3 | 23/137 |
| http://18.217.248.118:8000 | US | 922 | 3 | 52/120 |
| http://44.200.234.67:17046 | US | 4242 | 3 | 76/241 |
| http://38.76.138.46:999 | VE | 2154 | 3 | 53/182 |
