# Proxy status

Generated 2026-12-22T23:57:02Z by `harvest.py`.

- **2312** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3708** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25010** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 188/600 (31%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2947 |
| socks5 | 756 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 799 |
| US | 306 |
| ?? | 274 |
| PH | 180 |
| MX | 179 |
| CO | 152 |
| TH | 119 |
| BR | 107 |
| BD | 106 |
| VE | 106 |
| TR | 101 |
| IN | 90 |
| RU | 79 |
| EC | 59 |
| UA | 55 |
| VN | 54 |
| DO | 51 |
| PK | 49 |
| KE | 47 |
| AR | 41 |
| PE | 39 |
| CN | 35 |
| ZA | 35 |
| CL | 32 |
| KH | 32 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 2 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 64 | 64 | 7 | 2026-12-22 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 113 | 113 | 31 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 50 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 292 | 292 | 13 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 336 | 336 | 59 | 2026-12-22 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 401 | 401 | 126 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 435 | 435 | 287 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1727 | 1727 | 395 | 2026-12-22 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1747 | 1747 | 112 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1589 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1875 | 1875 | 202 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2042 | 2035 | 686 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2287 | 2280 | 1546 | 2026-12-22 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7557 | 7557 | 5856 | 2026-12-22 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14477 | 14470 | 2037 | 2026-12-22 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1942 | 49 | 132/176 |
| http://51.85.44.162:31819 | IL | 1463 | 29 | 79/118 |
| http://141.94.22.37:3128 | FR | 692 | 26 | 77/82 |
| http://78.12.246.160:9906 | MX | 2492 | 24 | 71/182 |
| http://51.85.44.162:8089 | IL | 1510 | 19 | 68/116 |
| http://176.111.37.5:39811 | HK | 1017 | 11 | 246/266 |
| http://181.188.203.40:999 | EC | 2342 | 9 | 79/163 |
| http://18.222.28.236:1256 | US | 1165 | 9 | 63/138 |
| http://18.217.248.118:8000 | US | 1086 | 8 | 41/105 |
| http://154.59.56.74:999 | VE | 2741 | 8 | 156/229 |
| http://185.219.128.140:8888 | GB | 1581 | 7 | 15/27 |
| http://20.235.56.94:8080 | IN | 1148 | 7 | 48/52 |
| http://78.12.136.220:443 | MX | 1295 | 7 | 67/188 |
| http://45.186.6.104:3128 | EC | 858 | 6 | 231/244 |
| http://45.240.232.61:8080 | EG | 1258 | 6 | 111/246 |
| http://213.131.85.28:1981 | EG | 1139 | 6 | 34/79 |
| http://103.133.26.50:8080 | ID | 1280 | 6 | 112/167 |
| http://103.133.26.72:8080 | ID | 1259 | 6 | 130/192 |
| http://103.133.26.73:3128 | ID | 1318 | 6 | 147/244 |
| http://51.16.4.39:1461 | IL | 2243 | 6 | 78/250 |
| http://45.136.253.145:3128 | TH | 1090 | 6 | 55/70 |
| http://154.59.56.76:999 | VE | 3532 | 6 | 158/226 |
| http://13.245.183.150:8182 | ZA | 2664 | 6 | 91/234 |
| socks5://202.4.101.249:9090 | BD | 6849 | 6 | 31/84 |
| http://190.123.83.137:999 | AR | 2753 | 5 | 76/103 |
| http://38.44.17.142:999 | DO | 2520 | 5 | 37/58 |
| http://43.155.62.157:443 | HK | 856 | 5 | 133/169 |
| http://103.130.61.60:8081 | ID | 1200 | 5 | 5/5 |
| http://103.130.61.61:8081 | ID | 1884 | 5 | 213/266 |
| http://103.133.26.119:8080 | ID | 1637 | 5 | 112/176 |
| http://103.165.41.114:3128 | ID | 4110 | 5 | 22/45 |
| http://102.211.147.161:8080 | KE | 1516 | 5 | 10/21 |
| http://195.158.8.123:3128 | UZ | 2094 | 5 | 171/264 |
| http://38.172.160.16:999 | VE | 1642 | 5 | 128/217 |
| http://38.172.181.0:999 | VE | 3742 | 5 | 98/173 |
| http://154.59.56.73:999 | VE | 1808 | 5 | 162/238 |
| http://13.245.161.189:51292 | ZA | 2196 | 5 | 75/226 |
| socks5://31.13.239.6:1080 | BG | 6382 | 5 | 10/34 |
| socks5://213.231.6.18:1080 | UA | 3670 | 5 | 12/26 |
| http://190.60.60.37:8080 | CO | 2184 | 4 | 27/138 |
| http://38.188.247.12:999 | DO | 1351 | 4 | 43/109 |
| http://190.12.150.244:999 | EC | 978 | 4 | 198/262 |
| http://196.204.80.108:1981 | EG | 2835 | 4 | 8/29 |
| http://103.153.190.42:8080 | ID | 4870 | 4 | 26/147 |
| http://40.192.70.191:11223 | IN | 2590 | 4 | 55/110 |
| http://116.80.49.78:6000 | JP | 1687 | 4 | 6/8 |
| http://116.80.49.152:6000 | JP | 4730 | 4 | 6/8 |
| http://180.190.25.181:8082 | PH | 5575 | 4 | 6/9 |
| http://56.228.13.15:443 | SE | 1147 | 4 | 74/180 |
| http://18.144.86.139:23407 | US | 2426 | 4 | 66/230 |
| http://54.198.140.56:4562 | US | 1842 | 4 | 57/165 |
| http://129.158.199.197:80 | US | 243 | 4 | 4/4 |
| http://173.205.202.33:8181 | US | 525 | 4 | 49/149 |
| socks5://87.228.195.70:1080 | CY | 1768 | 4 | 5/6 |
| socks5://102.223.123.27:1080 | KM | 3817 | 4 | 13/27 |
| socks5://129.222.104.91:1080 | NE | 5248 | 4 | 7/8 |
| socks5://81.196.198.208:1080 | RO | 2949 | 4 | 13/34 |
| socks5://91.225.170.25:1080 | UA | 1482 | 4 | 7/9 |
| socks5://24.121.176.155:1080 | US | 3594 | 4 | 28/91 |
| socks5://197.211.242.45:1080 | ZW | 5385 | 4 | 10/23 |
| http://16.51.53.116:23517 | AU | 3793 | 3 | 81/182 |
| http://103.146.54.25:8080 | BD | 1529 | 3 | 21/92 |
| http://179.84.72.179:8085 | BR | 2286 | 3 | 3/3 |
| http://201.28.86.18:61804 | BR | 1665 | 3 | 52/87 |
| http://16.174.124.173:425 | CA | 3399 | 3 | 79/234 |
| http://45.225.207.171:999 | CL | 3787 | 3 | 10/34 |
| http://123.115.234.41:8888 | CN | 3595 | 3 | 3/3 |
| http://131.221.43.249:8080 | CO | 2852 | 3 | 13/52 |
| http://190.109.22.229:999 | CO | 3632 | 3 | 8/12 |
| http://200.10.31.156:999 | CO | 7035 | 3 | 3/3 |
| http://38.50.165.123:999 | DO | 3194 | 3 | 68/251 |
| http://190.112.201.75:999 | DO | 5432 | 3 | 7/43 |
| http://177.234.217.43:999 | EC | 5709 | 3 | 91/239 |
| http://41.196.16.233:1981 | EG | 1232 | 3 | 10/16 |
| http://45.245.208.180:8080 | EG | 1276 | 3 | 94/139 |
| http://197.164.101.13:1976 | EG | 1206 | 3 | 3/3 |
| http://37.187.109.70:10111 | FR | 1339 | 3 | 92/266 |
| http://102.164.252.150:8080 | GQ | 2533 | 3 | 91/225 |
| http://85.137.245.60:8888 | HK | 2220 | 3 | 12/17 |
| http://45.190.13.17:999 | HN | 2730 | 3 | 15/56 |
| http://49.156.23.65:8082 | ID | 5648 | 3 | 12/40 |
| http://103.170.97.65:8080 | ID | 3926 | 3 | 3/3 |
| http://121.101.133.96:8080 | ID | 1314 | 3 | 37/174 |
| http://160.19.18.165:8181 | ID | 4640 | 3 | 59/166 |
| http://160.22.221.29:8080 | ID | 6795 | 3 | 7/11 |
| http://163.61.245.9:8080 | ID | 5998 | 3 | 3/3 |
| http://185.129.213.210:8080 | IR | 4723 | 3 | 7/40 |
| http://38.199.250.4:999 | MX | 6734 | 3 | 3/3 |
| http://78.14.19.3:3125 | MX | 1643 | 3 | 52/126 |
| http://78.14.19.3:3128 | MX | 2015 | 3 | 83/226 |
| http://148.230.227.72:999 | MX | 7641 | 3 | 3/3 |
| http://201.139.180.42:999 | MX | 3162 | 3 | 16/49 |
| http://43.216.197.62:26130 | MY | 3033 | 3 | 90/234 |
| http://122.52.202.231:8080 | PH | 1651 | 3 | 5/20 |
| http://203.177.217.222:8082 | PH | 4427 | 3 | 93/211 |
| http://180.180.156.70:80 | TH | 4159 | 3 | 37/123 |
| http://180.180.156.117:80 | TH | 1577 | 3 | 32/128 |
| http://203.150.128.214:8080 | TH | 5636 | 3 | 7/9 |
| http://131.222.213.79:8080 | TR | 6383 | 3 | 8/20 |
| http://201.4.68.252:8080 | TR | 2824 | 3 | 12/52 |
