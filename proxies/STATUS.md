# Proxy status

Generated 2026-12-26T18:20:13Z by `harvest.py`.

- **1931** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **4011** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24953** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 160/600 (27%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3475 |
| socks5 | 530 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 1029 |
| ?? | 755 |
| CO | 174 |
| PH | 174 |
| MX | 166 |
| BR | 109 |
| TH | 104 |
| BD | 101 |
| VE | 94 |
| US | 92 |
| IN | 82 |
| TR | 81 |
| PK | 67 |
| RU | 61 |
| EC | 59 |
| KE | 54 |
| PE | 50 |
| DO | 48 |
| UA | 47 |
| AR | 35 |
| CL | 32 |
| VN | 31 |
| LY | 28 |
| ZA | 28 |
| IR | 27 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 2 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 93 | 93 | 16 | 2026-12-26 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-26 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 38 | 2026-12-26 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 61 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 238 | 238 | 4 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 246 | 246 | 32 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 397 | 397 | 201 | 2026-12-26 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 408 | 408 | 89 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-26 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1208 | 1208 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1313 | 1313 | 152 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1468 | 1468 | 273 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1571 | 1564 | 621 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1129 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1925 | 1918 | 1217 | 2026-12-26 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7787 | 7787 | 6030 | 2026-12-26 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13660 | 13653 | 1918 | 2026-12-26 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2382 | 56 | 139/183 |
| http://141.94.22.37:3128 | FR | 840 | 33 | 84/89 |
| http://176.111.37.5:39811 | HK | 1313 | 18 | 253/273 |
| http://103.130.61.60:8081 | ID | 1354 | 12 | 12/12 |
| http://195.158.8.123:3128 | UZ | 2153 | 12 | 178/271 |
| http://16.174.124.173:425 | CA | 3855 | 10 | 86/241 |
| http://85.137.245.60:8888 | HK | 1958 | 10 | 19/24 |
| http://78.14.19.3:3128 | MX | 1890 | 10 | 90/233 |
| http://43.212.249.212:3128 | TW | 2117 | 9 | 9/9 |
| http://16.174.124.173:4499 | CA | 3609 | 8 | 62/175 |
| http://102.244.78.61:8081 | CM | 1568 | 8 | 118/159 |
| http://18.157.159.247:13401 | DE | 6779 | 8 | 79/233 |
| http://13.209.65.136:18108 | KR | 3217 | 8 | 68/171 |
| http://20.98.234.24:8080 | US | 474 | 8 | 75/77 |
| http://103.161.16.194:60099 | ?? | 1189 | 8 | 8/8 |
| socks5://57.128.231.218:1005 | PL | 3665 | 8 | 10/19 |
| socks5://57.128.231.218:1006 | PL | 2512 | 8 | 9/17 |
| socks5://57.128.231.218:1008 | PL | 2826 | 8 | 9/17 |
| socks5://57.128.231.218:1009 | PL | 2148 | 8 | 10/18 |
| http://18.230.23.72:25761 | BR | 2082 | 7 | 93/233 |
| http://43.198.78.37:9571 | HK | 6269 | 7 | 79/240 |
| http://42.96.12.16:55555 | ?? | 1321 | 7 | 7/7 |
| http://52.74.26.202:8080 | ?? | 911 | 7 | 7/7 |
| http://45.245.208.180:8080 | EG | 4549 | 6 | 100/146 |
| http://160.19.18.165:8181 | ID | 1799 | 6 | 65/173 |
| http://52.195.147.51:3128 | JP | 2736 | 6 | 92/237 |
| http://43.202.114.177:7428 | KR | 4626 | 6 | 97/187 |
| http://18.222.28.236:1256 | US | 4105 | 6 | 69/145 |
| http://38.172.181.0:999 | VE | 5103 | 6 | 104/180 |
| http://154.59.56.72:999 | VE | 6660 | 6 | 167/232 |
| http://194.224.186.253:8000 | ?? | 1589 | 6 | 6/6 |
| http://45.65.137.218:999 | CO | 1960 | 5 | 135/238 |
| http://177.234.217.82:999 | EC | 2978 | 5 | 65/170 |
| http://217.52.247.69:1976 | EG | 1353 | 5 | 7/10 |
| http://45.186.106.145:3128 | GT | 2713 | 5 | 41/106 |
| http://103.146.38.53:1080 | ID | 6353 | 5 | 37/183 |
| http://108.137.124.195:8998 | ID | 5549 | 5 | 85/232 |
| http://180.191.98.117:8080 | PH | 2969 | 5 | 6/9 |
| http://43.156.237.221:80 | SG | 1383 | 5 | 68/271 |
| http://13.245.161.189:51292 | ZA | 5584 | 5 | 81/233 |
| http://20.46.182.95:8080 | ?? | 3635 | 5 | 5/5 |
| http://36.88.29.58:8080 | ?? | 4672 | 5 | 5/5 |
| http://116.80.49.179:6000 | ?? | 2737 | 5 | 6/7 |
| socks5://95.56.242.36:1080 | KZ | 2815 | 5 | 14/48 |
| socks5://187.251.233.237:1080 | MX | 2741 | 5 | 11/17 |
| socks5://91.237.241.106:1080 | UA | 5557 | 5 | 13/23 |
| http://201.190.178.191:8080 | AR | 6916 | 4 | 66/206 |
| http://16.51.5.77:58605 | AU | 4159 | 4 | 86/237 |
| http://103.179.181.253:8080 | BD | 7150 | 4 | 10/19 |
| http://45.65.138.48:999 | CO | 1470 | 4 | 150/273 |
| http://181.119.84.122:8080 | CO | 5384 | 4 | 23/58 |
| http://181.78.195.136:999 | EC | 3485 | 4 | 13/19 |
| http://181.78.195.137:999 | EC | 4664 | 4 | 107/273 |
| http://35.43.246.3:28152 | ES | 5829 | 4 | 32/88 |
| http://37.187.109.70:10111 | FR | 5031 | 4 | 97/273 |
| http://103.157.79.228:1080 | ID | 5027 | 4 | 27/124 |
| http://103.167.30.238:64999 | ID | 3817 | 4 | 15/107 |
| http://103.169.225.58:8080 | ID | 4295 | 4 | 31/110 |
| http://103.171.240.91:8090 | ID | 2715 | 4 | 8/27 |
| http://160.22.45.50:8080 | ID | 7503 | 4 | 41/130 |
| http://192.188.80.54:1000 | ID | 6246 | 4 | 9/21 |
| http://51.16.4.39:1461 | IL | 2122 | 4 | 83/257 |
| http://13.203.208.22:34396 | IN | 2434 | 4 | 21/31 |
| http://13.203.226.116:4519 | IN | 1815 | 4 | 23/31 |
| http://40.192.70.191:11223 | IN | 2283 | 4 | 61/117 |
| http://185.142.156.203:80 | IR | 5864 | 4 | 56/138 |
| http://52.195.147.51:5001 | JP | 2892 | 4 | 74/233 |
| http://13.209.65.136:34155 | KR | 2034 | 4 | 52/140 |
| http://43.216.197.62:26130 | MY | 3075 | 4 | 96/241 |
| http://139.135.174.20:8081 | PH | 5865 | 4 | 7/26 |
| http://67.206.213.202:3120 | PR | 7375 | 4 | 51/186 |
| http://43.156.236.238:80 | SG | 6362 | 4 | 77/271 |
| http://188.132.249.148:8080 | TR | 7206 | 4 | 24/112 |
| http://18.222.28.236:46232 | US | 4239 | 4 | 58/144 |
| http://18.224.94.46:18058 | US | 1209 | 4 | 48/119 |
| http://98.94.14.234:36508 | US | 1181 | 4 | 71/233 |
| http://200.59.191.27:999 | VE | 4154 | 4 | 181/268 |
| http://103.147.134.97:8082 | ?? | 2645 | 4 | 4/4 |
| http://103.186.168.162:8080 | ?? | 3829 | 4 | 4/4 |
| http://116.97.182.153:8080 | ?? | 5049 | 4 | 4/4 |
| socks5://102.0.36.82:1080 | KE | 5265 | 4 | 8/35 |
| socks5://121.169.46.116:1090 | KR | 2819 | 4 | 182/273 |
| socks5://148.230.240.83:1080 | MX | 2569 | 4 | 14/34 |
| socks5://177.247.9.82:1080 | MX | 2778 | 4 | 11/18 |
| socks5://171.103.248.147:1080 | TH | 4623 | 4 | 9/19 |
| socks5://172.245.21.34:38943 | US | 4363 | 4 | 6/13 |
| socks5://171.253.94.71:1040 | ?? | 2069 | 4 | 4/4 |
| http://190.188.131.87:8080 | AR | 5248 | 3 | 55/187 |
| http://16.51.53.116:23517 | AU | 2141 | 3 | 86/189 |
| http://103.18.205.162:8080 | BD | 5814 | 3 | 41/255 |
| http://103.140.167.232:8080 | BD | 4600 | 3 | 6/16 |
| http://201.71.24.65:8082 | BR | 6624 | 3 | 49/262 |
| http://35.183.29.62:8181 | CA | 1935 | 3 | 90/241 |
| http://35.183.78.223:58093 | CA | 2395 | 3 | 82/171 |
| http://35.183.78.223:6666 | CA | 2518 | 3 | 68/169 |
| http://114.246.201.79:8888 | CN | 2435 | 3 | 6/9 |
| http://114.249.211.96:8888 | CN | 3761 | 3 | 6/11 |
| http://85.207.11.133:3128 | CZ | 6263 | 3 | 10/52 |
| http://181.224.175.200:999 | EC | 4805 | 3 | 49/188 |
| http://197.164.101.13:1976 | EG | 7656 | 3 | 8/10 |
