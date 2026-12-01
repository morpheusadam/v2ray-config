# Proxy status

Generated 2026-12-01T03:35:02Z by `harvest.py`.

- **1195** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2811** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24149** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 139/600 (23%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2360 |
| socks5 | 428 |
| socks4 | 23 |

| country | entries |
|---|---|
| ID | 718 |
| CO | 140 |
| PH | 130 |
| MX | 121 |
| US | 113 |
| RU | 105 |
| CN | 104 |
| NL | 101 |
| TH | 81 |
| VE | 79 |
| PK | 71 |
| VN | 71 |
| BR | 68 |
| IN | 63 |
| BD | 60 |
| TR | 58 |
| AR | 40 |
| EC | 40 |
| EG | 38 |
| DE | 37 |
| DO | 31 |
| PE | 28 |
| SG | 27 |
| CA | 25 |
| HK | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 9 | 9 | 3 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 141 | 141 | 15 | 2026-12-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 33 | 2026-12-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 173 | 173 | 41 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 204 | 204 | 57 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-01 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 419 | 419 | 98 | 2026-12-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 627 | 627 | 459 | 2026-12-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 447 | 2026-12-01 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1239 | 1239 | 118 | 2026-12-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1588 | 1588 | 311 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1121 | 2026-12-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1861 | 1861 | 231 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2099 | 2099 | 742 | 2026-12-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2109 | 2109 | 1278 | 2026-12-01 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5904 | 5904 | 4782 | 2026-12-01 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11144 | 11144 | 1713 | 2026-12-01 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 902 | 94 | 204/223 |
| http://130.110.103.245:3128 | SA | 1174 | 69 | 205/223 |
| http://45.155.226.177:3128 | HK | 608 | 32 | 37/39 |
| http://20.98.234.24:8080 | US | 214 | 27 | 27/27 |
| socks5://69.55.49.177:38182 | US | 1055 | 27 | 67/78 |
| http://103.237.102.191:11111 | DE | 758 | 26 | 210/223 |
| http://45.135.95.185:3128 | RU | 2506 | 21 | 21/21 |
| http://50.238.106.26:3128 | US | 302 | 19 | 19/19 |
| http://158.247.125.5:9443 | CO | 486 | 18 | 18/18 |
| http://216.125.18.67:3128 | US | 679 | 18 | 18/18 |
| http://45.65.138.48:999 | CO | 5211 | 15 | 120/223 |
| http://129.153.97.250:9443 | US | 306 | 15 | 15/15 |
| http://190.12.150.244:999 | EC | 1477 | 14 | 165/219 |
| http://45.65.137.218:999 | CO | 1395 | 13 | 100/188 |
| http://172.104.210.252:1080 | US | 306 | 11 | 11/11 |
| http://20.235.56.94:8080 | IN | 1227 | 9 | 9/9 |
| http://43.155.62.157:443 | HK | 5803 | 8 | 105/126 |
| http://52.128.238.98:18080 | HK | 206 | 8 | 31/38 |
| http://103.130.61.61:8081 | ID | 5114 | 7 | 185/223 |
| socks5://37.18.73.60:5566 | RU | 1994 | 7 | 64/120 |
| http://15.229.149.81:1080 | BR | 1930 | 6 | 72/125 |
| http://15.229.149.81:3128 | BR | 2563 | 6 | 89/133 |
| http://201.28.86.18:61804 | BR | 1447 | 6 | 32/44 |
| http://102.244.78.61:8087 | CM | 1264 | 6 | 84/113 |
| http://181.78.195.137:999 | EC | 5243 | 6 | 91/223 |
| http://197.164.101.11:1976 | EG | 1446 | 6 | 16/23 |
| http://154.59.56.72:999 | VE | 2351 | 6 | 135/182 |
| http://103.21.150.15:3128 | VN | 1102 | 6 | 18/35 |
| socks5://186.26.95.249:61445 | BR | 1175 | 6 | 53/207 |
| socks5://45.194.33.12:30001 | HK | 1628 | 6 | 45/99 |
| socks5://45.194.33.12:30002 | HK | 1482 | 6 | 43/67 |
| socks5://203.189.135.73:1080 | KH | 6737 | 6 | 54/205 |
| http://91.134.141.4:3128 | FR | 696 | 5 | 18/25 |
| http://141.94.22.37:3128 | FR | 669 | 5 | 36/39 |
| http://38.47.185.111:443 | ID | 6472 | 5 | 5/5 |
| http://46.209.30.11:8080 | IR | 4305 | 5 | 51/86 |
| http://38.7.23.105:999 | MX | 3769 | 5 | 13/28 |
| http://47.129.105.10:56945 | SG | 5879 | 5 | 38/140 |
| http://123.121.127.248:8888 | CN | 1920 | 4 | 11/17 |
| http://181.78.1.229:999 | CO | 7497 | 4 | 6/13 |
| http://38.44.17.142:999 | DO | 4583 | 4 | 12/15 |
| http://45.186.6.104:3128 | EC | 672 | 4 | 190/201 |
| http://177.234.217.92:999 | EC | 2974 | 4 | 48/72 |
| http://177.234.217.93:999 | EC | 3003 | 4 | 59/82 |
| http://41.196.16.231:1981 | EG | 1138 | 4 | 13/52 |
| http://45.240.232.62:8080 | EG | 5307 | 4 | 89/209 |
| http://213.131.85.28:1976 | EG | 1105 | 4 | 26/37 |
| http://213.131.85.28:1981 | EG | 1095 | 4 | 18/36 |
| http://38.199.88.1:999 | GT | 477 | 4 | 25/43 |
| http://103.133.26.50:8080 | ID | 1470 | 4 | 88/124 |
| http://103.133.26.72:8080 | ID | 2254 | 4 | 95/149 |
| http://103.133.26.73:3128 | ID | 1404 | 4 | 112/201 |
| http://206.135.47.107:999 | MX | 3073 | 4 | 50/93 |
| http://67.206.213.202:3120 | PR | 5891 | 4 | 40/136 |
| http://45.136.253.145:3128 | TH | 1166 | 4 | 20/27 |
| http://69.87.216.54:7989 | US | 284 | 4 | 89/168 |
| http://190.94.213.244:999 | VE | 6270 | 4 | 5/10 |
| socks5://5.252.155.29:1080 | DE | 1809 | 4 | 5/6 |
| socks5://123.58.219.171:10808 | HK | 1396 | 4 | 164/223 |
| socks5://103.239.52.100:1080 | KH | 2286 | 4 | 42/198 |
| socks5://31.77.18.217:10000 | SE | 961 | 4 | 4/4 |
| http://35.183.29.62:19094 | CA | 2281 | 3 | 35/138 |
| http://151.241.86.129:999 | CL | 3532 | 3 | 27/162 |
| http://114.244.216.30:8888 | CN | 6798 | 3 | 3/3 |
| http://114.244.221.178:8888 | CN | 1298 | 3 | 78/146 |
| http://114.249.219.234:8888 | CN | 5099 | 3 | 13/19 |
| http://179.1.134.73:3128 | CO | 4127 | 3 | 6/12 |
| http://157.100.63.247:999 | EC | 1323 | 3 | 12/20 |
| http://41.128.77.76:1981 | EG | 1394 | 3 | 78/177 |
| http://78.40.211.252:3128 | FI | 1810 | 3 | 5/11 |
| http://173.212.207.102:1214 | FR | 1534 | 3 | 12/13 |
| http://45.186.106.145:3128 | GT | 7637 | 3 | 24/56 |
| http://103.149.239.42:8080 | ID | 7996 | 3 | 7/42 |
| http://103.156.14.15:8080 | ID | 6442 | 3 | 29/156 |
| http://103.170.97.210:7777 | ID | 5492 | 3 | 24/121 |
| http://103.176.97.208:8082 | ID | 7468 | 3 | 25/61 |
| http://140.227.61.201:3128 | JP | 2738 | 3 | 71/215 |
| http://154.73.28.79:8080 | LY | 4651 | 3 | 46/217 |
| http://148.244.252.142:999 | MX | 3757 | 3 | 25/55 |
| http://79.174.63.114:8081 | RU | 3578 | 3 | 7/21 |
| http://104.168.132.240:3128 | US | 4572 | 3 | 3/3 |
| http://104.168.133.113:3128 | US | 4983 | 3 | 3/3 |
| http://137.31.54.211:80 | US | 528 | 3 | 3/3 |
| http://137.31.55.10:80 | US | 405 | 3 | 3/3 |
| http://137.31.55.10:9443 | US | 408 | 3 | 3/3 |
| http://137.31.55.11:80 | US | 362 | 3 | 3/3 |
| http://137.31.55.11:9443 | US | 399 | 3 | 3/3 |
| http://137.31.55.106:80 | US | 364 | 3 | 3/3 |
| http://38.183.184.15:999 | VE | 3388 | 3 | 10/20 |
| http://154.59.56.78:999 | VE | 7505 | 3 | 124/179 |
| socks5://184.107.141.142:1080 | CA | 945 | 3 | 3/3 |
| socks5://65.21.252.66:10806 | FI | 2914 | 3 | 31/140 |
| socks5://103.180.123.111:1080 | ID | 5938 | 3 | 4/15 |
| socks5://45.77.27.98:10802 | JP | 6025 | 3 | 3/3 |
| socks5://43.155.143.227:1080 | KR | 1732 | 3 | 10/13 |
| socks5://45.74.31.47:7703 | NL | 6688 | 3 | 3/3 |
| socks5://119.73.109.210:1080 | PK | 2988 | 3 | 31/107 |
| socks5://81.23.187.118:1080 | RU | 2588 | 3 | 28/135 |
| socks5://94.141.178.82:1088 | RU | 1181 | 3 | 23/90 |
| socks5://213.27.29.153:51000 | RU | 2400 | 3 | 6/12 |
