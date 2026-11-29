# Proxy status

Generated 2026-11-29T21:18:21Z by `harvest.py`.

- **1272** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3131** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25046** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 138/600 (23%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2706 |
| socks5 | 409 |
| socks4 | 16 |

| country | entries |
|---|---|
| ID | 763 |
| ?? | 305 |
| PH | 138 |
| CO | 137 |
| NL | 131 |
| MX | 121 |
| US | 115 |
| BR | 90 |
| CN | 83 |
| VE | 82 |
| RU | 81 |
| IN | 69 |
| TH | 69 |
| BD | 66 |
| PK | 62 |
| TR | 61 |
| AR | 49 |
| EC | 48 |
| DO | 39 |
| DE | 29 |
| EG | 28 |
| KE | 28 |
| SG | 28 |
| ZA | 27 |
| VN | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 10 | 10 | 4 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 133 | 133 | 17 | 2026-11-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 35 | 2026-11-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 72 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 205 | 205 | 55 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 276 | 276 | 66 | 2026-11-29 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 521 | 521 | 152 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 543 | 543 | 369 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1184 | 1184 | 205 | 2026-11-29 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1223 | 1223 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1523 | 1523 | 299 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1649 | 1649 | 788 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1759 | 1759 | 1002 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1580 | 2026-11-29 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5860 | 5860 | 4731 | 2026-11-29 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12986 | 12986 | 2446 | 2026-11-29 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 952 | 92 | 202/221 |
| http://130.110.103.245:3128 | SA | 1771 | 67 | 203/221 |
| http://45.155.226.177:3128 | HK | 977 | 30 | 35/37 |
| http://4.144.146.21:80 | SG | 951 | 28 | 104/113 |
| http://189.51.168.164:999 | MX | 431 | 25 | 53/57 |
| http://20.98.234.24:8080 | US | 302 | 25 | 25/25 |
| socks5://69.55.49.177:38182 | US | 522 | 25 | 65/76 |
| http://103.237.102.191:11111 | DE | 914 | 24 | 208/221 |
| http://45.135.95.185:3128 | RU | 2098 | 19 | 19/19 |
| http://103.163.80.181:8085 | ID | 1286 | 17 | 17/17 |
| http://50.238.106.26:3128 | US | 2088 | 17 | 17/17 |
| http://158.247.125.5:9443 | CO | 542 | 16 | 16/16 |
| http://216.125.18.67:3128 | US | 1034 | 16 | 16/16 |
| http://185.191.239.248:3128 | CH | 1114 | 14 | 157/220 |
| http://102.244.78.61:8083 | CM | 1354 | 13 | 87/109 |
| http://45.65.138.48:999 | CO | 2356 | 13 | 118/221 |
| http://129.153.97.250:9443 | US | 97 | 13 | 13/13 |
| http://190.12.150.244:999 | EC | 896 | 12 | 163/217 |
| http://45.65.137.218:999 | CO | 2289 | 11 | 98/186 |
| http://198.244.254.77:3128 | GB | 5149 | 9 | 85/105 |
| socks5://172.104.210.252:1080 | US | 446 | 9 | 9/9 |
| http://185.238.236.226:58080 | PL | 7599 | 8 | 77/143 |
| http://45.185.163.111:999 | EC | 1361 | 7 | 27/41 |
| http://20.235.56.94:8080 | IN | 1141 | 7 | 7/7 |
| http://185.238.238.49:58080 | PL | 4831 | 7 | 91/215 |
| http://178.185.231.196:3128 | RU | 1139 | 7 | 7/7 |
| http://167.99.74.174:9090 | SG | 6179 | 7 | 124/181 |
| http://154.59.56.73:999 | VE | 1480 | 7 | 135/193 |
| http://43.155.62.157:443 | HK | 1376 | 6 | 103/124 |
| http://52.128.238.98:18080 | HK | 98 | 6 | 29/36 |
| http://43.202.114.177:7428 | KR | 3268 | 6 | 62/135 |
| http://189.51.168.165:999 | MX | 1019 | 6 | 119/133 |
| http://35.183.78.223:6666 | CA | 2741 | 5 | 34/117 |
| http://114.246.192.168:8888 | CN | 5043 | 5 | 10/22 |
| http://103.130.61.61:8081 | ID | 1449 | 5 | 183/221 |
| http://62.122.207.173:8080 | ?? | 6572 | 5 | 5/5 |
| http://123.121.116.218:8888 | ?? | 1619 | 5 | 5/5 |
| socks5://37.18.73.60:5566 | RU | 2197 | 5 | 62/118 |
| socks5://195.9.192.50:1080 | ?? | 6534 | 5 | 5/5 |
| http://15.229.149.81:1080 | BR | 2770 | 4 | 70/123 |
| http://15.229.149.81:3128 | BR | 2853 | 4 | 87/131 |
| http://201.28.86.18:61804 | BR | 2165 | 4 | 30/42 |
| http://102.244.78.61:8082 | CM | 1397 | 4 | 86/110 |
| http://102.244.78.61:8085 | CM | 1361 | 4 | 84/111 |
| http://102.244.78.61:8087 | CM | 1350 | 4 | 82/111 |
| http://102.244.78.61:8090 | CM | 1374 | 4 | 86/113 |
| http://111.196.30.74:8888 | CN | 2934 | 4 | 33/70 |
| http://114.249.208.142:8888 | CN | 3585 | 4 | 8/13 |
| http://114.249.226.144:8888 | CN | 6610 | 4 | 11/17 |
| http://114.249.233.219:8888 | CN | 1790 | 4 | 9/14 |
| http://221.202.27.194:10807 | CN | 4283 | 4 | 6/7 |
| http://186.96.111.214:999 | CO | 3095 | 4 | 109/210 |
| http://177.234.217.44:999 | EC | 4255 | 4 | 53/121 |
| http://181.78.195.137:999 | EC | 1529 | 4 | 89/221 |
| http://197.164.101.11:1976 | EG | 3479 | 4 | 14/21 |
| http://51.94.221.175:1857 | ES | 2209 | 4 | 53/162 |
| http://51.68.102.5:3128 | FR | 775 | 4 | 13/35 |
| http://38.7.24.17:8080 | HN | 1624 | 4 | 13/40 |
| http://45.198.11.162:9191 | ID | 7397 | 4 | 33/115 |
| http://160.22.45.114:8080 | ID | 3818 | 4 | 54/80 |
| http://201.165.146.146:999 | MX | 6166 | 4 | 18/61 |
| http://180.190.240.86:8082 | PH | 5069 | 4 | 17/53 |
| http://195.226.213.254:8888 | UA | 6080 | 4 | 82/219 |
| http://38.41.27.150:11201 | VE | 4739 | 4 | 45/136 |
| http://154.59.56.72:999 | VE | 1400 | 4 | 133/180 |
| http://154.59.56.76:999 | VE | 2518 | 4 | 130/181 |
| http://103.21.150.15:3128 | VN | 1126 | 4 | 16/33 |
| socks5://186.26.95.249:61445 | BR | 6848 | 4 | 51/205 |
| socks5://49.13.22.249:10805 | DE | 2308 | 4 | 80/139 |
| socks5://45.194.33.12:30001 | HK | 1031 | 4 | 43/97 |
| socks5://45.194.33.12:30002 | HK | 1470 | 4 | 41/65 |
| socks5://203.189.135.73:1080 | KH | 2871 | 4 | 52/203 |
| http://200.70.35.2:8080 | AR | 2128 | 3 | 31/99 |
| http://170.238.38.15:8080 | BR | 5971 | 3 | 43/219 |
| http://201.76.9.115:8080 | BR | 2916 | 3 | 32/146 |
| http://201.182.57.147:8080 | BR | 4204 | 3 | 23/73 |
| http://123.113.148.34:8888 | CN | 2608 | 3 | 4/6 |
| http://41.33.245.139:1981 | EG | 1211 | 3 | 32/59 |
| http://37.187.109.70:10111 | FR | 5353 | 3 | 79/221 |
| http://91.134.141.4:3128 | FR | 757 | 3 | 16/23 |
| http://141.94.22.37:3128 | FR | 759 | 3 | 34/37 |
| http://45.198.11.183:9191 | ID | 3919 | 3 | 27/102 |
| http://103.144.54.43:8082 | ID | 2074 | 3 | 25/95 |
| http://103.147.134.208:8082 | ID | 1337 | 3 | 6/21 |
| http://103.147.246.189:8181 | ID | 3547 | 3 | 7/13 |
| http://103.164.229.149:8080 | ID | 5453 | 3 | 12/56 |
| http://103.176.96.84:8082 | ID | 3963 | 3 | 53/159 |
| http://103.255.109.166:8082 | ID | 3394 | 3 | 13/21 |
| http://151.158.133.169:8080 | ID | 5506 | 3 | 12/45 |
| http://163.227.146.17:8181 | ID | 7572 | 3 | 5/12 |
| http://163.227.149.135:8080 | ID | 5469 | 3 | 41/216 |
| http://52.214.92.206:34783 | IE | 4438 | 3 | 25/75 |
| http://18.61.230.250:36925 | IN | 3791 | 3 | 53/188 |
| http://46.209.30.11:8080 | IR | 5977 | 3 | 49/84 |
| http://45.43.60.220:8080 | JP | 3463 | 3 | 124/220 |
| http://102.38.13.9:19000 | LY | 5690 | 3 | 10/53 |
| http://154.73.28.253:8080 | LY | 4684 | 3 | 22/53 |
| http://38.7.23.105:999 | MX | 6266 | 3 | 11/26 |
| http://49.146.57.200:8082 | PH | 5067 | 3 | 11/37 |
| http://119.93.83.106:8082 | PH | 7428 | 3 | 14/82 |
