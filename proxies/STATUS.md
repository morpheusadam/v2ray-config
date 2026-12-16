# Proxy status

Generated 2026-12-16T21:45:15Z by `harvest.py`.

- **1482** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2360** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24399** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 168/600 (28%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1855 |
| socks5 | 481 |
| socks4 | 24 |

| country | entries |
|---|---|
| ID | 601 |
| US | 254 |
| CO | 102 |
| PH | 101 |
| MX | 90 |
| TH | 78 |
| IN | 69 |
| BR | 63 |
| VN | 62 |
| RU | 57 |
| VE | 56 |
| TR | 51 |
| BD | 50 |
| EC | 44 |
| PK | 37 |
| UA | 29 |
| AR | 28 |
| KE | 28 |
| DO | 25 |
| HK | 23 |
| ZA | 23 |
| AU | 22 |
| CN | 22 |
| JP | 22 |
| CL | 21 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 69 | 69 | 15 | 2026-12-16 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 70 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 164 | 164 | 26 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 226 | 226 | 86 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 344 | 344 | 261 | 2026-12-16 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 992 | 992 | 331 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1002 | 1002 | 451 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1463 | 1463 | 414 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1108 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1687 | 1687 | 162 | 2026-12-16 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1717 | 1717 | 71 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1590 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2043 | 2043 | 707 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2110 | 2110 | 1374 | 2026-12-16 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6695 | 6695 | 5363 | 2026-12-16 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12458 | 12458 | 2257 | 2026-12-16 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1773 | 124 | 234/253 |
| http://15.229.149.81:3128 | BR | 2335 | 36 | 119/163 |
| http://45.186.6.104:3128 | EC | 799 | 34 | 220/231 |
| http://15.229.149.81:1080 | BR | 2359 | 17 | 101/155 |
| http://16.28.101.55:2080 | ZA | 2643 | 17 | 76/193 |
| http://13.239.253.213:29050 | AU | 1943 | 16 | 54/165 |
| http://16.51.53.116:23517 | AU | 2786 | 16 | 70/169 |
| http://15.223.187.219:55865 | CA | 1281 | 16 | 75/167 |
| http://51.85.44.162:31819 | IL | 1456 | 16 | 66/105 |
| http://3.26.199.107:1234 | AU | 2061 | 15 | 60/166 |
| http://13.239.253.213:3128 | AU | 2200 | 15 | 74/218 |
| http://51.16.4.39:1461 | IL | 2537 | 15 | 67/237 |
| http://43.202.114.177:7428 | KR | 1956 | 14 | 82/167 |
| http://78.14.19.3:3128 | MX | 1225 | 14 | 72/213 |
| http://13.215.184.250:3128 | SG | 2602 | 14 | 67/139 |
| http://16.174.124.173:425 | CA | 2005 | 13 | 67/221 |
| http://35.183.78.223:58093 | CA | 1407 | 13 | 66/151 |
| http://141.94.22.37:3128 | FR | 766 | 13 | 64/69 |
| http://203.86.122.227:3128 | HK | 1577 | 13 | 30/31 |
| http://43.207.113.167:7579 | JP | 2230 | 13 | 63/205 |
| http://20.98.234.24:8080 | US | 376 | 13 | 56/57 |
| http://43.198.78.37:9571 | HK | 1827 | 12 | 63/220 |
| http://3.26.199.107:9904 | AU | 1908 | 11 | 53/163 |
| http://16.26.208.68:18596 | AU | 3098 | 11 | 85/218 |
| http://16.51.5.77:16637 | AU | 2983 | 11 | 63/193 |
| http://16.51.53.116:8466 | AU | 2388 | 11 | 50/169 |
| http://18.230.23.72:25761 | BR | 2186 | 11 | 75/213 |
| http://18.157.159.247:13401 | DE | 1930 | 11 | 63/213 |
| http://43.202.114.177:31192 | KR | 1712 | 11 | 62/163 |
| http://78.12.136.220:443 | MX | 1527 | 11 | 55/175 |
| http://78.12.246.160:3128 | MX | 1619 | 11 | 47/169 |
| http://78.12.246.160:9906 | MX | 1441 | 11 | 58/169 |
| http://16.51.5.77:58605 | AU | 2805 | 10 | 71/217 |
| http://18.157.159.247:23949 | DE | 1006 | 9 | 40/137 |
| http://108.137.124.195:8998 | ID | 1906 | 9 | 69/212 |
| http://40.192.70.191:11223 | IN | 2843 | 9 | 43/97 |
| http://40.192.70.191:4980 | IN | 1905 | 9 | 33/83 |
| http://78.14.19.3:3125 | MX | 1312 | 9 | 42/113 |
| http://35.183.78.223:6666 | CA | 1122 | 8 | 53/149 |
| http://102.244.78.61:8085 | CM | 1418 | 8 | 107/143 |
| http://103.133.26.72:8080 | ID | 1184 | 8 | 120/179 |
| http://103.133.26.73:3128 | ID | 1261 | 8 | 137/231 |
| http://103.133.26.119:8080 | ID | 1598 | 8 | 104/163 |
| http://13.209.65.136:18108 | KR | 1723 | 8 | 51/151 |
| http://45.136.253.145:3128 | TH | 1022 | 8 | 45/57 |
| socks5://101.36.104.239:10808 | JP | 1187 | 8 | 206/253 |
| http://40.177.104.199:38213 | CA | 1555 | 7 | 54/175 |
| http://40.177.104.199:48086 | CA | 1557 | 7 | 71/220 |
| http://16.18.22.211:36560 | CH | 1412 | 7 | 74/203 |
| http://16.18.22.211:9090 | CH | 2230 | 7 | 76/213 |
| http://51.94.221.175:1857 | ES | 1357 | 7 | 65/194 |
| http://108.137.124.195:8123 | ID | 2064 | 7 | 45/170 |
| http://51.17.99.135:2024 | IL | 1818 | 7 | 66/170 |
| http://54.198.140.56:4562 | US | 1857 | 7 | 51/152 |
| http://13.245.161.189:51292 | ZA | 3275 | 7 | 66/213 |
| http://3.26.98.202:40098 | AU | 3702 | 6 | 9/14 |
| http://16.174.124.173:4499 | CA | 1757 | 6 | 47/155 |
| http://51.85.44.162:8089 | IL | 1503 | 6 | 55/103 |
| http://13.209.65.136:34155 | KR | 2069 | 6 | 36/120 |
| http://18.144.86.139:26942 | US | 1615 | 6 | 41/161 |
| http://13.245.183.150:8182 | ZA | 2309 | 6 | 79/221 |
| http://18.231.126.121:15444 | BR | 2069 | 5 | 59/193 |
| http://18.231.126.121:54311 | BR | 2525 | 5 | 12/37 |
| http://18.231.214.206:443 | BR | 2806 | 5 | 43/169 |
| http://15.223.187.219:35507 | CA | 1001 | 5 | 53/166 |
| http://35.183.29.62:8181 | CA | 1130 | 5 | 77/221 |
| http://56.112.93.245:8142 | CA | 3525 | 5 | 61/169 |
| http://20.235.56.94:8080 | IN | 1105 | 5 | 37/39 |
| http://43.216.197.62:24344 | MY | 1737 | 5 | 37/115 |
| http://43.216.197.62:26130 | MY | 2089 | 5 | 79/221 |
| http://47.129.105.10:56945 | SG | 2068 | 5 | 54/170 |
| http://47.129.105.10:6147 | SG | 1771 | 5 | 66/170 |
| http://18.144.86.139:23407 | US | 1205 | 5 | 55/217 |
| http://34.229.190.39:33893 | US | 962 | 5 | 52/194 |
| http://69.87.216.54:7989 | US | 29 | 5 | 105/198 |
| http://98.94.14.234:36508 | US | 1969 | 5 | 59/213 |
| http://54.39.158.138:3128 | CA | 2195 | 4 | 10/19 |
| http://158.180.35.21:8888 | DE | 4703 | 4 | 6/7 |
| http://43.155.62.157:443 | HK | 3058 | 4 | 124/156 |
| http://103.176.96.32:8082 | ID | 1254 | 4 | 63/246 |
| http://187.172.50.220:999 | MX | 791 | 4 | 10/13 |
| http://187.251.224.167:80 | MX | 6163 | 4 | 80/249 |
| http://56.228.13.15:443 | SE | 1377 | 4 | 65/167 |
| socks5://46.37.59.97:1080 | GB | 6215 | 4 | 24/67 |
| socks5://45.61.188.134:44499 | US | 614 | 4 | 118/220 |
| http://177.177.58.79:8080 | BR | 5115 | 3 | 6/20 |
| http://185.191.239.248:3128 | CH | 2165 | 3 | 167/252 |
| http://101.251.204.174:8080 | CN | 1745 | 3 | 124/239 |
| http://177.73.155.246:999 | CO | 6864 | 3 | 39/252 |
| http://197.164.101.10:1981 | EG | 6279 | 3 | 28/80 |
| http://197.164.101.11:1981 | EG | 7784 | 3 | 34/70 |
| http://197.164.101.14:1976 | EG | 5234 | 3 | 83/225 |
| http://217.52.247.87:1976 | EG | 1294 | 3 | 3/3 |
| http://217.52.247.87:1981 | EG | 1285 | 3 | 3/3 |
| http://18.175.170.244:23666 | GB | 1672 | 3 | 57/165 |
| http://43.198.78.37:48065 | HK | 1811 | 3 | 42/209 |
| http://179.49.113.230:999 | HN | 4416 | 3 | 48/184 |
| http://15.232.45.244:3127 | ID | 2186 | 3 | 63/213 |
| http://15.232.45.244:38353 | ID | 2276 | 3 | 51/208 |
| http://45.123.142.84:1111 | ID | 3762 | 3 | 41/244 |
