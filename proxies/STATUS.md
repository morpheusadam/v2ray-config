# Proxy status

Generated 2026-12-03T15:43:01Z by `harvest.py`.

- **2320** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3754** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24356** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 204/600 (34%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3359 |
| socks5 | 376 |
| socks4 | 19 |

| country | entries |
|---|---|
| ID | 936 |
| ?? | 368 |
| PH | 190 |
| CO | 167 |
| MX | 148 |
| NL | 121 |
| BR | 105 |
| VE | 104 |
| US | 97 |
| TH | 94 |
| RU | 91 |
| IN | 90 |
| TR | 89 |
| BD | 85 |
| CN | 83 |
| PK | 82 |
| EC | 67 |
| DO | 55 |
| AR | 49 |
| VN | 45 |
| ZA | 41 |
| CL | 36 |
| DE | 30 |
| EG | 29 |
| KE | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 2 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-03 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 133 | 133 | 36 | 2026-12-03 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 81 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 162 | 162 | 59 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 187 | 187 | 21 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 291 | 291 | 75 | 2026-12-03 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 495 | 495 | 54 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 498 | 498 | 326 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 446 | 2026-12-03 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1190 | 1190 | 91 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1536 | 1536 | 190 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1126 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1735 | 1735 | 344 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1815 | 1815 | 1053 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1845 | 1845 | 671 | 2026-12-03 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5944 | 5944 | 4815 | 2026-12-03 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11776 | 11776 | 2129 | 2026-12-03 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 770 | 98 | 208/227 |
| http://45.155.226.177:3128 | HK | 612 | 36 | 41/43 |
| http://20.98.234.24:8080 | US | 77 | 31 | 31/31 |
| http://103.237.102.191:11111 | DE | 536 | 30 | 214/227 |
| http://45.135.95.185:3128 | RU | 1072 | 25 | 25/25 |
| http://45.65.137.218:999 | CO | 4216 | 17 | 104/192 |
| http://172.104.210.252:1080 | US | 129 | 15 | 15/15 |
| http://43.155.62.157:443 | HK | 3342 | 12 | 109/130 |
| http://103.130.61.61:8081 | ID | 4902 | 11 | 189/227 |
| http://15.229.149.81:1080 | BR | 1614 | 10 | 76/129 |
| http://15.229.149.81:3128 | BR | 1627 | 10 | 93/137 |
| http://91.134.141.4:3128 | FR | 487 | 9 | 22/29 |
| http://141.94.22.37:3128 | FR | 509 | 9 | 40/43 |
| http://45.186.6.104:3128 | EC | 664 | 8 | 194/205 |
| http://45.240.232.62:8080 | EG | 3237 | 8 | 93/213 |
| socks5://123.58.219.171:10808 | HK | 1314 | 8 | 168/227 |
| http://157.100.63.247:999 | EC | 4712 | 7 | 16/24 |
| http://45.161.128.36:8080 | BR | 3116 | 6 | 11/26 |
| http://45.245.208.180:8080 | EG | 1088 | 6 | 72/100 |
| http://103.125.174.83:8080 | ID | 2816 | 6 | 26/88 |
| http://103.147.135.32:8082 | ID | 1983 | 6 | 17/27 |
| http://34.43.46.91:80 | US | 446 | 6 | 219/227 |
| http://16.26.208.68:18596 | AU | 5461 | 5 | 68/192 |
| http://200.126.94.179:999 | CL | 6997 | 5 | 18/52 |
| http://102.244.78.61:8083 | CM | 1180 | 5 | 92/115 |
| http://102.244.78.61:8089 | CM | 1181 | 5 | 88/115 |
| http://123.121.105.195:8888 | CN | 3101 | 5 | 7/11 |
| http://131.221.42.249:4040 | CO | 1516 | 5 | 14/26 |
| http://18.166.56.240:51400 | HK | 6306 | 5 | 22/61 |
| http://203.86.122.227:3128 | HK | 1335 | 5 | 5/5 |
| http://103.144.54.71:8082 | ID | 1740 | 5 | 63/163 |
| http://43.128.144.133:18080 | KR | 2325 | 5 | 5/5 |
| socks5://183.60.148.6:20000 | CN | 1893 | 5 | 5/5 |
| socks5://5.255.117.250:1080 | NL | 738 | 5 | 66/212 |
| http://102.244.78.61:8081 | CM | 1227 | 4 | 88/113 |
| http://114.249.208.142:8888 | CN | 7517 | 4 | 12/19 |
| http://114.249.233.148:8888 | CN | 2174 | 4 | 17/23 |
| http://38.50.165.182:999 | DO | 614 | 4 | 28/100 |
| http://34.96.238.40:8080 | HK | 1143 | 4 | 28/158 |
| http://103.163.80.172:8085 | ID | 4775 | 4 | 19/57 |
| http://160.19.146.210:2022 | ID | 6975 | 4 | 45/170 |
| http://125.16.33.58:80 | IN | 1730 | 4 | 15/62 |
| http://185.142.156.203:80 | IR | 1241 | 4 | 42/92 |
| http://45.43.60.220:8080 | JP | 7023 | 4 | 129/226 |
| http://49.156.44.116:8080 | KH | 3332 | 4 | 28/61 |
| http://219.94.75.2:8080 | MY | 6027 | 4 | 8/25 |
| http://77.238.247.132:3128 | NL | 523 | 4 | 10/19 |
| http://180.191.120.247:5050 | PH | 5283 | 4 | 27/137 |
| http://192.203.0.142:999 | PR | 2958 | 4 | 38/155 |
| http://4.144.146.21:80 | SG | 1176 | 4 | 109/119 |
| http://31.57.178.255:8181 | SG | 5993 | 4 | 50/221 |
| http://176.236.222.13:8080 | TR | 1234 | 4 | 20/57 |
| http://194.124.37.118:8080 | TR | 4265 | 4 | 17/64 |
| http://38.172.181.0:999 | VE | 2571 | 4 | 73/134 |
| http://45.232.152.2:8080 | AR | 2024 | 3 | 16/50 |
| http://18.231.214.206:14559 | BR | 2402 | 3 | 58/205 |
| http://177.20.167.139:8080 | BR | 6758 | 3 | 25/100 |
| http://206.42.16.94:8080 | BR | 2752 | 3 | 20/100 |
| http://184.70.113.34:3128 | CA | 6647 | 3 | 62/225 |
| http://45.175.137.250:999 | CL | 1781 | 3 | 10/50 |
| http://102.244.78.61:8086 | CM | 1179 | 3 | 84/115 |
| http://114.249.214.42:8888 | CN | 7515 | 3 | 11/22 |
| http://114.249.231.106:8888 | CN | 1534 | 3 | 10/22 |
| http://114.249.233.219:8888 | CN | 6717 | 3 | 13/20 |
| http://123.121.123.216:8888 | CN | 1459 | 3 | 28/51 |
| http://38.9.213.86:999 | CO | 2373 | 3 | 11/29 |
| http://45.65.138.48:999 | CO | 3549 | 3 | 123/227 |
| http://158.247.125.5:9443 | CO | 404 | 3 | 21/22 |
| http://190.12.150.244:999 | EC | 1500 | 3 | 168/223 |
| http://173.212.207.102:1214 | FR | 6435 | 3 | 15/17 |
| http://38.7.24.17:8080 | HN | 4886 | 3 | 16/46 |
| http://179.49.113.230:999 | HN | 4365 | 3 | 43/158 |
| http://41.216.186.41:8080 | ID | 6282 | 3 | 49/153 |
| http://45.198.20.166:8080 | ID | 6865 | 3 | 43/221 |
| http://103.147.134.38:8082 | ID | 1555 | 3 | 13/26 |
| http://103.150.12.175:8080 | ID | 6683 | 3 | 24/64 |
| http://103.154.52.5:1111 | ID | 5677 | 3 | 11/58 |
| http://103.158.210.80:8082 | ID | 3656 | 3 | 78/217 |
| http://103.175.241.14:8082 | ID | 3567 | 3 | 7/27 |
| http://103.211.82.92:8080 | ID | 5783 | 3 | 32/125 |
| http://165.99.160.111:8082 | ID | 2558 | 3 | 14/59 |
| http://210.87.124.59:1111 | ID | 5698 | 3 | 4/11 |
| http://51.17.99.135:2024 | IL | 4180 | 3 | 49/144 |
| http://45.127.56.194:84 | IN | 6981 | 3 | 5/32 |
| http://103.161.30.1:83 | IN | 3981 | 3 | 6/30 |
| http://13.209.65.136:18108 | KR | 3741 | 3 | 34/125 |
| http://201.163.154.14:999 | MX | 1452 | 3 | 23/60 |
| http://206.135.80.194:999 | MX | 1643 | 3 | 17/49 |
| http://182.52.113.54:80 | TH | 5856 | 3 | 15/65 |
| http://109.224.242.201:8080 | TR | 3169 | 3 | 9/40 |
| http://116.204.166.153:8080 | TR | 4647 | 3 | 22/101 |
| http://74.62.179.122:8080 | US | 2221 | 3 | 23/101 |
| http://154.59.56.78:999 | VE | 3876 | 3 | 127/183 |
| http://38.156.137.160:999 | ?? | 3194 | 3 | 3/3 |
| http://43.153.123.79:80 | ?? | 1003 | 3 | 3/3 |
| http://213.131.85.27:1976 | ?? | 931 | 3 | 3/3 |
| socks5://101.36.104.46:10808 | JP | 1333 | 3 | 185/227 |
| socks5://175.107.30.126:1080 | PK | 5687 | 3 | 9/18 |
| socks5://84.253.122.42:1080 | RU | 2081 | 3 | 21/142 |
| socks5://95.31.115.101:9150 | RU | 5642 | 3 | 32/47 |
