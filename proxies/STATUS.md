# Proxy status

Generated 2026-12-05T21:16:04Z by `harvest.py`.

- **1650** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3446** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24038** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 80/600 (13%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3117 |
| socks5 | 320 |
| socks4 | 9 |

| country | entries |
|---|---|
| ID | 1018 |
| ?? | 362 |
| PH | 171 |
| CO | 153 |
| MX | 133 |
| BR | 101 |
| VE | 101 |
| TH | 96 |
| US | 88 |
| TR | 80 |
| CN | 79 |
| RU | 73 |
| BD | 72 |
| IN | 72 |
| EC | 55 |
| PK | 47 |
| DO | 46 |
| VN | 41 |
| NL | 40 |
| AR | 39 |
| PE | 32 |
| CL | 27 |
| DE | 27 |
| EG | 25 |
| JP | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 117 | 117 | 15 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 119 | 119 | 5 | 2026-12-05 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 39 | 2026-12-05 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 77 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 151 | 151 | 47 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 284 | 284 | 28 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 288 | 288 | 216 | 2026-12-05 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 919 | 919 | 169 | 2026-12-05 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1375 | 1375 | 138 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1129 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1727 | 1727 | 183 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1582 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2039 | 2039 | 726 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2064 | 2064 | 1286 | 2026-12-05 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6028 | 6028 | 4846 | 2026-12-05 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12131 | 12131 | 1987 | 2026-12-05 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 900 | 102 | 212/231 |
| http://45.155.226.177:3128 | HK | 1263 | 40 | 45/47 |
| http://20.98.234.24:8080 | US | 121 | 35 | 35/35 |
| http://45.135.95.185:3128 | RU | 2865 | 29 | 29/29 |
| http://43.155.62.157:443 | HK | 3188 | 16 | 113/134 |
| http://15.229.149.81:1080 | BR | 5086 | 14 | 80/133 |
| http://15.229.149.81:3128 | BR | 2131 | 14 | 97/141 |
| http://141.94.22.37:3128 | FR | 484 | 13 | 44/47 |
| http://45.186.6.104:3128 | EC | 633 | 12 | 198/209 |
| socks5://123.58.219.171:10808 | HK | 1635 | 12 | 172/231 |
| http://131.221.42.249:4040 | CO | 7267 | 9 | 18/30 |
| http://203.86.122.227:3128 | HK | 1392 | 9 | 9/9 |
| http://43.128.144.133:18080 | KR | 3022 | 9 | 9/9 |
| http://77.238.247.132:3128 | NL | 666 | 8 | 14/23 |
| http://4.144.146.21:80 | SG | 1153 | 8 | 113/123 |
| http://158.247.125.5:9443 | CO | 439 | 7 | 25/26 |
| http://190.12.150.244:999 | EC | 3311 | 7 | 172/227 |
| socks5://101.36.104.46:10808 | JP | 1493 | 7 | 189/231 |
| http://114.244.212.147:8888 | CN | 2795 | 6 | 20/30 |
| http://177.234.217.92:999 | EC | 2298 | 6 | 55/80 |
| http://103.97.141.137:8082 | ID | 2373 | 6 | 16/26 |
| http://20.235.56.94:8080 | IN | 1075 | 6 | 16/17 |
| http://154.3.76.16:999 | VE | 2777 | 6 | 25/39 |
| http://144.79.136.157:8181 | ?? | 5589 | 6 | 6/6 |
| http://213.131.85.27:1981 | ?? | 1433 | 6 | 6/6 |
| http://45.185.163.111:999 | EC | 4992 | 5 | 33/51 |
| http://103.153.134.62:1111 | ID | 3064 | 5 | 10/31 |
| http://103.169.129.8:8082 | ID | 2047 | 5 | 12/22 |
| http://163.227.146.38:8080 | ID | 2125 | 5 | 69/231 |
| http://52.214.92.206:5014 | IE | 5262 | 5 | 34/106 |
| http://152.32.77.213:8095 | PH | 3690 | 5 | 13/19 |
| http://185.238.236.226:58080 | PL | 752 | 5 | 84/153 |
| http://185.238.238.141:58080 | PL | 2427 | 5 | 75/229 |
| http://129.153.97.250:9443 | US | 3543 | 5 | 22/23 |
| http://38.172.160.16:999 | VE | 6580 | 5 | 108/182 |
| http://154.59.56.76:999 | VE | 4852 | 5 | 138/191 |
| http://137.31.54.52:80 | ?? | 481 | 5 | 6/11 |
| http://137.31.54.52:9443 | ?? | 494 | 5 | 6/11 |
| http://137.31.54.52:9480 | ?? | 483 | 5 | 6/11 |
| http://163.47.25.26:3128 | ?? | 6963 | 5 | 5/5 |
| http://223.204.49.161:8080 | ?? | 4393 | 5 | 5/5 |
| http://103.134.56.148:8080 | BD | 4783 | 4 | 52/173 |
| http://111.201.97.187:8888 | CN | 7055 | 4 | 7/13 |
| http://36.67.165.163:8080 | ID | 6297 | 4 | 14/71 |
| http://103.159.96.158:3127 | ID | 7011 | 4 | 53/215 |
| http://103.176.96.32:8082 | ID | 6169 | 4 | 59/224 |
| http://103.176.96.92:8082 | ID | 5390 | 4 | 12/28 |
| http://103.179.252.16:3128 | ID | 7755 | 4 | 12/50 |
| http://38.59.138.49:8080 | MX | 4482 | 4 | 14/49 |
| http://38.194.246.34:999 | MX | 4740 | 4 | 125/222 |
| http://124.83.118.108:8082 | PH | 7250 | 4 | 12/24 |
| http://171.5.133.119:8080 | TH | 4920 | 4 | 6/9 |
| http://38.183.184.15:999 | VE | 4003 | 4 | 14/28 |
| http://27.123.254.114:8082 | ?? | 7373 | 4 | 4/4 |
| http://42.119.35.186:3128 | ?? | 5343 | 4 | 4/4 |
| http://49.145.60.7:8080 | ?? | 1372 | 4 | 6/8 |
| http://49.151.193.233:8080 | ?? | 5459 | 4 | 4/4 |
| http://185.40.7.196:80 | ?? | 1812 | 4 | 4/4 |
| socks5://103.88.234.239:40011 | ?? | 3889 | 4 | 4/4 |
| http://45.232.0.2:8080 | AR | 4655 | 3 | 78/229 |
| http://103.136.200.129:8080 | BD | 3746 | 3 | 12/38 |
| http://179.184.163.133:44443 | BR | 4404 | 3 | 25/120 |
| http://102.244.78.61:8082 | CM | 1178 | 3 | 93/120 |
| http://111.192.17.85:8888 | CN | 2219 | 3 | 5/15 |
| http://114.246.194.159:8888 | CN | 2026 | 3 | 8/33 |
| http://114.249.217.203:8888 | CN | 2853 | 3 | 7/19 |
| http://123.113.149.18:8888 | CN | 3404 | 3 | 13/21 |
| http://123.121.105.195:8888 | CN | 1589 | 3 | 10/15 |
| http://123.121.122.142:8888 | CN | 3026 | 3 | 37/77 |
| http://38.211.76.201:999 | CO | 3651 | 3 | 35/63 |
| http://45.65.137.218:999 | CO | 1303 | 3 | 107/196 |
| http://191.102.72.74:8080 | CO | 4764 | 3 | 32/112 |
| http://177.234.217.84:999 | EC | 5192 | 3 | 46/78 |
| http://200.24.153.151:999 | EC | 2918 | 3 | 31/213 |
| http://138.117.231.133:999 | GT | 1466 | 3 | 22/73 |
| http://165.154.7.156:8888 | HK | 1193 | 3 | 30/90 |
| http://38.183.146.163:8080 | ID | 5893 | 3 | 44/204 |
| http://103.46.186.126:8080 | ID | 2526 | 3 | 33/97 |
| http://103.51.205.94:8080 | ID | 5283 | 3 | 19/68 |
| http://103.122.66.221:8080 | ID | 2602 | 3 | 40/176 |
| http://103.124.197.233:8080 | ID | 1376 | 3 | 13/66 |
| http://103.167.156.37:8083 | ID | 6073 | 3 | 5/21 |
| http://103.167.171.147:1111 | ID | 2637 | 3 | 29/61 |
| http://103.174.122.121:8080 | ID | 5361 | 3 | 19/45 |
| http://103.179.218.5:8080 | ID | 7893 | 3 | 20/69 |
| http://139.255.33.242:8080 | ID | 4894 | 3 | 8/66 |
| http://160.19.18.35:8080 | ID | 2318 | 3 | 11/32 |
| http://160.19.146.117:2022 | ID | 6221 | 3 | 43/194 |
| http://160.19.146.220:2022 | ID | 2878 | 3 | 44/190 |
| http://160.22.45.22:8097 | ID | 3275 | 3 | 11/31 |
| http://163.61.55.17:1234 | ID | 5976 | 3 | 22/141 |
| http://163.227.252.3:8080 | ID | 4222 | 3 | 20/62 |
| http://52.214.92.206:34783 | IE | 1963 | 3 | 29/85 |
| http://103.23.236.60:8080 | IN | 6253 | 3 | 5/24 |
| http://38.210.179.25:999 | MX | 7080 | 3 | 30/97 |
| http://148.244.252.142:999 | MX | 3911 | 3 | 29/63 |
| http://187.251.130.143:8081 | MX | 1547 | 3 | 29/58 |
| http://45.195.249.150:8080 | PH | 3213 | 3 | 7/29 |
| http://112.198.52.194:8080 | PH | 6657 | 3 | 49/230 |
| http://122.3.132.132:8082 | PH | 4948 | 3 | 29/167 |
