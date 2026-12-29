# Proxy status

Generated 2026-12-29T23:07:52Z by `harvest.py`.

- **1908** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3658** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25944** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 147/600 (24%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3226 |
| socks5 | 422 |
| socks4 | 10 |

| country | entries |
|---|---|
| ID | 965 |
| ?? | 223 |
| PH | 194 |
| CO | 180 |
| MX | 164 |
| BR | 125 |
| TH | 113 |
| VE | 113 |
| BD | 104 |
| TR | 102 |
| IN | 100 |
| US | 82 |
| PK | 72 |
| RU | 71 |
| EC | 69 |
| KE | 58 |
| PE | 53 |
| DO | 49 |
| UA | 44 |
| AR | 42 |
| CL | 42 |
| ZA | 41 |
| VN | 37 |
| IR | 30 |
| CN | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 2 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 64 | 64 | 4 | 2026-12-29 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 38 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 43 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 228 | 228 | 14 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-29 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 590 | 590 | 6 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 598 | 598 | 248 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 443 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 977 | 977 | 261 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1598 | 1598 | 246 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1105 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1588 | 2026-12-29 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1916 | 1916 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2415 | 2415 | 146 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2727 | 2720 | 1329 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2799 | 2792 | 1811 | 2026-12-29 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7927 | 7927 | 6064 | 2026-12-29 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 15322 | 15315 | 1443 | 2026-12-29 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 756 | 40 | 91/96 |
| http://176.111.37.5:39811 | HK | 751 | 25 | 260/280 |
| http://78.14.19.3:3128 | MX | 2478 | 17 | 97/240 |
| http://43.212.249.212:3128 | TW | 2993 | 16 | 16/16 |
| socks5://57.128.231.218:1006 | PL | 2259 | 15 | 16/24 |
| socks5://57.128.231.218:1009 | PL | 2015 | 15 | 17/25 |
| http://52.74.26.202:8080 | SG | 1159 | 14 | 14/14 |
| http://42.96.12.16:55555 | VN | 1640 | 14 | 14/14 |
| http://52.195.147.51:3128 | JP | 1999 | 13 | 99/244 |
| http://43.202.114.177:7428 | KR | 5504 | 13 | 104/194 |
| http://35.43.246.3:28152 | ES | 1267 | 11 | 39/95 |
| http://43.216.197.62:26130 | MY | 3285 | 11 | 103/248 |
| http://15.232.45.244:3127 | ID | 3747 | 10 | 85/240 |
| http://3.26.199.107:1234 | AU | 3007 | 9 | 84/193 |
| http://131.221.42.249:4040 | CO | 1613 | 8 | 39/79 |
| http://103.130.61.61:8081 | ID | 3035 | 8 | 224/280 |
| http://56.228.13.15:443 | SE | 1289 | 8 | 86/194 |
| http://56.228.13.15:56343 | SE | 2354 | 8 | 67/178 |
| http://43.212.249.212:80 | TW | 2005 | 8 | 8/8 |
| http://13.245.183.150:8182 | ZA | 2109 | 8 | 103/248 |
| http://13.239.253.213:3128 | AU | 2668 | 7 | 99/245 |
| http://35.43.246.3:31071 | ES | 1371 | 7 | 29/94 |
| http://78.12.246.254:44294 | MX | 1676 | 7 | 9/10 |
| http://47.129.105.10:6147 | SG | 3165 | 7 | 88/197 |
| http://154.59.56.74:999 | VE | 4590 | 7 | 168/243 |
| http://51.16.4.39:1461 | IL | 3614 | 6 | 89/264 |
| http://116.80.48.76:6000 | JP | 5944 | 6 | 7/8 |
| http://78.12.246.254:30083 | MX | 1432 | 6 | 8/10 |
| http://47.129.105.10:56945 | SG | 2586 | 6 | 74/197 |
| http://43.213.27.38:3128 | TW | 2938 | 6 | 7/9 |
| http://195.158.8.123:3128 | UZ | 4685 | 6 | 184/278 |
| http://38.172.160.16:999 | VE | 1718 | 6 | 137/231 |
| socks5://57.128.231.218:1007 | PL | 2430 | 6 | 14/24 |
| http://190.123.83.137:999 | AR | 1688 | 5 | 87/117 |
| http://16.26.208.68:1256 | AU | 4196 | 5 | 68/220 |
| http://15.223.187.219:55865 | CA | 2106 | 5 | 98/194 |
| http://16.174.124.173:4499 | CA | 2060 | 5 | 67/182 |
| http://15.232.45.244:38353 | ID | 4927 | 5 | 67/235 |
| http://52.195.147.51:5001 | JP | 2517 | 5 | 80/240 |
| http://13.209.65.136:18108 | KR | 2011 | 5 | 74/178 |
| http://180.191.233.68:9090 | PH | 6766 | 5 | 43/256 |
| http://18.222.231.188:55985 | US | 2792 | 5 | 53/131 |
| http://98.94.14.234:36508 | US | 850 | 5 | 77/240 |
| http://222.252.97.26:8008 | VN | 5790 | 5 | 35/237 |
| http://13.245.161.189:51292 | ZA | 3375 | 5 | 87/240 |
| socks5://149.248.18.106:1081 | US | 4698 | 5 | 18/68 |
| http://102.244.78.61:8080 | CM | 1292 | 4 | 127/169 |
| http://102.244.78.61:8081 | CM | 1339 | 4 | 124/166 |
| http://102.244.78.61:8082 | CM | 1267 | 4 | 128/169 |
| http://102.244.78.61:8083 | CM | 1263 | 4 | 130/168 |
| http://102.244.78.61:8084 | CM | 1331 | 4 | 121/168 |
| http://102.244.78.61:8085 | CM | 1299 | 4 | 129/170 |
| http://102.244.78.61:8086 | CM | 1299 | 4 | 121/168 |
| http://102.244.78.61:8087 | CM | 1269 | 4 | 125/170 |
| http://102.244.78.61:8088 | CM | 1298 | 4 | 125/168 |
| http://102.244.78.61:8089 | CM | 1329 | 4 | 124/168 |
| http://102.244.78.61:8090 | CM | 1308 | 4 | 126/172 |
| http://177.93.33.55:999 | CO | 3647 | 4 | 40/101 |
| http://190.12.150.244:999 | EC | 1665 | 4 | 209/276 |
| http://41.65.103.168:8080 | EG | 1053 | 4 | 49/110 |
| http://213.131.85.29:1981 | EG | 933 | 4 | 4/4 |
| http://85.137.245.60:8888 | HK | 2248 | 4 | 25/31 |
| http://49.213.59.108:8082 | ID | 4921 | 4 | 61/181 |
| http://103.82.246.19:6080 | ID | 3915 | 4 | 64/216 |
| http://103.155.199.228:8080 | ID | 4141 | 4 | 4/4 |
| http://108.137.124.195:8998 | ID | 3679 | 4 | 91/239 |
| http://116.80.49.179:6000 | JP | 5917 | 4 | 11/14 |
| http://49.156.44.117:8080 | KH | 1522 | 4 | 23/123 |
| http://45.175.237.141:999 | MX | 1195 | 4 | 55/233 |
| http://78.14.19.3:3125 | MX | 1861 | 4 | 63/140 |
| http://187.245.214.244:999 | MX | 1584 | 4 | 18/39 |
| http://45.5.57.121:3128 | PE | 1683 | 4 | 4/4 |
| http://190.235.208.63:8081 | PE | 1149 | 4 | 4/4 |
| http://200.39.152.161:999 | PE | 6833 | 4 | 26/193 |
| http://200.107.142.38:3128 | PE | 3550 | 4 | 6/38 |
| http://49.145.119.242:9999 | PH | 4540 | 4 | 6/15 |
| http://185.32.4.210:8070 | PL | 3363 | 4 | 9/28 |
| http://181.94.197.37:8080 | PY | 5228 | 4 | 81/275 |
| http://43.156.237.221:80 | SG | 1777 | 4 | 73/278 |
| http://201.4.68.94:8080 | TR | 3198 | 4 | 4/4 |
| http://114.34.145.135:8080 | TW | 4297 | 4 | 8/25 |
| http://41.78.184.38:8080 | ZA | 6702 | 4 | 50/242 |
| socks5://121.169.46.116:1090 | KR | 1320 | 4 | 188/280 |
| http://168.194.34.196:9001 | AR | 3479 | 3 | 117/278 |
| http://15.229.149.81:3128 | BR | 1857 | 3 | 145/190 |
| http://18.230.23.72:25761 | BR | 1791 | 3 | 98/240 |
| http://18.230.23.72:26881 | BR | 1813 | 3 | 69/196 |
| http://179.124.219.113:8080 | BR | 3231 | 3 | 5/9 |
| http://191.5.38.6:54121 | BR | 4213 | 3 | 17/68 |
| http://191.6.112.5:8086 | BR | 4016 | 3 | 38/203 |
| http://191.242.224.185:3100 | BR | 860 | 3 | 12/48 |
| http://200.225.129.110:5566 | BR | 3943 | 3 | 6/21 |
| http://45.162.132.7:999 | CL | 6345 | 3 | 5/15 |
| http://190.96.1.172:999 | CL | 7050 | 3 | 8/14 |
| http://45.196.223.124:999 | CO | 1497 | 3 | 4/6 |
| http://179.1.241.200:999 | CO | 3912 | 3 | 72/231 |
| http://186.31.197.3:8080 | CO | 414 | 3 | 43/191 |
| http://38.50.165.124:999 | DO | 5097 | 3 | 60/217 |
| http://38.156.238.24:999 | DO | 357 | 3 | 51/245 |
| http://157.100.12.142:999 | EC | 6042 | 3 | 8/16 |
