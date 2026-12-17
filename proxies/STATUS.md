# Proxy status

Generated 2026-12-17T18:26:13Z by `harvest.py`.

- **1287** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2913** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24092** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 148/600 (25%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2369 |
| socks5 | 531 |
| socks4 | 13 |

| country | entries |
|---|---|
| ID | 782 |
| US | 269 |
| ?? | 146 |
| CO | 128 |
| PH | 127 |
| MX | 126 |
| TH | 90 |
| BR | 77 |
| IN | 73 |
| TR | 73 |
| BD | 72 |
| VE | 66 |
| RU | 50 |
| PK | 48 |
| VN | 48 |
| EC | 41 |
| AR | 36 |
| PE | 32 |
| DO | 30 |
| UA | 29 |
| CA | 25 |
| HK | 25 |
| KE | 25 |
| ZA | 25 |
| CL | 23 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 9 | 9 | 2 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 59 | 59 | 20 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 67 | 67 | 12 | 2026-12-17 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 74 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 184 | 184 | 56 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 296 | 296 | 213 | 2026-12-17 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 579 | 579 | 159 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 936 | 936 | 417 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 1038 | 1038 | 213 | 2026-12-17 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1364 | 1364 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1439 | 1439 | 200 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1584 | 1584 | 1126 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1108 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1715 | 1715 | 722 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1592 | 2026-12-17 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7011 | 7011 | 5525 | 2026-12-17 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12786 | 12786 | 2340 | 2026-12-17 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2485 | 38 | 121/165 |
| http://45.186.6.104:3128 | EC | 725 | 36 | 222/233 |
| http://15.229.149.81:1080 | BR | 2203 | 19 | 103/157 |
| http://16.28.101.55:2080 | ZA | 2020 | 19 | 78/195 |
| http://13.239.253.213:29050 | AU | 2316 | 18 | 56/167 |
| http://16.51.53.116:23517 | AU | 2679 | 18 | 72/171 |
| http://15.223.187.219:55865 | CA | 4178 | 18 | 77/169 |
| http://51.85.44.162:31819 | IL | 2664 | 18 | 68/107 |
| http://3.26.199.107:1234 | AU | 2548 | 17 | 62/168 |
| http://13.239.253.213:3128 | AU | 1962 | 17 | 76/220 |
| http://51.16.4.39:1461 | IL | 1716 | 17 | 69/239 |
| http://43.202.114.177:7428 | KR | 2299 | 16 | 84/169 |
| http://78.14.19.3:3128 | MX | 2300 | 16 | 74/215 |
| http://13.215.184.250:3128 | SG | 2590 | 16 | 69/141 |
| http://16.174.124.173:425 | CA | 1361 | 15 | 69/223 |
| http://35.183.78.223:58093 | CA | 1889 | 15 | 68/153 |
| http://141.94.22.37:3128 | FR | 637 | 15 | 66/71 |
| http://203.86.122.227:3128 | HK | 1699 | 15 | 32/33 |
| http://43.207.113.167:7579 | JP | 2184 | 15 | 65/207 |
| http://20.98.234.24:8080 | US | 212 | 15 | 58/59 |
| http://43.198.78.37:9571 | HK | 2206 | 14 | 65/222 |
| http://16.26.208.68:18596 | AU | 3241 | 13 | 87/220 |
| http://16.51.5.77:16637 | AU | 2485 | 13 | 65/195 |
| http://18.230.23.72:25761 | BR | 2249 | 13 | 77/215 |
| http://18.157.159.247:13401 | DE | 1364 | 13 | 65/215 |
| http://43.202.114.177:31192 | KR | 2606 | 13 | 64/165 |
| http://78.12.136.220:443 | MX | 1328 | 13 | 57/177 |
| http://78.12.246.160:3128 | MX | 1032 | 13 | 49/171 |
| http://78.12.246.160:9906 | MX | 1247 | 13 | 60/171 |
| http://16.51.5.77:58605 | AU | 2499 | 12 | 73/219 |
| http://108.137.124.195:8998 | ID | 2314 | 11 | 71/214 |
| http://40.192.70.191:11223 | IN | 2215 | 11 | 45/99 |
| http://40.192.70.191:4980 | IN | 4345 | 11 | 35/85 |
| http://78.14.19.3:3125 | MX | 954 | 11 | 44/115 |
| http://35.183.78.223:6666 | CA | 3783 | 10 | 55/151 |
| http://103.133.26.72:8080 | ID | 1577 | 10 | 122/181 |
| http://103.133.26.73:3128 | ID | 1442 | 10 | 139/233 |
| http://103.133.26.119:8080 | ID | 1673 | 10 | 106/165 |
| http://13.209.65.136:18108 | KR | 1755 | 10 | 53/153 |
| http://45.136.253.145:3128 | TH | 1207 | 10 | 47/59 |
| http://40.177.104.199:38213 | CA | 1134 | 9 | 56/177 |
| http://40.177.104.199:48086 | CA | 1093 | 9 | 73/222 |
| http://51.94.221.175:1857 | ES | 1309 | 9 | 67/196 |
| http://108.137.124.195:8123 | ID | 2512 | 9 | 47/172 |
| http://3.26.98.202:40098 | AU | 2388 | 8 | 11/16 |
| http://51.85.44.162:8089 | IL | 2670 | 8 | 57/105 |
| http://13.245.183.150:8182 | ZA | 3366 | 8 | 81/223 |
| http://18.231.126.121:15444 | BR | 4038 | 7 | 61/195 |
| http://35.183.29.62:8181 | CA | 1033 | 7 | 79/223 |
| http://56.112.93.245:8142 | CA | 1485 | 7 | 63/171 |
| http://20.235.56.94:8080 | IN | 1210 | 7 | 39/41 |
| http://43.216.197.62:26130 | MY | 2073 | 7 | 81/223 |
| http://47.129.105.10:56945 | SG | 2392 | 7 | 56/172 |
| http://47.129.105.10:6147 | SG | 2649 | 7 | 68/172 |
| http://18.144.86.139:23407 | US | 2575 | 7 | 57/219 |
| http://69.87.216.54:7989 | US | 341 | 7 | 107/200 |
| socks5://45.61.188.134:44499 | US | 942 | 6 | 120/222 |
| http://217.52.247.87:1976 | EG | 1091 | 5 | 5/5 |
| http://43.198.78.37:48065 | HK | 2042 | 5 | 44/211 |
| http://103.130.61.61:8081 | ID | 3138 | 5 | 204/255 |
| http://38.76.251.115:999 | DO | 3495 | 4 | 19/71 |
| http://177.234.217.93:999 | EC | 2241 | 4 | 77/114 |
| http://51.94.221.175:44704 | ES | 7419 | 4 | 7/36 |
| http://13.203.226.116:4519 | IN | 1813 | 4 | 10/13 |
| http://103.174.161.6:8082 | IN | 1875 | 4 | 19/110 |
| http://13.208.246.143:46557 | JP | 2907 | 4 | 71/215 |
| http://52.195.147.51:3128 | JP | 2112 | 4 | 79/219 |
| http://52.195.147.51:5001 | JP | 2019 | 4 | 65/215 |
| http://123.25.234.148:8090 | VN | 4807 | 4 | 6/29 |
| socks5://172.81.111.156:10001 | HK | 1111 | 4 | 4/4 |
| socks5://94.183.150.152:1080 | IR | 1809 | 4 | 4/4 |
| socks5://102.0.37.90:1080 | KE | 3080 | 4 | 7/17 |
| socks5://110.39.151.50:1080 | PK | 3966 | 4 | 28/89 |
| socks5://194.44.130.218:1080 | UA | 1208 | 4 | 7/13 |
| socks5://204.8.189.118:1080 | US | 293 | 4 | 18/88 |
| http://79.106.79.154:8989 | AL | 6138 | 3 | 59/211 |
| http://138.117.13.65:999 | AR | 1692 | 3 | 60/251 |
| http://3.26.98.202:34927 | AU | 3367 | 3 | 14/18 |
| http://103.217.108.231:8080 | BD | 2579 | 3 | 11/50 |
| http://45.160.14.33:999 | CL | 6398 | 3 | 17/52 |
| http://45.65.138.48:999 | CO | 3752 | 3 | 139/255 |
| http://131.221.43.210:4040 | CO | 4146 | 3 | 13/51 |
| http://179.1.182.26:999 | CO | 3655 | 3 | 25/168 |
| http://186.96.111.214:999 | CO | 2968 | 3 | 122/244 |
| http://38.50.165.124:999 | DO | 5595 | 3 | 51/192 |
| http://177.234.217.44:999 | EC | 3066 | 3 | 65/155 |
| http://177.234.217.92:999 | EC | 1885 | 3 | 68/104 |
| http://41.196.16.233:1976 | EG | 4270 | 3 | 4/5 |
| http://15.217.107.97:45779 | ES | 3126 | 3 | 53/165 |
| http://15.217.107.97:9675 | ES | 2617 | 3 | 44/154 |
| http://15.217.214.40:41371 | ES | 1245 | 3 | 69/219 |
| http://34.96.238.40:8080 | HK | 1092 | 3 | 37/186 |
| http://38.211.24.186:8080 | ID | 1333 | 3 | 38/126 |
| http://103.78.113.28:8080 | ID | 6802 | 3 | 15/76 |
| http://103.124.136.70:8080 | ID | 3388 | 3 | 20/78 |
| http://103.147.135.32:8082 | ID | 5306 | 3 | 25/55 |
| http://103.169.129.8:8082 | ID | 2358 | 3 | 18/46 |
| http://103.171.240.95:8090 | ID | 1312 | 3 | 17/55 |
| http://103.179.253.43:8181 | ID | 6533 | 3 | 37/170 |
| http://103.184.98.33:8080 | ID | 3428 | 3 | 15/39 |
