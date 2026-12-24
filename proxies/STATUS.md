# Proxy status

Generated 2026-12-24T19:48:49Z by `harvest.py`.

- **1436** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3664** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25386** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 93/600 (16%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2810 |
| socks5 | 848 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 765 |
| ?? | 486 |
| US | 323 |
| PH | 155 |
| CO | 142 |
| MX | 141 |
| TH | 118 |
| BR | 105 |
| IN | 95 |
| TR | 92 |
| RU | 86 |
| BD | 85 |
| VE | 80 |
| UA | 60 |
| EC | 53 |
| KE | 44 |
| PK | 41 |
| PE | 39 |
| VN | 39 |
| CL | 34 |
| DO | 33 |
| ZA | 31 |
| CN | 30 |
| AR | 29 |
| KH | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 2 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 45 | 45 | 3 | 2026-12-24 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-24 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 43 | 2026-12-24 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 77 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 222 | 222 | 16 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 266 | 266 | 60 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 335 | 335 | 114 | 2026-12-24 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 437 | 437 | 339 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1294 | 1294 | 251 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1125 | 2026-12-24 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1750 | 1750 | 142 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1781 | 1781 | 153 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2128 | 2121 | 695 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2231 | 2224 | 1308 | 2026-12-24 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7686 | 7686 | 5964 | 2026-12-24 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14311 | 14304 | 2196 | 2026-12-24 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2778 | 52 | 135/179 |
| http://141.94.22.37:3128 | FR | 1400 | 29 | 80/85 |
| http://78.12.246.160:9906 | MX | 1134 | 27 | 74/185 |
| http://176.111.37.5:39811 | HK | 2478 | 14 | 249/269 |
| http://154.59.56.74:999 | VE | 3286 | 11 | 159/232 |
| http://154.59.56.76:999 | VE | 3320 | 9 | 161/229 |
| socks5://202.4.101.249:9090 | BD | 3785 | 9 | 34/87 |
| http://103.130.61.60:8081 | ID | 5243 | 8 | 8/8 |
| http://195.158.8.123:3128 | UZ | 2787 | 8 | 174/267 |
| http://38.188.247.12:999 | DO | 4009 | 7 | 46/112 |
| http://54.198.140.56:4562 | US | 1014 | 7 | 60/168 |
| http://16.174.124.173:425 | CA | 1845 | 6 | 82/237 |
| http://177.234.217.43:999 | EC | 4696 | 6 | 94/242 |
| http://85.137.245.60:8888 | HK | 1884 | 6 | 15/20 |
| http://78.14.19.3:3125 | MX | 2186 | 6 | 55/129 |
| http://78.14.19.3:3128 | MX | 1505 | 6 | 86/229 |
| http://16.26.208.68:18596 | AU | 2775 | 5 | 98/234 |
| http://103.76.46.131:8080 | BD | 4548 | 5 | 6/12 |
| http://40.177.104.199:38213 | CA | 7065 | 5 | 68/191 |
| http://40.177.104.199:48086 | CA | 5862 | 5 | 85/236 |
| http://102.244.78.61:8080 | CM | 1554 | 5 | 118/158 |
| http://102.244.78.61:8082 | CM | 1559 | 5 | 119/158 |
| http://102.244.78.61:8085 | CM | 1565 | 5 | 120/159 |
| http://102.244.78.61:8087 | CM | 1542 | 5 | 116/159 |
| http://102.244.78.61:8090 | CM | 1575 | 5 | 117/161 |
| http://131.221.42.249:4040 | CO | 7186 | 5 | 29/68 |
| http://103.211.103.170:3128 | HK | 789 | 5 | 5/5 |
| http://103.30.193.21:8080 | ID | 3537 | 5 | 5/5 |
| http://165.99.150.24:8080 | ID | 6338 | 5 | 5/5 |
| http://206.135.52.21:8080 | MX | 4389 | 5 | 12/33 |
| http://43.212.249.212:3128 | TW | 2047 | 5 | 5/5 |
| http://153.72.71.191:8080 | US | 768 | 5 | 5/5 |
| http://153.72.224.64:8080 | US | 1450 | 5 | 5/5 |
| socks5://46.175.184.20:1080 | UA | 4608 | 5 | 8/14 |
| http://13.239.253.213:3128 | AU | 2740 | 4 | 89/234 |
| http://15.223.187.219:55865 | CA | 985 | 4 | 90/183 |
| http://16.174.124.173:4499 | CA | 3787 | 4 | 58/171 |
| http://102.244.78.61:8081 | CM | 1541 | 4 | 114/155 |
| http://102.244.78.61:8083 | CM | 1581 | 4 | 121/157 |
| http://102.244.78.61:8084 | CM | 1582 | 4 | 112/157 |
| http://102.244.78.61:8086 | CM | 1576 | 4 | 112/157 |
| http://102.244.78.61:8088 | CM | 1604 | 4 | 116/157 |
| http://102.244.78.61:8089 | CM | 1575 | 4 | 115/157 |
| http://47.110.226.74:19991 | CN | 2515 | 4 | 110/267 |
| http://18.157.159.247:13401 | DE | 4851 | 4 | 75/229 |
| http://63.180.203.233:37086 | DE | 1241 | 4 | 83/229 |
| http://131.196.13.233:999 | EC | 2987 | 4 | 56/242 |
| http://177.234.217.92:999 | EC | 2608 | 4 | 79/118 |
| http://177.234.217.235:999 | EC | 3831 | 4 | 132/238 |
| http://43.198.78.37:48065 | HK | 3618 | 4 | 53/225 |
| http://43.229.254.221:8181 | ID | 4520 | 4 | 33/119 |
| http://103.88.90.30:8080 | ID | 6546 | 4 | 5/6 |
| http://103.171.12.2:8080 | IN | 6649 | 4 | 40/232 |
| http://13.208.246.143:30425 | JP | 1736 | 4 | 45/219 |
| http://13.208.246.143:46557 | JP | 1635 | 4 | 81/229 |
| http://43.207.113.167:4921 | JP | 3992 | 4 | 67/220 |
| http://43.207.113.167:7579 | JP | 4141 | 4 | 76/221 |
| http://13.209.65.136:18108 | KR | 2911 | 4 | 64/167 |
| http://45.174.242.147:999 | MX | 1738 | 4 | 32/120 |
| http://38.158.83.161:999 | PE | 6000 | 4 | 59/257 |
| http://119.63.130.153:8080 | PK | 6376 | 4 | 22/148 |
| http://47.129.105.10:56945 | SG | 1840 | 4 | 65/186 |
| http://47.129.105.10:6147 | SG | 1894 | 4 | 78/186 |
| http://3.231.160.150:7089 | US | 6268 | 4 | 59/233 |
| http://20.98.234.24:8080 | US | 454 | 4 | 71/73 |
| http://38.224.153.28:999 | VE | 2063 | 4 | 23/99 |
| http://13.245.183.150:31346 | ZA | 3862 | 4 | 51/186 |
| http://27.145.39.206:8080 | ?? | 4290 | 4 | 4/4 |
| http://103.161.16.194:60099 | ?? | 1522 | 4 | 4/4 |
| http://115.69.216.2:9911 | ?? | 2598 | 4 | 4/4 |
| http://153.72.71.191:8081 | ?? | 641 | 4 | 4/4 |
| socks5://3.112.2.13:10808 | JP | 7601 | 4 | 7/13 |
| socks5://124.41.252.82:1080 | NP | 6333 | 4 | 6/14 |
| socks5://57.128.231.218:1005 | PL | 3849 | 4 | 6/15 |
| socks5://57.128.231.218:1006 | PL | 1495 | 4 | 5/13 |
| socks5://57.128.231.218:1007 | PL | 6757 | 4 | 5/13 |
| socks5://57.128.231.218:1008 | PL | 1980 | 4 | 5/13 |
| socks5://57.128.231.218:1009 | PL | 1436 | 4 | 6/14 |
| socks5://78.154.184.205:1080 | UA | 3740 | 4 | 6/7 |
| socks5://176.122.117.24:1080 | UA | 4929 | 4 | 8/13 |
| http://200.110.218.12:999 | AR | 4139 | 3 | 32/177 |
| http://18.230.23.72:25761 | BR | 2175 | 3 | 89/229 |
| http://181.119.67.133:999 | CO | 2368 | 3 | 42/198 |
| http://181.143.145.98:8080 | CO | 6219 | 3 | 46/264 |
| http://191.102.68.203:999 | CO | 5688 | 3 | 4/6 |
| http://45.4.202.147:999 | EC | 7373 | 3 | 46/251 |
| http://84.36.141.180:1981 | EG | 4568 | 3 | 59/220 |
| http://80.78.128.94:8080 | ES | 3732 | 3 | 46/258 |
| http://43.198.78.37:9571 | HK | 4514 | 3 | 75/236 |
| http://103.157.78.63:8080 | ID | 5521 | 3 | 33/100 |
| http://103.178.3.253:8818 | ID | 6296 | 3 | 45/222 |
| http://113.192.48.219:8080 | ID | 4461 | 3 | 5/12 |
| http://119.82.242.8:8080 | ID | 5269 | 3 | 4/6 |
| http://202.47.188.205:1111 | ID | 2709 | 3 | 19/109 |
| http://78.12.246.160:3128 | MX | 1137 | 3 | 62/185 |
| http://89.213.106.98:999 | MX | 3371 | 3 | 33/163 |
| http://122.53.48.41:8080 | PH | 6618 | 3 | 51/191 |
| http://202.166.175.203:8080 | PK | 1825 | 3 | 11/50 |
| http://89.175.174.212:8080 | RU | 5296 | 3 | 9/69 |
| http://94.73.239.124:55443 | RU | 4408 | 3 | 7/25 |
