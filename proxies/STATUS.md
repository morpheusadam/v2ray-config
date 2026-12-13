# Proxy status

Generated 2026-12-13T08:10:18Z by `harvest.py`.

- **764** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1653** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23500** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 91/600 (15%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1264 |
| socks5 | 381 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 346 |
| US | 136 |
| PH | 78 |
| MX | 75 |
| CO | 69 |
| BR | 57 |
| IN | 56 |
| VE | 50 |
| CN | 46 |
| PK | 38 |
| RU | 36 |
| BD | 33 |
| EC | 33 |
| TR | 31 |
| DO | 29 |
| TH | 29 |
| CA | 27 |
| UA | 26 |
| AR | 25 |
| AU | 24 |
| EG | 24 |
| VN | 22 |
| JP | 21 |
| HK | 17 |
| SG | 17 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 2 | 2 | 1 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 47 | 47 | 10 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 68 | 68 | 10 | 2026-12-13 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-13 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 46 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 189 | 189 | 23 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 229 | 229 | 153 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-13 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 531 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 562 | 562 | 124 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 626 | 626 | 21 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 698 | 698 | 306 | 2026-12-13 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1430 | 1430 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1781 | 1781 | 164 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1588 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1997 | 1997 | 1411 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2077 | 2077 | 680 | 2026-12-13 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6515 | 6515 | 5177 | 2026-12-13 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11934 | 11934 | 1817 | 2026-12-13 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2897 | 117 | 227/246 |
| http://15.229.149.81:3128 | BR | 1861 | 29 | 112/156 |
| http://45.186.6.104:3128 | EC | 653 | 27 | 213/224 |
| socks5://101.36.104.46:10808 | JP | 1077 | 22 | 204/246 |
| http://20.235.56.94:8080 | IN | 1237 | 21 | 31/32 |
| http://15.229.149.81:1080 | BR | 1915 | 10 | 94/148 |
| http://91.134.141.4:3128 | FR | 1366 | 10 | 33/48 |
| http://16.28.101.55:2080 | ZA | 2528 | 10 | 69/186 |
| http://13.239.253.213:29050 | AU | 2274 | 9 | 47/158 |
| http://16.51.53.116:23517 | AU | 2295 | 9 | 63/162 |
| http://15.223.187.219:55865 | CA | 936 | 9 | 68/160 |
| http://51.85.44.162:31819 | IL | 1257 | 9 | 59/98 |
| http://3.26.199.107:1234 | AU | 2136 | 8 | 53/159 |
| http://13.239.253.213:3128 | AU | 2524 | 8 | 67/211 |
| http://18.231.126.121:15444 | BR | 1910 | 8 | 53/186 |
| http://51.16.4.39:1461 | IL | 1420 | 8 | 60/230 |
| http://51.16.4.39:47142 | IL | 1308 | 8 | 45/162 |
| http://18.142.95.213:8095 | SG | 2171 | 8 | 55/206 |
| http://18.222.28.236:1256 | US | 1089 | 8 | 47/118 |
| http://34.43.46.91:443 | US | 886 | 8 | 226/246 |
| http://16.28.101.55:8480 | ZA | 2218 | 8 | 49/163 |
| http://43.202.114.177:7428 | KR | 2097 | 7 | 75/160 |
| http://78.14.19.3:3128 | MX | 1206 | 7 | 65/206 |
| http://13.215.184.250:3128 | SG | 3284 | 7 | 60/132 |
| http://16.174.124.173:425 | CA | 1318 | 6 | 60/214 |
| http://35.183.78.223:58093 | CA | 1079 | 6 | 59/144 |
| http://141.94.22.37:3128 | FR | 677 | 6 | 57/62 |
| http://203.86.122.227:3128 | HK | 1172 | 6 | 23/24 |
| http://43.207.113.167:7579 | JP | 2509 | 6 | 56/198 |
| http://187.245.214.245:999 | MX | 6107 | 6 | 6/6 |
| http://20.98.234.24:8080 | US | 221 | 6 | 49/50 |
| socks5://62.210.91.185:1080 | FR | 760 | 6 | 6/6 |
| http://16.174.124.173:4499 | CA | 1372 | 5 | 41/148 |
| http://43.198.78.37:9571 | HK | 3123 | 5 | 56/213 |
| http://15.232.45.244:3127 | ID | 3008 | 5 | 58/206 |
| http://13.233.172.115:57644 | IN | 2936 | 5 | 23/64 |
| http://15.152.38.117:48871 | JP | 1882 | 5 | 63/210 |
| http://15.152.38.117:5773 | JP | 1526 | 5 | 39/186 |
| http://52.195.147.51:3128 | JP | 1773 | 5 | 71/210 |
| http://34.43.46.91:80 | US | 3169 | 5 | 234/246 |
| http://13.245.183.150:31346 | ZA | 2302 | 5 | 35/163 |
| http://13.245.183.150:8182 | ZA | 1992 | 5 | 73/214 |
| socks5://5.255.109.35:1080 | NL | 2457 | 5 | 7/8 |
| http://3.26.199.107:9904 | AU | 2012 | 4 | 46/156 |
| http://16.26.208.68:18596 | AU | 2711 | 4 | 78/211 |
| http://16.51.5.77:16637 | AU | 2392 | 4 | 56/186 |
| http://16.51.53.116:8466 | AU | 2318 | 4 | 43/162 |
| http://18.230.23.72:25761 | BR | 2600 | 4 | 68/206 |
| http://18.230.23.72:26881 | BR | 1880 | 4 | 45/162 |
| http://18.231.214.206:14559 | BR | 2928 | 4 | 66/224 |
| http://18.157.159.247:13401 | DE | 772 | 4 | 56/206 |
| http://51.85.44.162:8089 | IL | 1420 | 4 | 49/96 |
| http://43.207.113.167:4921 | JP | 2383 | 4 | 50/197 |
| http://52.195.147.51:5001 | JP | 2455 | 4 | 57/206 |
| http://43.202.114.177:31192 | KR | 2412 | 4 | 55/156 |
| http://78.12.136.220:443 | MX | 998 | 4 | 48/168 |
| http://78.12.246.160:3128 | MX | 1380 | 4 | 40/162 |
| http://78.12.246.160:9906 | MX | 1236 | 4 | 51/162 |
| http://43.216.197.62:24344 | MY | 1996 | 4 | 31/108 |
| http://43.216.197.62:26130 | MY | 2717 | 4 | 73/214 |
| http://47.129.105.10:6147 | SG | 1811 | 4 | 60/163 |
| http://47.129.130.0:18799 | SG | 2373 | 4 | 44/162 |
| http://47.129.130.0:9898 | SG | 2616 | 4 | 57/163 |
| http://38.172.160.16:999 | VE | 7935 | 4 | 114/197 |
| socks5://45.207.219.34:1080 | HK | 6428 | 4 | 4/4 |
| socks5://212.112.115.211:1080 | KG | 1762 | 4 | 5/11 |
| socks5://5.255.97.22:1080 | NL | 1745 | 4 | 11/25 |
| socks5://104.222.245.104:20062 | US | 4345 | 4 | 4/4 |
| http://190.123.83.137:999 | AR | 2306 | 3 | 64/83 |
| http://16.51.5.77:58605 | AU | 2073 | 3 | 64/210 |
| http://111.201.101.131:8888 | CN | 2569 | 3 | 3/3 |
| http://114.244.213.240:8888 | CN | 6422 | 3 | 3/3 |
| http://123.121.123.216:8888 | CN | 3093 | 3 | 34/70 |
| http://38.44.17.142:999 | DO | 3035 | 3 | 25/38 |
| http://177.234.217.93:999 | EC | 3500 | 3 | 71/105 |
| http://51.17.99.116:37158 | IL | 1389 | 3 | 47/132 |
| http://51.17.99.116:40013 | IL | 1473 | 3 | 53/134 |
| http://18.61.230.250:36925 | IN | 2192 | 3 | 59/213 |
| http://13.208.246.143:46557 | JP | 3234 | 3 | 65/206 |
| http://78.12.136.220:54515 | MX | 1443 | 3 | 37/156 |
| http://56.228.13.15:443 | SE | 1073 | 3 | 61/160 |
| http://47.129.105.10:56945 | SG | 2681 | 3 | 48/163 |
| http://154.3.76.16:999 | VE | 4220 | 3 | 31/54 |
| socks5://168.138.9.147:1080 | AU | 3401 | 3 | 21/124 |
| socks5://47.247.129.218:1080 | IN | 7373 | 3 | 3/3 |
| socks5://194.44.116.31:8090 | UA | 1156 | 3 | 3/3 |
| socks5://69.87.200.101:20079 | US | 3306 | 3 | 4/5 |
| socks5://104.222.242.132:20147 | US | 4314 | 3 | 6/9 |
| http://16.176.232.186:1222 | AU | 2378 | 2 | 57/162 |
| http://213.169.33.8:8001 | BG | 6060 | 2 | 30/140 |
| http://15.223.187.219:35507 | CA | 1040 | 2 | 47/159 |
| http://185.191.239.248:3128 | CH | 6072 | 2 | 162/245 |
| http://111.192.28.178:8888 | CN | 5586 | 2 | 13/42 |
| http://111.196.24.150:8888 | CN | 1887 | 2 | 43/96 |
| http://114.249.208.179:8888 | CN | 3401 | 2 | 15/34 |
| http://114.249.221.91:8888 | CN | 3224 | 2 | 15/41 |
| http://45.65.137.218:999 | CO | 3325 | 2 | 120/211 |
| http://45.167.124.253:999 | CO | 4760 | 2 | 6/42 |
| http://186.96.111.214:999 | CO | 7159 | 2 | 116/235 |
| http://190.2.214.66:999 | CO | 6689 | 2 | 23/96 |
