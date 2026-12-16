# Proxy status

Generated 2026-12-16T08:59:03Z by `harvest.py`.

- **560** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1653** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24012** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 137/600 (23%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1218 |
| socks5 | 422 |
| socks4 | 13 |

| country | entries |
|---|---|
| ID | 354 |
| US | 149 |
| CO | 73 |
| MX | 73 |
| PH | 67 |
| RU | 62 |
| BR | 55 |
| IN | 44 |
| VE | 43 |
| TH | 39 |
| TR | 37 |
| VN | 37 |
| EC | 34 |
| PK | 34 |
| BD | 32 |
| KE | 29 |
| UA | 27 |
| CA | 23 |
| DO | 21 |
| ZA | 21 |
| AR | 19 |
| HK | 19 |
| JP | 18 |
| CN | 17 |
| AU | 16 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 57 | 57 | 7 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 66 | 66 | 18 | 2026-12-16 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 59 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 159 | 159 | 30 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 367 | 367 | 277 | 2026-12-16 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 597 | 597 | 196 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 853 | 853 | 170 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 974 | 974 | 384 | 2026-12-16 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1336 | 1336 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1441 | 1441 | 190 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1108 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1662 | 1662 | 1116 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1714 | 1714 | 704 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1592 | 2026-12-16 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6656 | 6656 | 5347 | 2026-12-16 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13002 | 13002 | 2542 | 2026-12-16 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 5062 | 123 | 233/252 |
| http://15.229.149.81:3128 | BR | 2102 | 35 | 118/162 |
| http://45.186.6.104:3128 | EC | 794 | 33 | 219/230 |
| http://15.229.149.81:1080 | BR | 1735 | 16 | 100/154 |
| http://16.28.101.55:2080 | ZA | 1951 | 16 | 75/192 |
| http://13.239.253.213:29050 | AU | 2502 | 15 | 53/164 |
| http://16.51.53.116:23517 | AU | 3008 | 15 | 69/168 |
| http://15.223.187.219:55865 | CA | 765 | 15 | 74/166 |
| http://51.85.44.162:31819 | IL | 1421 | 15 | 65/104 |
| http://3.26.199.107:1234 | AU | 2545 | 14 | 59/165 |
| http://13.239.253.213:3128 | AU | 3034 | 14 | 73/217 |
| http://51.16.4.39:1461 | IL | 1492 | 14 | 66/236 |
| http://43.202.114.177:7428 | KR | 2046 | 13 | 81/166 |
| http://78.14.19.3:3128 | MX | 1372 | 13 | 71/212 |
| http://13.215.184.250:3128 | SG | 1849 | 13 | 66/138 |
| http://16.174.124.173:425 | CA | 1245 | 12 | 66/220 |
| http://35.183.78.223:58093 | CA | 1416 | 12 | 65/150 |
| http://141.94.22.37:3128 | FR | 774 | 12 | 63/68 |
| http://203.86.122.227:3128 | HK | 4397 | 12 | 29/30 |
| http://43.207.113.167:7579 | JP | 3011 | 12 | 62/204 |
| http://20.98.234.24:8080 | US | 225 | 12 | 55/56 |
| http://43.198.78.37:9571 | HK | 2053 | 11 | 62/219 |
| http://3.26.199.107:9904 | AU | 2436 | 10 | 52/162 |
| http://16.26.208.68:18596 | AU | 4324 | 10 | 84/217 |
| http://16.51.5.77:16637 | AU | 3190 | 10 | 62/192 |
| http://16.51.53.116:8466 | AU | 3010 | 10 | 49/168 |
| http://18.230.23.72:25761 | BR | 2306 | 10 | 74/212 |
| http://18.230.23.72:26881 | BR | 2338 | 10 | 51/168 |
| http://18.157.159.247:13401 | DE | 754 | 10 | 62/212 |
| http://43.202.114.177:31192 | KR | 2220 | 10 | 61/162 |
| http://78.12.136.220:443 | MX | 1965 | 10 | 54/174 |
| http://78.12.246.160:3128 | MX | 2124 | 10 | 46/168 |
| http://78.12.246.160:9906 | MX | 2128 | 10 | 57/168 |
| http://16.51.5.77:58605 | AU | 2236 | 9 | 70/216 |
| http://18.157.159.247:23949 | DE | 889 | 8 | 39/136 |
| http://108.137.124.195:8998 | ID | 2591 | 8 | 68/211 |
| http://40.192.70.191:11223 | IN | 2420 | 8 | 42/96 |
| http://40.192.70.191:4980 | IN | 2256 | 8 | 32/82 |
| http://78.14.19.3:3125 | MX | 1280 | 8 | 41/112 |
| http://16.26.208.68:1256 | AU | 3458 | 7 | 51/192 |
| http://35.183.78.223:6666 | CA | 2336 | 7 | 52/148 |
| http://102.244.78.61:8085 | CM | 1461 | 7 | 106/142 |
| http://103.133.26.72:8080 | ID | 1853 | 7 | 119/178 |
| http://103.133.26.73:3128 | ID | 1435 | 7 | 136/230 |
| http://103.133.26.119:8080 | ID | 1733 | 7 | 103/162 |
| http://13.209.65.136:18108 | KR | 2591 | 7 | 50/150 |
| http://45.136.253.145:3128 | TH | 1165 | 7 | 44/56 |
| socks5://101.36.104.239:10808 | JP | 3478 | 7 | 205/252 |
| http://40.177.104.199:38213 | CA | 1640 | 6 | 53/174 |
| http://40.177.104.199:48086 | CA | 1019 | 6 | 70/219 |
| http://16.18.22.211:36560 | CH | 906 | 6 | 73/202 |
| http://16.18.22.211:9090 | CH | 1295 | 6 | 75/212 |
| http://51.94.221.175:1857 | ES | 2235 | 6 | 64/193 |
| http://108.137.124.195:8123 | ID | 2064 | 6 | 44/169 |
| http://51.17.99.135:2024 | IL | 1608 | 6 | 65/169 |
| http://54.198.140.56:4562 | US | 2982 | 6 | 50/151 |
| http://13.245.161.189:51292 | ZA | 3496 | 6 | 65/212 |
| http://3.26.98.202:40098 | AU | 6129 | 5 | 8/13 |
| http://16.174.124.173:4499 | CA | 1352 | 5 | 46/154 |
| http://51.85.44.162:8089 | IL | 1422 | 5 | 54/102 |
| http://13.209.65.136:34155 | KR | 2152 | 5 | 35/119 |
| http://78.12.136.220:54515 | MX | 3684 | 5 | 42/162 |
| http://18.144.86.139:26942 | US | 1802 | 5 | 40/160 |
| http://18.224.94.46:8084 | US | 1157 | 5 | 10/33 |
| http://13.245.161.189:8095 | ZA | 3040 | 5 | 36/169 |
| http://13.245.183.150:8182 | ZA | 2922 | 5 | 78/220 |
| http://18.231.126.121:15444 | BR | 1812 | 4 | 58/192 |
| http://18.231.126.121:54311 | BR | 1664 | 4 | 11/36 |
| http://18.231.214.206:14559 | BR | 2395 | 4 | 71/230 |
| http://18.231.214.206:443 | BR | 2147 | 4 | 42/168 |
| http://15.223.187.219:35507 | CA | 982 | 4 | 52/165 |
| http://35.183.29.62:8181 | CA | 1422 | 4 | 76/220 |
| http://56.112.93.245:32650 | CA | 2598 | 4 | 46/151 |
| http://56.112.93.245:8142 | CA | 2086 | 4 | 60/168 |
| http://20.235.56.94:8080 | IN | 1503 | 4 | 36/38 |
| http://43.216.197.62:24344 | MY | 2583 | 4 | 36/114 |
| http://43.216.197.62:26130 | MY | 3242 | 4 | 78/220 |
| http://47.129.105.10:56945 | SG | 2116 | 4 | 53/169 |
| http://47.129.105.10:6147 | SG | 2197 | 4 | 65/169 |
| http://18.144.86.139:23407 | US | 1066 | 4 | 54/216 |
| http://18.222.231.188:55985 | US | 1386 | 4 | 33/103 |
| http://34.229.190.39:33893 | US | 1047 | 4 | 51/193 |
| http://69.87.216.54:7989 | US | 397 | 4 | 104/197 |
| http://98.94.14.234:36508 | US | 984 | 4 | 58/212 |
| socks5://178.158.197.164:1080 | UA | 5249 | 4 | 7/8 |
| http://54.39.158.138:3128 | CA | 1463 | 3 | 9/18 |
| http://45.179.200.89:999 | CO | 1560 | 3 | 23/81 |
| http://158.180.35.21:8888 | DE | 1681 | 3 | 5/6 |
| http://38.44.17.142:999 | DO | 5367 | 3 | 29/44 |
| http://43.155.62.157:443 | HK | 3543 | 3 | 123/155 |
| http://45.198.20.166:8080 | ID | 2474 | 3 | 48/246 |
| http://103.176.96.32:8082 | ID | 2406 | 3 | 62/245 |
| http://187.172.50.220:999 | MX | 4281 | 3 | 9/12 |
| http://187.251.224.167:80 | MX | 4148 | 3 | 79/248 |
| http://126.209.124.147:8089 | PH | 6619 | 3 | 16/95 |
| http://180.191.122.190:8181 | PH | 3768 | 3 | 16/83 |
| http://56.228.13.15:443 | SE | 1175 | 3 | 64/166 |
| http://18.222.28.236:1256 | US | 984 | 3 | 52/124 |
| http://54.198.140.56:8049 | US | 806 | 3 | 10/25 |
| http://138.59.10.112:999 | VE | 4121 | 3 | 28/80 |
