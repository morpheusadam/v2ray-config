# Proxy status

Generated 2026-12-25T19:43:42Z by `harvest.py`.

- **2202** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3752** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25549** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 222/600 (37%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3101 |
| socks5 | 642 |
| socks4 | 9 |

| country | entries |
|---|---|
| ID | 902 |
| ?? | 591 |
| US | 213 |
| PH | 170 |
| CO | 140 |
| MX | 137 |
| TH | 116 |
| BR | 99 |
| IN | 97 |
| BD | 94 |
| TR | 87 |
| VE | 84 |
| RU | 73 |
| PK | 64 |
| EC | 50 |
| UA | 46 |
| DO | 40 |
| KE | 40 |
| PE | 39 |
| VN | 35 |
| AR | 34 |
| CL | 29 |
| KH | 29 |
| ZA | 29 |
| LY | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 48 | 48 | 6 | 2026-12-25 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-25 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 44 | 2026-12-25 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 54 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 376 | 376 | 12 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 377 | 377 | 64 | 2026-12-25 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 473 | 473 | 93 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 625 | 625 | 394 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 444 | 2026-12-25 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1368 | 1368 | 241 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1719 | 1719 | 188 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1589 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1835 | 1835 | 324 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1926 | 1919 | 688 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2374 | 2367 | 1418 | 2026-12-25 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7765 | 7765 | 5919 | 2026-12-25 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 15301 | 15294 | 1933 | 2026-12-25 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1800 | 54 | 137/181 |
| http://141.94.22.37:3128 | FR | 570 | 31 | 82/87 |
| http://78.12.246.160:9906 | MX | 1570 | 29 | 76/187 |
| http://176.111.37.5:39811 | HK | 2302 | 16 | 251/271 |
| http://154.59.56.74:999 | VE | 2198 | 13 | 161/234 |
| http://103.130.61.60:8081 | ID | 2449 | 10 | 10/10 |
| http://195.158.8.123:3128 | UZ | 1693 | 10 | 176/269 |
| http://38.188.247.12:999 | DO | 3924 | 9 | 48/114 |
| http://16.174.124.173:425 | CA | 6023 | 8 | 84/239 |
| http://85.137.245.60:8888 | HK | 4119 | 8 | 17/22 |
| http://78.14.19.3:3125 | MX | 919 | 8 | 57/131 |
| http://78.14.19.3:3128 | MX | 1787 | 8 | 88/231 |
| http://16.26.208.68:18596 | AU | 3744 | 7 | 100/236 |
| http://131.221.42.249:4040 | CO | 2545 | 7 | 31/70 |
| http://43.212.249.212:3128 | TW | 1801 | 7 | 7/7 |
| socks5://46.175.184.20:1080 | UA | 2503 | 7 | 10/16 |
| http://13.239.253.213:3128 | AU | 2378 | 6 | 91/236 |
| http://15.223.187.219:55865 | CA | 1740 | 6 | 92/185 |
| http://16.174.124.173:4499 | CA | 2148 | 6 | 60/173 |
| http://102.244.78.61:8081 | CM | 1418 | 6 | 116/157 |
| http://18.157.159.247:13401 | DE | 1211 | 6 | 77/231 |
| http://63.180.203.233:37086 | DE | 950 | 6 | 85/231 |
| http://177.234.217.92:999 | EC | 3715 | 6 | 81/120 |
| http://177.234.217.235:999 | EC | 7014 | 6 | 134/240 |
| http://13.208.246.143:30425 | JP | 2435 | 6 | 47/221 |
| http://13.208.246.143:46557 | JP | 2374 | 6 | 83/231 |
| http://13.209.65.136:18108 | KR | 2201 | 6 | 66/169 |
| http://47.129.105.10:56945 | SG | 3377 | 6 | 67/188 |
| http://47.129.105.10:6147 | SG | 3087 | 6 | 80/188 |
| http://20.98.234.24:8080 | US | 220 | 6 | 73/75 |
| http://13.245.183.150:31346 | ZA | 2096 | 6 | 53/188 |
| http://103.161.16.194:60099 | ?? | 1474 | 6 | 6/6 |
| socks5://57.128.231.218:1005 | PL | 2927 | 6 | 8/17 |
| socks5://57.128.231.218:1006 | PL | 1901 | 6 | 7/15 |
| socks5://57.128.231.218:1007 | PL | 2847 | 6 | 7/15 |
| socks5://57.128.231.218:1008 | PL | 1443 | 6 | 7/15 |
| socks5://57.128.231.218:1009 | PL | 1391 | 6 | 8/16 |
| socks5://78.154.184.205:1080 | UA | 1596 | 6 | 8/9 |
| http://18.230.23.72:25761 | BR | 4440 | 5 | 91/231 |
| http://43.198.78.37:9571 | HK | 4658 | 5 | 77/238 |
| http://103.178.3.253:8818 | ID | 5373 | 5 | 47/224 |
| http://78.12.246.160:3128 | MX | 1523 | 5 | 64/187 |
| http://89.213.106.98:999 | MX | 5019 | 5 | 35/165 |
| http://18.222.231.188:55985 | US | 1485 | 5 | 46/122 |
| http://36.93.10.82:8080 | ?? | 4161 | 5 | 5/5 |
| http://42.96.12.16:55555 | ?? | 1597 | 5 | 5/5 |
| http://52.74.26.202:8080 | ?? | 1040 | 5 | 5/5 |
| http://161.248.56.240:3128 | ?? | 2920 | 5 | 5/5 |
| http://172.104.51.172:30000 | ?? | 1035 | 5 | 5/5 |
| socks5://117.250.26.169:1080 | IN | 4079 | 5 | 7/10 |
| socks5://110.34.3.158:1080 | NP | 3185 | 5 | 7/13 |
| http://190.123.83.137:999 | AR | 2468 | 4 | 80/108 |
| http://38.43.126.73:999 | CO | 5736 | 4 | 37/164 |
| http://63.180.203.233:1976 | DE | 907 | 4 | 56/183 |
| http://45.245.208.180:8080 | EG | 1108 | 4 | 98/144 |
| http://51.94.221.175:1857 | ES | 1048 | 4 | 78/212 |
| http://49.213.43.6:8080 | ID | 7717 | 4 | 31/101 |
| http://103.162.16.224:8080 | ID | 6561 | 4 | 45/171 |
| http://103.193.144.15:8080 | ID | 2308 | 4 | 27/144 |
| http://160.19.18.165:8181 | ID | 6481 | 4 | 63/171 |
| http://52.195.147.51:3128 | JP | 2230 | 4 | 90/235 |
| http://43.202.114.177:31192 | KR | 2396 | 4 | 76/181 |
| http://43.202.114.177:7428 | KR | 2625 | 4 | 95/185 |
| http://38.58.174.8:999 | MX | 2298 | 4 | 31/157 |
| http://187.245.214.245:999 | MX | 3586 | 4 | 24/31 |
| http://38.10.107.117:999 | PE | 6350 | 4 | 41/172 |
| http://56.228.13.15:443 | SE | 1038 | 4 | 78/185 |
| http://212.175.50.76:8085 | TR | 6568 | 4 | 7/13 |
| http://18.222.28.236:1256 | US | 1541 | 4 | 67/143 |
| http://38.172.181.0:999 | VE | 5418 | 4 | 102/178 |
| http://154.59.56.72:999 | VE | 4855 | 4 | 165/230 |
| http://13.245.183.150:8182 | ZA | 2321 | 4 | 95/239 |
| http://87.76.138.148:8080 | ?? | 1464 | 4 | 4/4 |
| http://181.67.114.147:999 | ?? | 1375 | 4 | 4/4 |
| http://181.78.95.30:999 | ?? | 6817 | 4 | 4/4 |
| http://187.245.214.246:999 | ?? | 502 | 4 | 5/7 |
| http://194.224.186.253:8000 | ?? | 1453 | 4 | 4/4 |
| http://195.62.50.236:8080 | ?? | 4908 | 4 | 5/6 |
| socks5://177.253.232.13:1080 | CO | 1417 | 4 | 6/11 |
| socks5://82.144.219.59:1080 | UA | 1855 | 4 | 10/33 |
| socks5://208.92.216.54:1080 | US | 287 | 4 | 32/120 |
| socks5://102.209.18.158:1080 | ?? | 5504 | 4 | 5/6 |
| http://181.114.61.17:8085 | AR | 6806 | 3 | 30/157 |
| http://190.15.194.72:8080 | AR | 3469 | 3 | 36/141 |
| http://213.169.52.101:8185 | BG | 3464 | 3 | 5/23 |
| http://49.0.190.114:3128 | BO | 3583 | 3 | 8/33 |
| http://38.19.43.185:999 | CO | 7419 | 3 | 53/184 |
| http://45.65.137.218:999 | CO | 4919 | 3 | 133/236 |
| http://131.221.43.210:4040 | CO | 1035 | 3 | 18/67 |
| http://177.234.217.82:999 | EC | 1924 | 3 | 63/168 |
| http://197.164.101.13:1981 | EG | 2059 | 3 | 5/7 |
| http://217.52.247.69:1976 | EG | 7068 | 3 | 5/8 |
| http://45.186.106.145:3128 | GT | 581 | 3 | 39/104 |
| http://103.146.38.53:1080 | ID | 7101 | 3 | 35/181 |
| http://103.188.173.66:8080 | ID | 5080 | 3 | 41/128 |
| http://103.255.132.92:8080 | ID | 3514 | 3 | 14/44 |
| http://108.137.124.195:8998 | ID | 4255 | 3 | 83/230 |
| http://160.25.174.37:8181 | ID | 4461 | 3 | 15/71 |
| http://160.236.2.21:3128 | ID | 2028 | 3 | 6/10 |
| http://165.99.86.236:8181 | ID | 2798 | 3 | 5/9 |
