# Proxy status

Generated 2026-12-20T22:48:05Z by `harvest.py`.

- **1793** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3269** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24763** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 229/600 (38%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2632 |
| socks5 | 632 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 896 |
| US | 231 |
| CO | 171 |
| PH | 152 |
| MX | 147 |
| TH | 106 |
| BD | 97 |
| TR | 87 |
| VE | 86 |
| BR | 85 |
| IN | 76 |
| RU | 69 |
| PK | 57 |
| ?? | 57 |
| EC | 51 |
| KE | 51 |
| UA | 50 |
| PE | 48 |
| VN | 45 |
| DO | 42 |
| ZA | 37 |
| AR | 36 |
| CL | 29 |
| CA | 26 |
| SG | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 2 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 60 | 60 | 3 | 2026-12-20 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 75 | 75 | 17 | 2026-12-20 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 136 | 136 | 8 | 2026-12-20 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 69 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 218 | 218 | 49 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 318 | 318 | 62 | 2026-12-20 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 487 | 487 | 318 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 447 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1327 | 1327 | 309 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1136 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1590 | 2026-12-20 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1874 | 1874 | 126 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2384 | 2384 | 264 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2573 | 2573 | 765 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2708 | 2708 | 1715 | 2026-12-20 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7481 | 7481 | 5733 | 2026-12-20 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13362 | 13362 | 2153 | 2026-12-20 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 3609 | 45 | 128/172 |
| http://15.229.149.81:1080 | BR | 3514 | 26 | 110/164 |
| http://15.223.187.219:55865 | CA | 783 | 25 | 84/176 |
| http://51.85.44.162:31819 | IL | 1327 | 25 | 75/114 |
| http://3.26.199.107:1234 | AU | 2016 | 24 | 69/175 |
| http://13.239.253.213:3128 | AU | 2454 | 24 | 83/227 |
| http://13.215.184.250:3128 | SG | 2344 | 23 | 76/148 |
| http://16.174.124.173:425 | CA | 1171 | 22 | 76/230 |
| http://141.94.22.37:3128 | FR | 600 | 22 | 73/78 |
| http://203.86.122.227:3128 | HK | 1195 | 22 | 39/40 |
| http://20.98.234.24:8080 | US | 216 | 22 | 65/66 |
| http://18.230.23.72:25761 | BR | 2110 | 20 | 84/222 |
| http://78.12.246.160:3128 | MX | 2149 | 20 | 56/178 |
| http://78.12.246.160:9906 | MX | 2351 | 20 | 67/178 |
| http://13.209.65.136:18108 | KR | 3628 | 17 | 60/160 |
| http://40.177.104.199:38213 | CA | 1414 | 16 | 63/184 |
| http://40.177.104.199:48086 | CA | 1916 | 16 | 80/229 |
| http://51.85.44.162:8089 | IL | 1272 | 15 | 64/112 |
| http://56.112.93.245:8142 | CA | 1270 | 14 | 70/178 |
| http://187.245.214.245:999 | MX | 2112 | 10 | 18/22 |
| http://3.231.160.150:41552 | US | 1491 | 10 | 27/93 |
| http://18.230.23.72:26881 | BR | 2624 | 9 | 60/178 |
| http://56.112.93.245:32650 | CA | 2606 | 9 | 55/161 |
| http://3.26.199.107:9904 | AU | 1852 | 8 | 61/172 |
| http://15.232.45.244:3127 | ID | 3686 | 8 | 71/222 |
| http://160.22.45.114:8080 | ID | 5559 | 8 | 77/121 |
| http://13.209.65.136:34155 | KR | 1965 | 8 | 44/129 |
| http://43.216.197.62:24344 | MY | 2647 | 8 | 45/124 |
| http://154.59.56.72:999 | VE | 1560 | 8 | 159/221 |
| http://176.111.37.5:39811 | HK | 1178 | 7 | 242/262 |
| socks5://45.137.98.74:1080 | DE | 1878 | 7 | 15/20 |
| http://13.239.253.213:29050 | AU | 2441 | 6 | 62/174 |
| http://157.100.63.247:999 | EC | 2516 | 6 | 27/59 |
| http://52.195.147.51:3128 | JP | 1958 | 6 | 85/226 |
| http://49.156.44.115:8080 | KH | 5164 | 6 | 9/20 |
| http://177.234.217.85:999 | EC | 2882 | 5 | 59/117 |
| http://181.188.203.40:999 | EC | 6694 | 5 | 75/159 |
| http://103.81.65.74:8585 | ID | 3452 | 5 | 32/132 |
| http://15.152.38.117:5773 | JP | 2536 | 5 | 51/202 |
| http://102.38.15.44:8080 | LY | 3039 | 5 | 18/96 |
| http://195.226.213.254:8888 | UA | 6477 | 5 | 101/260 |
| http://18.222.28.236:1256 | US | 1166 | 5 | 59/134 |
| http://18.222.28.236:46232 | US | 1032 | 5 | 50/133 |
| socks5://46.39.252.44:1080 | RU | 1894 | 5 | 6/7 |
| http://177.11.151.185:12323 | BR | 3047 | 4 | 37/133 |
| http://38.156.14.66:999 | DO | 7996 | 4 | 17/57 |
| http://41.196.16.233:1976 | EG | 1122 | 4 | 10/12 |
| http://18.170.45.5:34702 | GB | 1009 | 4 | 46/184 |
| http://103.147.134.37:8082 | ID | 7315 | 4 | 21/56 |
| http://38.210.201.192:999 | MX | 5974 | 4 | 6/12 |
| http://206.42.117.129:8080 | PK | 7647 | 4 | 7/21 |
| http://45.177.16.130:999 | PY | 2141 | 4 | 69/260 |
| http://18.217.248.118:8000 | US | 1257 | 4 | 37/101 |
| http://154.59.56.74:999 | VE | 1739 | 4 | 152/225 |
| http://13.245.183.150:31346 | ZA | 2760 | 4 | 47/179 |
| socks5://187.251.238.198:1080 | MX | 1498 | 4 | 5/9 |
| socks5://213.6.241.27:1080 | PS | 2189 | 4 | 8/22 |
| http://16.51.5.77:16637 | AU | 2244 | 3 | 70/202 |
| http://16.51.5.77:58605 | AU | 2377 | 3 | 79/226 |
| http://16.51.53.116:23517 | AU | 2593 | 3 | 78/178 |
| http://16.51.53.116:8466 | AU | 2591 | 3 | 57/178 |
| http://103.146.54.25:8080 | BD | 6255 | 3 | 18/88 |
| http://103.179.181.253:8080 | BD | 3829 | 3 | 4/8 |
| http://201.71.137.90:5128 | BR | 7256 | 3 | 18/87 |
| http://15.223.187.219:35507 | CA | 1266 | 3 | 60/175 |
| http://35.183.29.62:8181 | CA | 1067 | 3 | 84/230 |
| http://35.183.78.223:58093 | CA | 1163 | 3 | 74/160 |
| http://47.110.226.74:19991 | CN | 6456 | 3 | 104/260 |
| http://114.244.213.240:8888 | CN | 1470 | 3 | 10/19 |
| http://45.179.200.118:999 | CO | 6640 | 3 | 3/3 |
| http://190.109.22.229:999 | CO | 7053 | 3 | 5/8 |
| http://63.180.203.233:37086 | DE | 880 | 3 | 78/222 |
| http://177.234.217.44:999 | EC | 4371 | 3 | 70/162 |
| http://177.234.217.89:999 | EC | 3467 | 3 | 46/87 |
| http://41.196.16.233:1981 | EG | 1214 | 3 | 7/12 |
| http://45.245.208.180:8080 | EG | 1140 | 3 | 91/135 |
| http://15.217.214.40:41371 | ES | 2326 | 3 | 75/226 |
| http://15.217.214.40:56263 | ES | 1223 | 3 | 60/222 |
| http://35.43.85.195:443 | ES | 1169 | 3 | 36/78 |
| http://185.219.128.140:8888 | GB | 3691 | 3 | 11/23 |
| http://43.198.78.37:48065 | HK | 2792 | 3 | 49/218 |
| http://43.198.78.37:9571 | HK | 3088 | 3 | 71/229 |
| http://15.232.45.244:38353 | ID | 3068 | 3 | 58/217 |
| http://103.4.81.218:8082 | ID | 5721 | 3 | 16/57 |
| http://103.76.151.52:8181 | ID | 6280 | 3 | 5/21 |
| http://103.125.15.45:8181 | ID | 3966 | 3 | 21/58 |
| http://103.125.212.130:8080 | ID | 3999 | 3 | 34/182 |
| http://103.176.97.57:8082 | ID | 5533 | 3 | 28/94 |
| http://103.176.97.208:8082 | ID | 3995 | 3 | 33/100 |
| http://103.193.144.15:8080 | ID | 4359 | 3 | 23/135 |
| http://108.137.124.195:8998 | ID | 2184 | 3 | 77/221 |
| http://113.192.48.37:8080 | ID | 7880 | 3 | 3/3 |
| http://157.15.67.45:8080 | ID | 5063 | 3 | 5/7 |
| http://157.20.121.149:8080 | ID | 6972 | 3 | 5/11 |
| http://160.19.18.115:3127 | ID | 5998 | 3 | 46/209 |
| http://163.52.215.250:8080 | ID | 2932 | 3 | 6/9 |
| http://210.87.93.57:8080 | ID | 5481 | 3 | 4/10 |
| http://20.235.56.94:8080 | IN | 1226 | 3 | 44/48 |
| http://103.24.23.49:8080 | IN | 2632 | 3 | 5/15 |
| http://81.90.158.110:3128 | IR | 1596 | 3 | 26/135 |
