# Proxy status

Generated 2026-12-16T06:33:03Z by `harvest.py`.

- **1124** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1826** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24248** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 111/600 (18%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1395 |
| socks5 | 427 |
| socks4 | 4 |

| country | entries |
|---|---|
| ID | 370 |
| US | 146 |
| ?? | 139 |
| MX | 79 |
| CO | 78 |
| PH | 71 |
| RU | 54 |
| BR | 53 |
| IN | 50 |
| VE | 45 |
| TR | 42 |
| BD | 38 |
| TH | 37 |
| EC | 36 |
| KE | 27 |
| ZA | 25 |
| DO | 23 |
| PK | 23 |
| AR | 22 |
| CA | 22 |
| UA | 22 |
| VN | 22 |
| AU | 21 |
| HK | 19 |
| CN | 18 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 58 | 58 | 17 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 81 | 81 | 19 | 2026-12-16 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-16 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 176 | 176 | 50 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 327 | 327 | 241 | 2026-12-16 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-16 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-16 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-16 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 827 | 827 | 253 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 944 | 944 | 385 | 2026-12-16 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 965 | 965 | 214 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1107 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1686 | 1686 | 180 | 2026-12-16 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1723 | 1723 | 295 | 2026-12-16 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1902 | 1902 | 1347 | 2026-12-16 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2023 | 2023 | 712 | 2026-12-16 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6656 | 6656 | 5331 | 2026-12-16 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13002 | 13002 | 2352 | 2026-12-16 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1068 | 122 | 232/251 |
| http://15.229.149.81:3128 | BR | 2107 | 34 | 117/161 |
| http://45.186.6.104:3128 | EC | 874 | 32 | 218/229 |
| socks5://101.36.104.46:10808 | JP | 3689 | 27 | 209/251 |
| http://15.229.149.81:1080 | BR | 2203 | 15 | 99/153 |
| http://16.28.101.55:2080 | ZA | 2307 | 15 | 74/191 |
| http://13.239.253.213:29050 | AU | 2224 | 14 | 52/163 |
| http://16.51.53.116:23517 | AU | 2480 | 14 | 68/167 |
| http://15.223.187.219:55865 | CA | 1095 | 14 | 73/165 |
| http://51.85.44.162:31819 | IL | 1714 | 14 | 64/103 |
| http://3.26.199.107:1234 | AU | 2173 | 13 | 58/164 |
| http://13.239.253.213:3128 | AU | 2171 | 13 | 72/216 |
| http://51.16.4.39:1461 | IL | 1802 | 13 | 65/235 |
| http://16.28.101.55:8480 | ZA | 3118 | 13 | 54/168 |
| http://43.202.114.177:7428 | KR | 1872 | 12 | 80/165 |
| http://78.14.19.3:3128 | MX | 1128 | 12 | 70/211 |
| http://13.215.184.250:3128 | SG | 1825 | 12 | 65/137 |
| http://16.174.124.173:425 | CA | 1075 | 11 | 65/219 |
| http://35.183.78.223:58093 | CA | 1022 | 11 | 64/149 |
| http://141.94.22.37:3128 | FR | 784 | 11 | 62/67 |
| http://203.86.122.227:3128 | HK | 1203 | 11 | 28/29 |
| http://43.207.113.167:7579 | JP | 1508 | 11 | 61/203 |
| http://20.98.234.24:8080 | US | 421 | 11 | 54/55 |
| http://43.198.78.37:9571 | HK | 1666 | 10 | 61/218 |
| http://15.152.38.117:48871 | JP | 1917 | 10 | 68/215 |
| http://3.26.199.107:9904 | AU | 2029 | 9 | 51/161 |
| http://16.26.208.68:18596 | AU | 3160 | 9 | 83/216 |
| http://16.51.5.77:16637 | AU | 3307 | 9 | 61/191 |
| http://16.51.53.116:8466 | AU | 2311 | 9 | 48/167 |
| http://18.230.23.72:25761 | BR | 1895 | 9 | 73/211 |
| http://18.230.23.72:26881 | BR | 2907 | 9 | 50/167 |
| http://18.157.159.247:13401 | DE | 1184 | 9 | 61/211 |
| http://43.207.113.167:4921 | JP | 1693 | 9 | 55/202 |
| http://43.202.114.177:31192 | KR | 2044 | 9 | 60/161 |
| http://78.12.136.220:443 | MX | 1698 | 9 | 53/173 |
| http://78.12.246.160:3128 | MX | 1586 | 9 | 45/167 |
| http://78.12.246.160:9906 | MX | 1591 | 9 | 56/167 |
| http://16.51.5.77:58605 | AU | 2293 | 8 | 69/215 |
| http://51.17.99.116:40013 | IL | 1636 | 8 | 58/139 |
| http://16.176.232.186:1222 | AU | 2417 | 7 | 62/167 |
| http://18.157.159.247:23949 | DE | 952 | 7 | 38/135 |
| http://108.137.124.195:8998 | ID | 1981 | 7 | 67/210 |
| http://40.192.70.191:11223 | IN | 2183 | 7 | 41/95 |
| http://40.192.70.191:4980 | IN | 1928 | 7 | 31/81 |
| http://78.14.19.3:3125 | MX | 2499 | 7 | 40/111 |
| http://16.26.208.68:1256 | AU | 2500 | 6 | 50/191 |
| http://16.176.232.186:6547 | AU | 2438 | 6 | 45/163 |
| http://35.183.78.223:6666 | CA | 1062 | 6 | 51/147 |
| http://102.244.78.61:8083 | CM | 1419 | 6 | 109/139 |
| http://102.244.78.61:8085 | CM | 1410 | 6 | 105/141 |
| http://102.244.78.61:8086 | CM | 1416 | 6 | 101/139 |
| http://103.133.26.72:8080 | ID | 1137 | 6 | 118/177 |
| http://103.133.26.73:3128 | ID | 1809 | 6 | 135/229 |
| http://103.133.26.119:8080 | ID | 1495 | 6 | 102/161 |
| http://13.209.65.136:18108 | KR | 2038 | 6 | 49/149 |
| http://45.136.253.145:3128 | TH | 988 | 6 | 43/55 |
| socks5://101.36.104.239:10808 | JP | 816 | 6 | 204/251 |
| http://3.26.98.202:34927 | AU | 2048 | 5 | 11/14 |
| http://3.96.141.200:8084 | CA | 4850 | 5 | 28/77 |
| http://40.177.104.199:38213 | CA | 1394 | 5 | 52/173 |
| http://40.177.104.199:48086 | CA | 1126 | 5 | 69/218 |
| http://56.112.92.32:4904 | CA | 1391 | 5 | 53/161 |
| http://16.18.22.211:36560 | CH | 1099 | 5 | 72/201 |
| http://16.18.22.211:9090 | CH | 2025 | 5 | 74/211 |
| http://102.244.78.61:8084 | CM | 1408 | 5 | 102/139 |
| http://102.244.78.61:8088 | CM | 1413 | 5 | 104/139 |
| http://102.244.78.61:8089 | CM | 1403 | 5 | 103/139 |
| http://15.217.214.40:41371 | ES | 1430 | 5 | 66/215 |
| http://51.94.221.175:1857 | ES | 1180 | 5 | 63/192 |
| http://108.137.124.195:8123 | ID | 1900 | 5 | 43/168 |
| http://51.17.99.135:2024 | IL | 1596 | 5 | 64/168 |
| http://54.198.140.56:4562 | US | 926 | 5 | 49/150 |
| http://13.245.161.189:51292 | ZA | 2984 | 5 | 64/211 |
| http://3.26.98.202:40098 | AU | 2382 | 4 | 7/12 |
| http://16.174.124.173:4499 | CA | 1525 | 4 | 45/153 |
| http://56.112.92.32:11980 | CA | 1638 | 4 | 40/161 |
| http://51.85.44.162:8089 | IL | 1676 | 4 | 53/101 |
| http://13.209.65.136:34155 | KR | 1870 | 4 | 34/118 |
| http://78.12.136.220:54515 | MX | 1208 | 4 | 41/161 |
| http://18.144.86.139:26942 | US | 1190 | 4 | 39/159 |
| http://18.224.94.46:8084 | US | 958 | 4 | 9/32 |
| http://13.245.161.189:8095 | ZA | 3313 | 4 | 35/168 |
| http://13.245.183.150:8182 | ZA | 2917 | 4 | 77/219 |
| http://103.138.145.130:8090 | BD | 7432 | 3 | 5/18 |
| http://18.231.126.121:15444 | BR | 2690 | 3 | 57/191 |
| http://18.231.126.121:54311 | BR | 2111 | 3 | 10/35 |
| http://18.231.214.206:14559 | BR | 2322 | 3 | 70/229 |
| http://18.231.214.206:443 | BR | 2246 | 3 | 41/167 |
| http://15.223.187.219:35507 | CA | 1129 | 3 | 51/164 |
| http://35.183.29.62:8181 | CA | 1276 | 3 | 75/219 |
| http://56.112.93.245:32650 | CA | 1231 | 3 | 45/150 |
| http://56.112.93.245:8142 | CA | 1418 | 3 | 59/167 |
| http://108.131.152.118:10000 | IE | 1875 | 3 | 62/216 |
| http://108.131.152.118:2996 | IE | 1792 | 3 | 40/211 |
| http://20.235.56.94:8080 | IN | 1063 | 3 | 35/37 |
| http://43.216.197.62:24344 | MY | 1706 | 3 | 35/113 |
| http://43.216.197.62:26130 | MY | 1836 | 3 | 77/219 |
| http://47.129.105.10:56945 | SG | 1815 | 3 | 52/168 |
| http://47.129.105.10:6147 | SG | 1902 | 3 | 64/168 |
| http://125.27.141.50:8080 | TH | 1219 | 3 | 4/16 |
