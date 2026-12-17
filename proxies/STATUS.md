# Proxy status

Generated 2026-12-17T23:03:05Z by `harvest.py`.

- **988** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2649** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24480** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 115/600 (19%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2176 |
| socks5 | 467 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 702 |
| US | 191 |
| CO | 138 |
| MX | 123 |
| PH | 115 |
| TH | 86 |
| BD | 78 |
| BR | 78 |
| TR | 77 |
| IN | 68 |
| VE | 64 |
| RU | 59 |
| PK | 51 |
| EC | 43 |
| AR | 38 |
| UA | 37 |
| VN | 36 |
| DO | 32 |
| PE | 30 |
| CA | 27 |
| HK | 27 |
| JP | 25 |
| KE | 25 |
| AU | 24 |
| ZA | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 109 | 109 | 16 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 120 | 120 | 34 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 55 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 211 | 211 | 41 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-17 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 451 | 451 | 343 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 704 | 704 | 26 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 943 | 943 | 356 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1102 | 2026-12-17 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1717 | 1717 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1784 | 1784 | 184 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1588 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1919 | 1919 | 410 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2074 | 2074 | 746 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2389 | 2389 | 1410 | 2026-12-17 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7065 | 7065 | 5561 | 2026-12-17 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13680 | 13680 | 2305 | 2026-12-17 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2012 | 39 | 122/166 |
| http://45.186.6.104:3128 | EC | 601 | 37 | 223/234 |
| http://15.229.149.81:1080 | BR | 1564 | 20 | 104/158 |
| http://16.28.101.55:2080 | ZA | 3145 | 20 | 79/196 |
| http://16.51.53.116:23517 | AU | 3223 | 19 | 73/172 |
| http://15.223.187.219:55865 | CA | 741 | 19 | 78/170 |
| http://51.85.44.162:31819 | IL | 1374 | 19 | 69/108 |
| http://3.26.199.107:1234 | AU | 2672 | 18 | 63/169 |
| http://13.239.253.213:3128 | AU | 3146 | 18 | 77/221 |
| http://51.16.4.39:1461 | IL | 1414 | 18 | 70/240 |
| http://78.14.19.3:3128 | MX | 1428 | 17 | 75/216 |
| http://13.215.184.250:3128 | SG | 2562 | 17 | 70/142 |
| http://16.174.124.173:425 | CA | 1386 | 16 | 70/224 |
| http://35.183.78.223:58093 | CA | 890 | 16 | 69/154 |
| http://141.94.22.37:3128 | FR | 496 | 16 | 67/72 |
| http://203.86.122.227:3128 | HK | 1303 | 16 | 33/34 |
| http://43.207.113.167:7579 | JP | 2173 | 16 | 66/208 |
| http://20.98.234.24:8080 | US | 115 | 16 | 59/60 |
| http://43.198.78.37:9571 | HK | 2051 | 15 | 66/223 |
| http://16.26.208.68:18596 | AU | 2834 | 14 | 88/221 |
| http://16.51.5.77:16637 | AU | 2795 | 14 | 66/196 |
| http://18.230.23.72:25761 | BR | 1553 | 14 | 78/216 |
| http://18.157.159.247:13401 | DE | 959 | 14 | 66/216 |
| http://43.202.114.177:31192 | KR | 2103 | 14 | 65/166 |
| http://78.12.136.220:443 | MX | 1439 | 14 | 58/178 |
| http://78.12.246.160:3128 | MX | 1248 | 14 | 50/172 |
| http://78.12.246.160:9906 | MX | 1251 | 14 | 61/172 |
| http://16.51.5.77:58605 | AU | 2471 | 13 | 74/220 |
| http://108.137.124.195:8998 | ID | 2188 | 12 | 72/215 |
| http://40.192.70.191:11223 | IN | 2355 | 12 | 46/100 |
| http://40.192.70.191:4980 | IN | 2243 | 12 | 36/86 |
| http://78.14.19.3:3125 | MX | 1215 | 12 | 45/116 |
| http://35.183.78.223:6666 | CA | 810 | 11 | 56/152 |
| http://103.133.26.72:8080 | ID | 1475 | 11 | 123/182 |
| http://103.133.26.73:3128 | ID | 1589 | 11 | 140/234 |
| http://103.133.26.119:8080 | ID | 1844 | 11 | 107/166 |
| http://13.209.65.136:18108 | KR | 2246 | 11 | 54/154 |
| http://45.136.253.145:3128 | TH | 1282 | 11 | 48/60 |
| http://40.177.104.199:38213 | CA | 1167 | 10 | 57/178 |
| http://40.177.104.199:48086 | CA | 1082 | 10 | 74/223 |
| http://51.85.44.162:8089 | IL | 1280 | 9 | 58/106 |
| http://13.245.183.150:8182 | ZA | 2363 | 9 | 82/224 |
| http://18.231.126.121:15444 | BR | 1720 | 8 | 62/196 |
| http://35.183.29.62:8181 | CA | 1962 | 8 | 80/224 |
| http://56.112.93.245:8142 | CA | 1424 | 8 | 64/172 |
| http://43.216.197.62:26130 | MY | 2336 | 8 | 82/224 |
| http://47.129.105.10:56945 | SG | 2253 | 8 | 57/173 |
| http://47.129.105.10:6147 | SG | 2285 | 8 | 69/173 |
| http://18.144.86.139:23407 | US | 1437 | 8 | 58/220 |
| http://217.52.247.87:1976 | EG | 5058 | 6 | 6/6 |
| http://43.198.78.37:48065 | HK | 2872 | 6 | 45/212 |
| http://103.130.61.61:8081 | ID | 4111 | 6 | 205/256 |
| http://177.234.217.93:999 | EC | 1961 | 5 | 78/115 |
| http://51.94.221.175:44704 | ES | 846 | 5 | 8/37 |
| http://13.208.246.143:46557 | JP | 2877 | 5 | 72/216 |
| http://45.65.138.48:999 | CO | 3669 | 4 | 140/256 |
| http://186.96.111.214:999 | CO | 6289 | 4 | 123/245 |
| http://177.234.217.92:999 | EC | 2845 | 4 | 69/105 |
| http://41.196.16.233:1976 | EG | 1139 | 4 | 5/6 |
| http://15.217.107.97:45779 | ES | 1535 | 4 | 54/166 |
| http://15.217.214.40:41371 | ES | 1549 | 4 | 70/220 |
| http://103.124.136.70:8080 | ID | 2546 | 4 | 21/79 |
| http://103.179.253.43:8181 | ID | 5534 | 4 | 38/171 |
| http://51.17.99.116:37158 | IL | 1263 | 4 | 55/142 |
| http://51.17.99.116:40013 | IL | 1203 | 4 | 62/144 |
| http://15.152.38.117:48871 | JP | 2536 | 4 | 72/220 |
| http://15.152.38.117:5773 | JP | 2486 | 4 | 46/196 |
| http://43.207.113.167:4921 | JP | 1981 | 4 | 59/207 |
| http://116.80.93.161:3172 | JP | 4930 | 4 | 4/4 |
| http://49.156.44.117:8080 | KH | 2980 | 4 | 17/99 |
| http://187.245.214.245:999 | MX | 6573 | 4 | 12/16 |
| http://3.231.160.150:41552 | US | 761 | 4 | 21/87 |
| http://44.200.234.67:17046 | US | 1085 | 4 | 60/216 |
| http://38.172.160.16:999 | VE | 4251 | 4 | 120/207 |
| http://16.28.101.55:8480 | ZA | 2548 | 4 | 58/173 |
| socks5://101.36.104.46:10808 | JP | 2169 | 4 | 213/256 |
| socks5://160.119.151.50:1080 | UG | 3647 | 4 | 4/4 |
| http://103.146.54.6:8080 | BD | 3155 | 3 | 13/56 |
| http://18.230.23.72:26881 | BR | 1791 | 3 | 54/172 |
| http://56.112.92.32:11980 | CA | 1433 | 3 | 43/166 |
| http://56.112.92.32:4904 | CA | 1489 | 3 | 56/166 |
| http://56.112.93.245:32650 | CA | 2055 | 3 | 49/155 |
| http://45.65.137.218:999 | CO | 2688 | 3 | 127/221 |
| http://190.12.150.244:999 | EC | 4447 | 3 | 189/252 |
| http://34.105.252.3:3128 | GB | 2598 | 3 | 77/138 |
| http://45.198.20.166:8080 | ID | 7337 | 3 | 51/250 |
| http://103.66.47.87:8080 | ID | 2518 | 3 | 6/41 |
| http://103.124.138.149:8080 | ID | 6183 | 3 | 37/202 |
| http://103.124.139.170:8080 | ID | 6677 | 3 | 29/156 |
| http://103.165.128.171:8080 | ID | 3178 | 3 | 3/3 |
| http://103.173.138.225:8080 | ID | 5407 | 3 | 38/89 |
| http://103.175.238.206:8082 | ID | 7993 | 3 | 52/193 |
| http://116.80.96.95:3172 | JP | 2887 | 3 | 4/7 |
| http://78.12.136.220:54515 | MX | 2322 | 3 | 45/166 |
| http://126.209.105.226:5050 | PH | 6403 | 3 | 24/132 |
| http://180.191.143.6:8085 | PH | 6691 | 3 | 18/55 |
| http://103.253.18.6:8080 | PK | 5017 | 3 | 35/166 |
| http://18.222.231.188:9999 | US | 914 | 3 | 11/39 |
| http://44.200.234.67:8097 | US | 895 | 3 | 10/30 |
| http://54.198.140.56:8049 | US | 911 | 3 | 13/29 |
