# Proxy status

Generated 2026-12-01T09:04:36Z by `harvest.py`.

- **2164** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3452** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24672** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 183/600 (30%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2986 |
| socks5 | 438 |
| socks4 | 28 |

| country | entries |
|---|---|
| ID | 904 |
| ?? | 253 |
| CO | 176 |
| PH | 173 |
| MX | 123 |
| NL | 117 |
| US | 102 |
| CN | 96 |
| TH | 93 |
| RU | 92 |
| BR | 90 |
| PK | 84 |
| VE | 84 |
| IN | 82 |
| TR | 74 |
| BD | 67 |
| VN | 48 |
| EC | 46 |
| DE | 41 |
| EG | 41 |
| AR | 38 |
| DO | 37 |
| PE | 31 |
| SG | 31 |
| ZA | 29 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 3 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 130 | 130 | 17 | 2026-12-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 40 | 2026-12-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 52 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 241 | 241 | 70 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 290 | 290 | 61 | 2026-12-01 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 549 | 549 | 137 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 620 | 620 | 452 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 445 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1198 | 1198 | 231 | 2026-12-01 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1240 | 1240 | 53 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1427 | 1427 | 249 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1118 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1633 | 1633 | 759 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1793 | 1793 | 1035 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-01 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5921 | 5921 | 4785 | 2026-12-01 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12484 | 12484 | 2388 | 2026-12-01 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1082 | 95 | 205/224 |
| http://130.110.103.245:3128 | SA | 1473 | 70 | 206/224 |
| http://45.155.226.177:3128 | HK | 938 | 33 | 38/40 |
| http://20.98.234.24:8080 | US | 403 | 28 | 28/28 |
| socks5://69.55.49.177:38182 | US | 551 | 28 | 68/79 |
| http://103.237.102.191:11111 | DE | 798 | 27 | 211/224 |
| http://45.135.95.185:3128 | RU | 1533 | 22 | 22/22 |
| http://50.238.106.26:3128 | US | 428 | 20 | 20/20 |
| http://216.125.18.67:3128 | US | 1773 | 19 | 19/19 |
| http://129.153.97.250:9443 | US | 1294 | 16 | 16/16 |
| http://45.65.137.218:999 | CO | 5756 | 14 | 101/189 |
| http://172.104.210.252:1080 | US | 382 | 12 | 12/12 |
| http://20.235.56.94:8080 | IN | 1066 | 10 | 10/10 |
| http://43.155.62.157:443 | HK | 3159 | 9 | 106/127 |
| http://52.128.238.98:18080 | HK | 233 | 9 | 32/39 |
| http://103.130.61.61:8081 | ID | 2055 | 8 | 186/224 |
| socks5://37.18.73.60:5566 | RU | 1977 | 8 | 65/121 |
| http://15.229.149.81:1080 | BR | 3159 | 7 | 73/126 |
| http://15.229.149.81:3128 | BR | 2275 | 7 | 90/134 |
| http://201.28.86.18:61804 | BR | 4600 | 7 | 33/45 |
| http://102.244.78.61:8087 | CM | 1479 | 7 | 85/114 |
| http://154.59.56.72:999 | VE | 2006 | 7 | 136/183 |
| http://103.21.150.15:3128 | VN | 1003 | 7 | 19/36 |
| socks5://45.194.33.12:30001 | HK | 1670 | 7 | 46/100 |
| socks5://45.194.33.12:30002 | HK | 1325 | 7 | 44/68 |
| http://91.134.141.4:3128 | FR | 843 | 6 | 19/26 |
| http://141.94.22.37:3128 | FR | 827 | 6 | 37/40 |
| http://38.47.185.111:443 | ID | 6290 | 6 | 6/6 |
| http://38.7.23.105:999 | MX | 1355 | 6 | 14/29 |
| http://38.44.17.142:999 | DO | 779 | 5 | 13/16 |
| http://45.186.6.104:3128 | EC | 917 | 5 | 191/202 |
| http://177.234.217.92:999 | EC | 1719 | 5 | 49/73 |
| http://177.234.217.93:999 | EC | 4801 | 5 | 60/83 |
| http://41.196.16.231:1981 | EG | 1297 | 5 | 14/53 |
| http://45.240.232.62:8080 | EG | 1363 | 5 | 90/210 |
| http://38.199.88.1:999 | GT | 1820 | 5 | 26/44 |
| http://103.133.26.50:8080 | ID | 1153 | 5 | 89/125 |
| http://103.133.26.72:8080 | ID | 4190 | 5 | 96/150 |
| http://103.133.26.73:3128 | ID | 1203 | 5 | 113/202 |
| http://31.77.18.217:10000 | SE | 1975 | 5 | 5/5 |
| http://45.136.253.145:3128 | TH | 983 | 5 | 21/28 |
| http://69.87.216.54:7989 | US | 221 | 5 | 90/169 |
| socks4://5.252.155.29:1080 | DE | 5251 | 5 | 6/7 |
| socks5://123.58.219.171:10808 | HK | 916 | 5 | 165/224 |
| socks5://103.239.52.100:1080 | KH | 1384 | 5 | 43/199 |
| http://114.244.221.178:8888 | CN | 1532 | 4 | 79/147 |
| http://114.249.219.234:8888 | CN | 1409 | 4 | 14/20 |
| http://157.100.63.247:999 | EC | 1038 | 4 | 13/21 |
| http://41.128.77.76:1981 | EG | 1235 | 4 | 79/178 |
| http://78.40.211.252:3128 | FI | 962 | 4 | 6/12 |
| http://45.186.106.145:3128 | GT | 2442 | 4 | 25/57 |
| http://103.156.14.15:8080 | ID | 7083 | 4 | 30/157 |
| http://154.73.28.79:8080 | LY | 3334 | 4 | 47/218 |
| http://104.168.132.240:3128 | US | 458 | 4 | 4/4 |
| http://104.168.133.113:3128 | US | 453 | 4 | 4/4 |
| http://137.31.54.211:80 | US | 325 | 4 | 4/4 |
| http://137.31.55.10:80 | US | 246 | 4 | 4/4 |
| http://137.31.55.10:9443 | US | 238 | 4 | 4/4 |
| http://137.31.55.11:80 | US | 256 | 4 | 4/4 |
| http://137.31.55.11:9443 | US | 247 | 4 | 4/4 |
| http://137.31.55.106:80 | US | 259 | 4 | 4/4 |
| socks5://184.107.141.142:1080 | CA | 555 | 4 | 4/4 |
| socks5://45.77.27.98:10802 | JP | 6643 | 4 | 4/4 |
| socks5://43.155.143.227:1080 | KR | 783 | 4 | 11/14 |
| socks5://119.73.109.210:1080 | PK | 3002 | 4 | 32/108 |
| socks5://45.61.188.134:44499 | US | 615 | 4 | 101/191 |
| socks5://64.62.182.172:1080 | US | 2246 | 4 | 7/15 |
| http://168.194.34.196:9001 | AR | 2299 | 3 | 91/222 |
| http://18.230.23.72:25761 | BR | 5650 | 3 | 58/184 |
| http://45.161.128.36:8080 | BR | 2746 | 3 | 8/23 |
| http://138.94.236.71:8080 | BR | 3810 | 3 | 31/140 |
| http://168.194.248.18:8080 | BR | 5960 | 3 | 8/19 |
| http://167.249.28.73:999 | CL | 4505 | 3 | 27/144 |
| http://111.201.121.67:8888 | CN | 5789 | 3 | 3/3 |
| http://114.244.208.65:8888 | CN | 3331 | 3 | 10/12 |
| http://114.246.207.179:8888 | CN | 1503 | 3 | 15/26 |
| http://114.249.211.160:8888 | CN | 1443 | 3 | 5/8 |
| http://114.254.50.184:8888 | CN | 1385 | 3 | 14/24 |
| http://123.115.236.45:8888 | CN | 1553 | 3 | 6/7 |
| http://8.243.69.144:999 | CO | 6188 | 3 | 6/11 |
| http://38.188.247.12:999 | DO | 738 | 3 | 18/67 |
| http://177.234.217.83:999 | EC | 4818 | 3 | 45/71 |
| http://177.234.217.91:999 | EC | 3675 | 3 | 6/10 |
| http://41.33.89.100:1981 | EG | 1756 | 3 | 23/80 |
| http://41.33.203.238:1975 | EG | 5408 | 3 | 25/79 |
| http://41.65.103.168:8080 | EG | 2907 | 3 | 26/54 |
| http://45.245.208.180:8080 | EG | 4404 | 3 | 69/97 |
| http://197.164.101.11:1981 | EG | 2311 | 3 | 20/41 |
| http://197.164.101.14:1981 | EG | 1330 | 3 | 61/194 |
| http://15.217.107.97:45779 | ES | 1195 | 3 | 39/134 |
| http://213.171.212.110:8080 | GB | 1356 | 3 | 5/8 |
| http://9.154.247.186:8080 | ID | 5674 | 3 | 5/10 |
| http://36.66.130.147:8080 | ID | 6699 | 3 | 10/45 |
| http://38.211.24.130:8080 | ID | 2377 | 3 | 22/95 |
| http://45.198.32.223:8080 | ID | 1188 | 3 | 45/144 |
| http://103.125.174.83:8080 | ID | 7434 | 3 | 23/85 |
| http://103.147.135.32:8082 | ID | 5536 | 3 | 14/24 |
| http://103.156.75.49:8282 | ID | 2301 | 3 | 47/212 |
| http://103.179.218.14:8080 | ID | 2172 | 3 | 54/169 |
| http://103.193.144.223:8080 | ID | 5849 | 3 | 35/192 |
