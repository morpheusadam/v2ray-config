# Proxy status

Generated 2026-12-23T19:36:26Z by `harvest.py`.

- **1473** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3856** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24936** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 132/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2981 |
| socks5 | 868 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 825 |
| US | 372 |
| ?? | 244 |
| PH | 187 |
| MX | 176 |
| CO | 161 |
| TH | 140 |
| BR | 114 |
| TR | 107 |
| BD | 105 |
| IN | 105 |
| VE | 103 |
| RU | 84 |
| UA | 60 |
| EC | 59 |
| DO | 51 |
| KE | 51 |
| VN | 50 |
| PK | 48 |
| AR | 40 |
| PE | 39 |
| CL | 37 |
| CN | 33 |
| ZA | 33 |
| LY | 30 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 74 | 74 | 10 | 2026-12-23 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 81 | 81 | 27 | 2026-12-23 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-23 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 162 | 162 | 12 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 252 | 252 | 59 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 336 | 336 | 77 | 2026-12-23 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 559 | 559 | 342 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1191 | 1191 | 270 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-12-23 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1747 | 1747 | 229 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1754 | 1754 | 244 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1895 | 1888 | 701 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1977 | 1970 | 1380 | 2026-12-23 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7638 | 7638 | 5953 | 2026-12-23 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13228 | 13221 | 1934 | 2026-12-23 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2531 | 50 | 133/177 |
| http://51.85.44.162:31819 | IL | 3357 | 30 | 80/119 |
| http://141.94.22.37:3128 | FR | 679 | 27 | 78/83 |
| http://78.12.246.160:9906 | MX | 2823 | 25 | 72/183 |
| http://51.85.44.162:8089 | IL | 6364 | 20 | 69/117 |
| http://176.111.37.5:39811 | HK | 886 | 12 | 247/267 |
| http://154.59.56.74:999 | VE | 5155 | 9 | 157/230 |
| http://20.235.56.94:8080 | IN | 1150 | 8 | 49/53 |
| http://103.133.26.50:8080 | ID | 1278 | 7 | 113/168 |
| http://103.133.26.72:8080 | ID | 2258 | 7 | 131/193 |
| http://103.133.26.73:3128 | ID | 1333 | 7 | 148/245 |
| http://45.136.253.145:3128 | TH | 1095 | 7 | 56/71 |
| http://154.59.56.76:999 | VE | 3505 | 7 | 159/227 |
| socks5://202.4.101.249:9090 | BD | 7185 | 7 | 32/85 |
| http://38.44.17.142:999 | DO | 4670 | 6 | 38/59 |
| http://103.130.61.60:8081 | ID | 1984 | 6 | 6/6 |
| http://103.133.26.119:8080 | ID | 1739 | 6 | 113/177 |
| http://195.158.8.123:3128 | UZ | 5565 | 6 | 172/265 |
| http://154.59.56.73:999 | VE | 4904 | 6 | 163/239 |
| http://13.245.161.189:51292 | ZA | 3470 | 6 | 76/227 |
| socks5://31.13.239.6:1080 | BG | 3363 | 6 | 11/35 |
| http://190.60.60.37:8080 | CO | 4113 | 5 | 28/139 |
| http://38.188.247.12:999 | DO | 1990 | 5 | 44/110 |
| http://40.192.70.191:11223 | IN | 2621 | 5 | 56/111 |
| http://116.80.49.78:6000 | JP | 5796 | 5 | 7/9 |
| http://18.144.86.139:23407 | US | 1482 | 5 | 67/231 |
| http://54.198.140.56:4562 | US | 1372 | 5 | 58/166 |
| http://173.205.202.33:8181 | US | 3586 | 5 | 50/150 |
| socks5://102.223.123.27:1080 | KM | 6476 | 5 | 14/28 |
| http://16.174.124.173:425 | CA | 2438 | 4 | 80/235 |
| http://131.221.43.249:8080 | CO | 4087 | 4 | 14/53 |
| http://200.10.31.156:999 | CO | 4364 | 4 | 4/4 |
| http://177.234.217.43:999 | EC | 3470 | 4 | 92/240 |
| http://41.196.16.233:1981 | EG | 2943 | 4 | 11/17 |
| http://37.187.109.70:10111 | FR | 5170 | 4 | 93/267 |
| http://85.137.245.60:8888 | HK | 2025 | 4 | 13/18 |
| http://78.14.19.3:3125 | MX | 1393 | 4 | 53/127 |
| http://78.14.19.3:3128 | MX | 1570 | 4 | 84/227 |
| http://148.230.227.72:999 | MX | 4545 | 4 | 4/4 |
| http://43.216.197.62:26130 | MY | 2445 | 4 | 91/235 |
| http://203.177.217.222:8082 | PH | 3774 | 4 | 94/212 |
| http://180.180.156.70:80 | TH | 7299 | 4 | 38/124 |
| http://180.180.156.117:80 | TH | 4886 | 4 | 33/129 |
| socks5://177.20.215.164:1080 | BR | 6846 | 4 | 12/33 |
| socks5://177.253.103.74:1080 | CO | 6065 | 4 | 7/29 |
| socks5://45.137.98.74:1080 | DE | 891 | 4 | 19/25 |
| socks5://101.36.104.46:10808 | JP | 909 | 4 | 221/267 |
| socks5://148.230.244.96:1080 | MX | 5959 | 4 | 9/22 |
| socks5://110.39.13.162:1080 | PK | 3633 | 4 | 9/18 |
| socks5://185.17.134.5:1080 | RU | 6484 | 4 | 12/30 |
| socks5://183.81.76.239:1080 | VN | 4968 | 4 | 6/7 |
| http://79.106.229.208:8989 | AL | 4123 | 3 | 12/42 |
| http://16.26.208.68:18596 | AU | 2395 | 3 | 96/232 |
| http://103.76.46.131:8080 | BD | 5635 | 3 | 4/10 |
| http://114.130.147.42:8080 | BD | 3803 | 3 | 8/20 |
| http://144.48.84.92:8082 | BD | 4579 | 3 | 4/6 |
| http://187.94.16.59:39665 | BR | 6683 | 3 | 44/238 |
| http://40.177.104.199:38213 | CA | 6588 | 3 | 66/189 |
| http://40.177.104.199:48086 | CA | 5832 | 3 | 83/234 |
| http://38.7.195.136:999 | CL | 5905 | 3 | 16/68 |
| http://102.244.78.61:8080 | CM | 1432 | 3 | 116/156 |
| http://102.244.78.61:8082 | CM | 1458 | 3 | 117/156 |
| http://102.244.78.61:8085 | CM | 1519 | 3 | 118/157 |
| http://102.244.78.61:8087 | CM | 1432 | 3 | 114/157 |
| http://102.244.78.61:8090 | CM | 1496 | 3 | 115/159 |
| http://114.244.211.247:8888 | CN | 1586 | 3 | 3/3 |
| http://114.252.207.231:8888 | CN | 1597 | 3 | 3/3 |
| http://38.19.42.178:999 | CO | 7061 | 3 | 13/75 |
| http://131.221.42.249:4040 | CO | 1693 | 3 | 27/66 |
| http://152.231.29.36:999 | CO | 7705 | 3 | 6/20 |
| http://179.1.213.232:999 | CO | 5246 | 3 | 9/42 |
| http://38.156.238.24:999 | DO | 7623 | 3 | 46/232 |
| http://177.234.217.91:999 | EC | 2438 | 3 | 27/53 |
| http://177.234.217.93:999 | EC | 5830 | 3 | 86/126 |
| http://177.234.226.83:1994 | EC | 2174 | 3 | 54/225 |
| http://181.79.170.57:999 | GT | 3175 | 3 | 3/3 |
| http://103.211.103.170:3128 | HK | 724 | 3 | 3/3 |
| http://103.30.193.21:8080 | ID | 1803 | 3 | 3/3 |
| http://103.102.13.48:8080 | ID | 1287 | 3 | 12/39 |
| http://103.144.18.91:8080 | ID | 6933 | 3 | 50/180 |
| http://103.151.22.66:8082 | ID | 6371 | 3 | 59/206 |
| http://103.158.210.92:8080 | ID | 4621 | 3 | 3/3 |
| http://103.171.240.141:8090 | ID | 7260 | 3 | 18/64 |
| http://103.176.97.221:8082 | ID | 2631 | 3 | 69/235 |
| http://103.189.254.70:8080 | ID | 1328 | 3 | 16/144 |
| http://103.193.144.81:8080 | ID | 6415 | 3 | 23/112 |
| http://103.196.156.38:8080 | ID | 6291 | 3 | 6/11 |
| http://103.203.234.105:3127 | ID | 6727 | 3 | 24/96 |
| http://103.250.128.8:8082 | ID | 4533 | 3 | 32/128 |
| http://157.20.121.149:8080 | ID | 1224 | 3 | 8/16 |
| http://157.66.16.67:8758 | ID | 7735 | 3 | 26/97 |
| http://160.191.63.29:8080 | ID | 4290 | 3 | 17/100 |
| http://160.191.173.53:8080 | ID | 5683 | 3 | 20/92 |
| http://165.99.150.24:8080 | ID | 1307 | 3 | 3/3 |
| http://165.99.239.31:3125 | ID | 6423 | 3 | 8/41 |
| http://182.253.109.24:8080 | ID | 7612 | 3 | 3/3 |
| http://40.192.70.191:4980 | IN | 2131 | 3 | 44/97 |
| http://103.36.51.112:8080 | IN | 3225 | 3 | 4/9 |
| http://65.20.230.118:9090 | IQ | 7642 | 3 | 30/132 |
| http://15.152.38.117:48871 | JP | 4522 | 3 | 81/231 |
