# Proxy status

Generated 2026-12-02T15:46:01Z by `harvest.py`.

- **1781** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3660** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24662** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 234/600 (39%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3236 |
| socks5 | 403 |
| socks4 | 21 |

| country | entries |
|---|---|
| ID | 906 |
| ?? | 290 |
| PH | 183 |
| CO | 156 |
| MX | 138 |
| NL | 125 |
| US | 106 |
| BR | 103 |
| CN | 103 |
| TH | 103 |
| RU | 96 |
| TR | 91 |
| VE | 88 |
| IN | 87 |
| BD | 84 |
| PK | 77 |
| EC | 58 |
| VN | 55 |
| AR | 53 |
| DO | 49 |
| DE | 43 |
| ZA | 43 |
| SG | 32 |
| EG | 31 |
| CL | 29 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 1 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-02 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 34 | 2026-12-02 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 76 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 157 | 157 | 46 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 171 | 171 | 57 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 229 | 229 | 24 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 373 | 373 | 90 | 2026-12-02 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 422 | 422 | 293 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1058 | 1058 | 182 | 2026-12-02 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1235 | 1235 | 84 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1121 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1770 | 1770 | 196 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2071 | 2071 | 690 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2125 | 2125 | 1175 | 2026-12-02 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5935 | 5935 | 4809 | 2026-12-02 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13265 | 13265 | 2503 | 2026-12-02 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2286 | 97 | 207/226 |
| http://45.155.226.177:3128 | HK | 4798 | 35 | 40/42 |
| http://20.98.234.24:8080 | US | 75 | 30 | 30/30 |
| http://103.237.102.191:11111 | DE | 1402 | 29 | 213/226 |
| http://45.135.95.185:3128 | RU | 1263 | 24 | 24/24 |
| http://45.65.137.218:999 | CO | 4928 | 16 | 103/191 |
| http://172.104.210.252:1080 | US | 124 | 14 | 14/14 |
| http://43.155.62.157:443 | HK | 5119 | 11 | 108/129 |
| http://103.130.61.61:8081 | ID | 6734 | 10 | 188/226 |
| http://15.229.149.81:1080 | BR | 2739 | 9 | 75/128 |
| http://15.229.149.81:3128 | BR | 1662 | 9 | 92/136 |
| http://102.244.78.61:8087 | CM | 1218 | 9 | 87/116 |
| http://91.134.141.4:3128 | FR | 493 | 8 | 21/28 |
| http://141.94.22.37:3128 | FR | 496 | 8 | 39/42 |
| http://38.47.185.111:443 | ID | 6600 | 8 | 8/8 |
| http://45.186.6.104:3128 | EC | 624 | 7 | 193/204 |
| http://45.240.232.62:8080 | EG | 6803 | 7 | 92/212 |
| socks5://123.58.219.171:10808 | HK | 1344 | 7 | 167/226 |
| http://157.100.63.247:999 | EC | 3065 | 6 | 15/23 |
| socks5://184.107.141.142:1080 | CA | 772 | 6 | 6/6 |
| http://45.161.128.36:8080 | BR | 6470 | 5 | 10/25 |
| http://114.246.207.179:8888 | CN | 6683 | 5 | 17/28 |
| http://45.245.208.180:8080 | EG | 3326 | 5 | 71/99 |
| http://103.125.174.83:8080 | ID | 3897 | 5 | 25/87 |
| http://103.147.135.32:8082 | ID | 2073 | 5 | 16/26 |
| http://128.199.121.61:9090 | SG | 1214 | 5 | 115/146 |
| http://34.43.46.91:443 | US | 365 | 5 | 209/226 |
| http://34.43.46.91:80 | US | 364 | 5 | 218/226 |
| socks5://130.255.95.177:4080 | IQ | 2384 | 5 | 31/116 |
| socks5://104.222.245.104:20000 | US | 548 | 5 | 5/5 |
| http://16.26.208.68:18596 | AU | 3531 | 4 | 67/191 |
| http://213.169.33.12:8001 | BG | 6482 | 4 | 13/58 |
| http://200.126.94.179:999 | CL | 2961 | 4 | 17/51 |
| http://102.244.78.61:8080 | CM | 1176 | 4 | 91/115 |
| http://102.244.78.61:8082 | CM | 1184 | 4 | 90/115 |
| http://102.244.78.61:8083 | CM | 1177 | 4 | 91/114 |
| http://102.244.78.61:8084 | CM | 1178 | 4 | 86/114 |
| http://102.244.78.61:8088 | CM | 1177 | 4 | 87/114 |
| http://102.244.78.61:8089 | CM | 1222 | 4 | 87/114 |
| http://114.246.206.101:8888 | CN | 6751 | 4 | 9/20 |
| http://123.121.105.195:8888 | CN | 2528 | 4 | 6/10 |
| http://131.221.42.249:4040 | CO | 3125 | 4 | 13/25 |
| http://190.7.138.78:8080 | CO | 3275 | 4 | 66/155 |
| http://15.217.214.40:56263 | ES | 1982 | 4 | 46/186 |
| http://18.166.56.240:51400 | HK | 2932 | 4 | 21/60 |
| http://203.86.122.227:3128 | HK | 1337 | 4 | 4/4 |
| http://103.144.54.71:8082 | ID | 2546 | 4 | 62/162 |
| http://103.171.245.124:8090 | ID | 7956 | 4 | 17/63 |
| http://103.204.46.2:8090 | ID | 6975 | 4 | 18/102 |
| http://43.128.144.133:18080 | KR | 2620 | 4 | 4/4 |
| http://59.15.44.65:3128 | KR | 924 | 4 | 4/4 |
| http://206.135.47.109:999 | MX | 3812 | 4 | 22/47 |
| http://193.124.33.31:2052 | RU | 1366 | 4 | 16/20 |
| http://167.99.74.174:9090 | SG | 1173 | 4 | 128/186 |
| http://1.20.101.19:443 | TH | 5122 | 4 | 28/93 |
| http://45.55.139.13:5533 | US | 3928 | 4 | 4/4 |
| socks5://183.60.148.6:20000 | CN | 3884 | 4 | 4/4 |
| socks5://79.137.207.45:1080 | DE | 5820 | 4 | 4/4 |
| socks5://91.107.179.68:10809 | DE | 7362 | 4 | 85/159 |
| socks5://95.216.8.124:1083 | FI | 1719 | 4 | 4/4 |
| socks5://5.255.117.250:1080 | NL | 627 | 4 | 65/211 |
| socks5://95.3.92.2:1080 | TR | 5272 | 4 | 27/122 |
| socks5://104.222.242.132:20167 | US | 455 | 4 | 4/4 |
| http://200.70.35.2:8080 | AR | 2942 | 3 | 35/104 |
| http://102.244.78.61:8081 | CM | 1232 | 3 | 87/112 |
| http://114.246.197.252:8888 | CN | 3923 | 3 | 49/145 |
| http://114.249.208.142:8888 | CN | 7306 | 3 | 11/18 |
| http://114.249.233.148:8888 | CN | 7655 | 3 | 16/22 |
| http://120.136.23.176:3128 | CN | 2477 | 3 | 5/16 |
| http://120.136.23.176:80 | CN | 5640 | 3 | 5/16 |
| http://120.136.23.176:8800 | CN | 1336 | 3 | 5/15 |
| http://24.152.58.22:999 | CO | 6585 | 3 | 26/201 |
| http://177.93.33.55:999 | CO | 621 | 3 | 23/47 |
| http://18.157.159.247:13401 | DE | 4638 | 3 | 49/186 |
| http://38.50.165.182:999 | DO | 4364 | 3 | 27/99 |
| http://177.234.217.43:999 | EC | 1684 | 3 | 76/199 |
| http://34.96.238.40:8080 | HK | 1133 | 3 | 27/157 |
| http://45.198.20.246:8080 | ID | 7212 | 3 | 30/88 |
| http://103.162.54.157:8080 | ID | 4533 | 3 | 22/133 |
| http://103.163.80.172:8085 | ID | 4739 | 3 | 18/56 |
| http://103.189.223.19:7557 | ID | 2906 | 3 | 16/55 |
| http://160.19.146.210:2022 | ID | 6493 | 3 | 44/169 |
| http://125.16.33.58:80 | IN | 5239 | 3 | 14/61 |
| http://154.201.127.158:8080 | IN | 1174 | 3 | 12/30 |
| http://185.142.156.203:80 | IR | 6008 | 3 | 41/91 |
| http://45.43.60.220:8080 | JP | 2969 | 3 | 128/225 |
| http://49.156.44.116:8080 | KH | 3249 | 3 | 27/60 |
| http://103.25.79.178:4700 | MM | 4253 | 3 | 6/10 |
| http://45.174.243.160:999 | MX | 5755 | 3 | 40/170 |
| http://206.135.47.110:999 | MX | 3316 | 3 | 53/97 |
| http://219.94.75.2:8080 | MY | 2727 | 3 | 7/24 |
| http://77.238.247.132:3128 | NL | 530 | 3 | 9/18 |
| http://144.124.251.24:10007 | NL | 631 | 3 | 90/175 |
| http://144.124.251.24:10008 | NL | 572 | 3 | 95/157 |
| http://144.124.251.24:10082 | NL | 624 | 3 | 90/174 |
| http://144.124.251.24:10185 | NL | 612 | 3 | 86/158 |
| http://144.124.251.24:10216 | NL | 658 | 3 | 103/175 |
| http://144.124.251.24:10261 | NL | 603 | 3 | 91/158 |
| http://144.124.251.24:10431 | NL | 688 | 3 | 89/174 |
| http://144.124.251.24:10453 | NL | 558 | 3 | 95/163 |
