# Proxy status

Generated 2026-12-17T01:01:40Z by `harvest.py`.

- **1470** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2544** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24685** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 120/600 (20%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1996 |
| socks5 | 534 |
| socks4 | 14 |

| country | entries |
|---|---|
| ID | 637 |
| US | 293 |
| MX | 111 |
| CO | 104 |
| PH | 102 |
| TH | 97 |
| IN | 73 |
| BR | 69 |
| BD | 60 |
| RU | 60 |
| VE | 60 |
| TR | 52 |
| PK | 48 |
| VN | 43 |
| ?? | 43 |
| EC | 39 |
| AR | 31 |
| CA | 27 |
| UA | 27 |
| PE | 26 |
| DO | 25 |
| KE | 24 |
| ZA | 24 |
| JP | 23 |
| CL | 22 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 87 | 87 | 14 | 2026-12-17 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 117 | 117 | 27 | 2026-12-17 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 65 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 241 | 241 | 86 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 396 | 396 | 316 | 2026-12-17 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-17 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-17 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-17 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 951 | 951 | 266 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 1034 | 1034 | 268 | 2026-12-17 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1067 | 1067 | 448 | 2026-12-17 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1355 | 1355 | 88 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1104 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1687 | 1687 | 156 | 2026-12-17 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1591 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2043 | 2043 | 707 | 2026-12-17 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2110 | 2110 | 1352 | 2026-12-17 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6777 | 6777 | 5430 | 2026-12-17 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13767 | 13767 | 2365 | 2026-12-17 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1702 | 125 | 235/254 |
| http://15.229.149.81:3128 | BR | 1978 | 37 | 120/164 |
| http://45.186.6.104:3128 | EC | 935 | 35 | 221/232 |
| http://15.229.149.81:1080 | BR | 2282 | 18 | 102/156 |
| http://16.28.101.55:2080 | ZA | 2568 | 18 | 77/194 |
| http://13.239.253.213:29050 | AU | 1973 | 17 | 55/166 |
| http://16.51.53.116:23517 | AU | 2785 | 17 | 71/170 |
| http://15.223.187.219:55865 | CA | 885 | 17 | 76/168 |
| http://51.85.44.162:31819 | IL | 2583 | 17 | 67/106 |
| http://3.26.199.107:1234 | AU | 2796 | 16 | 61/167 |
| http://13.239.253.213:3128 | AU | 2649 | 16 | 75/219 |
| http://51.16.4.39:1461 | IL | 1753 | 16 | 68/238 |
| http://43.202.114.177:7428 | KR | 2118 | 15 | 83/168 |
| http://78.14.19.3:3128 | MX | 1136 | 15 | 73/214 |
| http://13.215.184.250:3128 | SG | 2362 | 15 | 68/140 |
| http://16.174.124.173:425 | CA | 1366 | 14 | 68/222 |
| http://35.183.78.223:58093 | CA | 1485 | 14 | 67/152 |
| http://141.94.22.37:3128 | FR | 885 | 14 | 65/70 |
| http://203.86.122.227:3128 | HK | 1117 | 14 | 31/32 |
| http://43.207.113.167:7579 | JP | 2328 | 14 | 64/206 |
| http://20.98.234.24:8080 | US | 376 | 14 | 57/58 |
| http://43.198.78.37:9571 | HK | 1594 | 13 | 64/221 |
| http://16.26.208.68:18596 | AU | 2620 | 12 | 86/219 |
| http://16.51.5.77:16637 | AU | 2714 | 12 | 64/194 |
| http://18.230.23.72:25761 | BR | 2064 | 12 | 76/214 |
| http://18.157.159.247:13401 | DE | 1750 | 12 | 64/214 |
| http://43.202.114.177:31192 | KR | 2285 | 12 | 63/164 |
| http://78.12.136.220:443 | MX | 1349 | 12 | 56/176 |
| http://78.12.246.160:3128 | MX | 1447 | 12 | 48/170 |
| http://78.12.246.160:9906 | MX | 1571 | 12 | 59/170 |
| http://16.51.5.77:58605 | AU | 2360 | 11 | 72/218 |
| http://18.157.159.247:23949 | DE | 2832 | 10 | 41/138 |
| http://108.137.124.195:8998 | ID | 1865 | 10 | 70/213 |
| http://40.192.70.191:11223 | IN | 2080 | 10 | 44/98 |
| http://40.192.70.191:4980 | IN | 2410 | 10 | 34/84 |
| http://78.14.19.3:3125 | MX | 2283 | 10 | 43/114 |
| http://35.183.78.223:6666 | CA | 1113 | 9 | 54/150 |
| http://103.133.26.72:8080 | ID | 1955 | 9 | 121/180 |
| http://103.133.26.73:3128 | ID | 1261 | 9 | 138/232 |
| http://103.133.26.119:8080 | ID | 1578 | 9 | 105/164 |
| http://13.209.65.136:18108 | KR | 1685 | 9 | 52/152 |
| http://45.136.253.145:3128 | TH | 1216 | 9 | 46/58 |
| http://40.177.104.199:38213 | CA | 1488 | 8 | 55/176 |
| http://40.177.104.199:48086 | CA | 1541 | 8 | 72/221 |
| http://16.18.22.211:36560 | CH | 1119 | 8 | 75/204 |
| http://51.94.221.175:1857 | ES | 2485 | 8 | 66/195 |
| http://108.137.124.195:8123 | ID | 2152 | 8 | 46/171 |
| http://3.26.98.202:40098 | AU | 2819 | 7 | 10/15 |
| http://16.174.124.173:4499 | CA | 2661 | 7 | 48/156 |
| http://51.85.44.162:8089 | IL | 2255 | 7 | 56/104 |
| http://18.144.86.139:26942 | US | 1805 | 7 | 42/162 |
| http://13.245.183.150:8182 | ZA | 2831 | 7 | 80/222 |
| http://18.231.126.121:15444 | BR | 1921 | 6 | 60/194 |
| http://18.231.126.121:54311 | BR | 1937 | 6 | 13/38 |
| http://35.183.29.62:8181 | CA | 1305 | 6 | 78/222 |
| http://56.112.93.245:8142 | CA | 1988 | 6 | 62/170 |
| http://20.235.56.94:8080 | IN | 1082 | 6 | 38/40 |
| http://43.216.197.62:26130 | MY | 1884 | 6 | 80/222 |
| http://47.129.105.10:56945 | SG | 1976 | 6 | 55/171 |
| http://47.129.105.10:6147 | SG | 1773 | 6 | 67/171 |
| http://18.144.86.139:23407 | US | 929 | 6 | 56/218 |
| http://34.229.190.39:33893 | US | 994 | 6 | 53/195 |
| http://69.87.216.54:7989 | US | 89 | 6 | 106/199 |
| http://54.39.158.138:3128 | CA | 1760 | 5 | 11/20 |
| http://158.180.35.21:8888 | DE | 4089 | 5 | 7/8 |
| socks5://46.37.59.97:1080 | GB | 2196 | 5 | 25/68 |
| socks5://45.61.188.134:44499 | US | 540 | 5 | 119/221 |
| http://177.177.58.79:8080 | BR | 2370 | 4 | 7/21 |
| http://185.191.239.248:3128 | CH | 2377 | 4 | 168/253 |
| http://101.251.204.174:8080 | CN | 3719 | 4 | 125/240 |
| http://217.52.247.87:1976 | EG | 3361 | 4 | 4/4 |
| http://43.198.78.37:48065 | HK | 1771 | 4 | 43/210 |
| http://103.130.61.61:8081 | ID | 1330 | 4 | 203/254 |
| http://103.169.254.45:6080 | ID | 4276 | 4 | 12/83 |
| http://185.238.238.137:58080 | PL | 2179 | 4 | 78/250 |
| http://180.180.151.239:8080 | TH | 1248 | 4 | 23/63 |
| http://34.43.46.91:80 | US | 701 | 4 | 241/254 |
| http://14.224.218.210:8080 | VN | 4031 | 4 | 19/84 |
| socks5://104.221.130.90:20201 | US | 6941 | 4 | 4/4 |
| http://189.124.85.77:33333 | BR | 4777 | 3 | 40/164 |
| http://181.119.84.122:8080 | CO | 5930 | 3 | 15/39 |
| http://63.180.203.233:37086 | DE | 1079 | 3 | 73/214 |
| http://38.76.251.115:999 | DO | 590 | 3 | 18/70 |
| http://38.188.247.12:999 | DO | 1947 | 3 | 37/97 |
| http://177.234.217.85:999 | EC | 6761 | 3 | 54/109 |
| http://177.234.217.93:999 | EC | 5906 | 3 | 76/113 |
| http://51.94.221.175:44704 | ES | 1224 | 3 | 6/35 |
| http://173.212.234.174:3128 | FR | 2091 | 3 | 9/35 |
| http://18.170.45.5:34702 | GB | 1125 | 3 | 41/176 |
| http://148.230.27.77:999 | GT | 2172 | 3 | 3/3 |
| http://18.163.182.106:18452 | HK | 2102 | 3 | 58/221 |
| http://162.4.78.55:8080 | ID | 2500 | 3 | 60/193 |
| http://13.203.208.22:20517 | IN | 1809 | 3 | 5/11 |
| http://13.203.208.22:34396 | IN | 1819 | 3 | 8/12 |
| http://13.203.226.116:4519 | IN | 2305 | 3 | 9/12 |
| http://103.174.161.6:8082 | IN | 5603 | 3 | 18/109 |
| http://13.208.246.143:46557 | JP | 1738 | 3 | 70/214 |
| http://52.195.147.51:3128 | JP | 1701 | 3 | 78/218 |
| http://52.195.147.51:5001 | JP | 1803 | 3 | 64/214 |
| http://128.0.7.180:8080 | SY | 5397 | 3 | 9/30 |
