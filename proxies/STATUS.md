# Proxy status

Generated 2026-12-26T21:22:38Z by `harvest.py`.

- **1540** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3690** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25364** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 120/600 (20%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3186 |
| socks5 | 497 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 958 |
| ?? | 513 |
| CO | 165 |
| PH | 159 |
| MX | 156 |
| US | 114 |
| BD | 104 |
| BR | 104 |
| VE | 99 |
| TH | 89 |
| TR | 88 |
| IN | 83 |
| PK | 59 |
| RU | 58 |
| EC | 57 |
| KE | 52 |
| UA | 52 |
| PE | 44 |
| DO | 43 |
| AR | 40 |
| VN | 33 |
| CN | 30 |
| ZA | 30 |
| IR | 29 |
| LY | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 2 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 58 | 58 | 7 | 2026-12-26 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-26 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 47 | 2026-12-26 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 67 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 207 | 207 | 3 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 225 | 225 | 32 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-26 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 359 | 359 | 65 | 2026-12-26 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 435 | 435 | 267 | 2026-12-26 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-26 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1170 | 1170 | 140 | 2026-12-26 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1201 | 1201 | 0 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1454 | 1447 | 635 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1122 | 2026-12-26 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1742 | 1742 | 283 | 2026-12-26 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-26 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1928 | 1921 | 1075 | 2026-12-26 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7795 | 7795 | 6082 | 2026-12-26 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14910 | 14903 | 2171 | 2026-12-26 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2370 | 57 | 140/184 |
| http://141.94.22.37:3128 | FR | 1587 | 34 | 85/90 |
| http://176.111.37.5:39811 | HK | 868 | 19 | 254/274 |
| http://103.130.61.60:8081 | ID | 6080 | 13 | 13/13 |
| http://85.137.245.60:8888 | HK | 3478 | 11 | 20/25 |
| http://78.14.19.3:3128 | MX | 4407 | 11 | 91/234 |
| http://43.212.249.212:3128 | TW | 1864 | 10 | 10/10 |
| http://102.244.78.61:8081 | CM | 1284 | 9 | 119/160 |
| http://13.209.65.136:18108 | KR | 3772 | 9 | 69/172 |
| http://20.98.234.24:8080 | US | 96 | 9 | 76/78 |
| http://103.161.16.194:60099 | VN | 3353 | 9 | 9/9 |
| socks5://57.128.231.218:1005 | PL | 4457 | 9 | 11/20 |
| socks5://57.128.231.218:1006 | PL | 4675 | 9 | 10/18 |
| socks5://57.128.231.218:1008 | PL | 2911 | 9 | 10/18 |
| socks5://57.128.231.218:1009 | PL | 2838 | 9 | 11/19 |
| http://18.230.23.72:25761 | BR | 3269 | 8 | 94/234 |
| http://43.198.78.37:9571 | HK | 5211 | 8 | 80/241 |
| http://42.96.12.16:55555 | ?? | 1793 | 8 | 8/8 |
| http://52.74.26.202:8080 | ?? | 1149 | 8 | 8/8 |
| http://160.19.18.165:8181 | ID | 3565 | 7 | 66/174 |
| http://52.195.147.51:3128 | JP | 4744 | 7 | 93/238 |
| http://43.202.114.177:7428 | KR | 5449 | 7 | 98/188 |
| http://154.59.56.72:999 | VE | 6398 | 7 | 168/233 |
| http://194.224.186.253:8000 | ?? | 655 | 7 | 7/7 |
| http://45.65.137.218:999 | CO | 3138 | 6 | 136/239 |
| http://108.137.124.195:8998 | ID | 2450 | 6 | 86/233 |
| http://13.245.161.189:51292 | ZA | 3359 | 6 | 82/234 |
| http://20.46.182.95:8080 | ?? | 4910 | 6 | 6/6 |
| socks5://95.56.242.36:1080 | KZ | 2705 | 6 | 15/49 |
| socks5://187.251.233.237:1080 | MX | 4364 | 6 | 12/18 |
| socks5://91.237.241.106:1080 | UA | 4045 | 6 | 14/24 |
| http://45.65.138.48:999 | CO | 2175 | 5 | 151/274 |
| http://35.43.246.3:28152 | ES | 1277 | 5 | 33/89 |
| http://103.171.240.91:8090 | ID | 2282 | 5 | 9/28 |
| http://160.22.45.50:8080 | ID | 3900 | 5 | 42/131 |
| http://192.188.80.54:1000 | ID | 2511 | 5 | 10/22 |
| http://13.203.226.116:4519 | IN | 1672 | 5 | 24/32 |
| http://40.192.70.191:11223 | IN | 2176 | 5 | 62/118 |
| http://185.142.156.203:80 | IR | 7089 | 5 | 57/139 |
| http://52.195.147.51:5001 | JP | 4619 | 5 | 75/234 |
| http://13.209.65.136:34155 | KR | 6479 | 5 | 53/141 |
| http://43.216.197.62:26130 | MY | 3024 | 5 | 97/242 |
| http://188.132.249.148:8080 | TR | 3365 | 5 | 25/113 |
| http://18.224.94.46:18058 | US | 1594 | 5 | 49/120 |
| http://98.94.14.234:36508 | US | 7640 | 5 | 72/234 |
| http://200.59.191.27:999 | VE | 5519 | 5 | 182/269 |
| socks5://121.169.46.116:1090 | KR | 3460 | 5 | 183/274 |
| socks5://171.253.94.71:1040 | ?? | 4778 | 5 | 5/5 |
| http://190.188.131.87:8080 | AR | 3583 | 4 | 56/188 |
| http://16.51.53.116:23517 | AU | 3440 | 4 | 87/190 |
| http://103.140.167.232:8080 | BD | 5278 | 4 | 7/17 |
| http://35.183.29.62:8181 | CA | 821 | 4 | 91/242 |
| http://35.183.78.223:58093 | CA | 1048 | 4 | 83/172 |
| http://35.183.78.223:6666 | CA | 1151 | 4 | 69/170 |
| http://197.164.101.13:1976 | EG | 3604 | 4 | 9/11 |
| http://43.155.62.157:443 | HK | 3019 | 4 | 138/177 |
| http://43.198.78.37:48065 | HK | 4471 | 4 | 57/230 |
| http://15.232.45.244:3127 | ID | 4631 | 4 | 79/234 |
| http://38.211.24.89:7777 | ID | 1698 | 4 | 5/9 |
| http://45.121.218.131:8080 | ID | 1523 | 4 | 6/12 |
| http://103.24.215.249:8082 | ID | 6396 | 4 | 47/170 |
| http://103.139.98.118:8080 | ID | 7116 | 4 | 45/258 |
| http://103.171.245.124:8090 | ID | 7807 | 4 | 25/111 |
| http://157.10.97.119:8080 | ID | 6538 | 4 | 7/11 |
| http://160.22.45.6:8080 | ID | 5036 | 4 | 39/155 |
| http://203.81.75.202:8080 | MM | 3984 | 4 | 45/252 |
| http://187.245.214.243:999 | MX | 1717 | 4 | 7/12 |
| http://201.77.110.129:999 | MX | 2785 | 4 | 29/110 |
| http://201.218.175.249:999 | MX | 855 | 4 | 7/11 |
| http://206.135.66.54:999 | MX | 5430 | 4 | 34/135 |
| http://43.216.197.62:24344 | MY | 2190 | 4 | 53/136 |
| http://38.158.83.193:999 | PE | 3183 | 4 | 43/138 |
| http://187.102.211.202:3128 | PE | 2767 | 4 | 57/184 |
| http://131.222.213.148:8080 | TR | 5097 | 4 | 11/22 |
| http://18.144.86.139:23407 | US | 3719 | 4 | 72/238 |
| http://27.75.193.247:3128 | ?? | 4687 | 4 | 4/4 |
| http://43.213.46.8:1080 | ?? | 2087 | 4 | 4/4 |
| http://43.213.46.8:3128 | ?? | 2436 | 4 | 4/4 |
| http://43.213.72.152:3128 | ?? | 1832 | 4 | 4/4 |
| http://43.213.79.120:3128 | ?? | 2556 | 4 | 4/4 |
| http://103.142.255.76:8081 | ?? | 6659 | 4 | 4/4 |
| http://114.246.200.83:8888 | ?? | 6917 | 4 | 4/4 |
| http://154.27.196.249:999 | ?? | 4127 | 4 | 4/4 |
| http://161.246.52.57:3128 | ?? | 4169 | 4 | 4/4 |
| http://182.253.151.55:3128 | ?? | 4015 | 4 | 4/4 |
| http://217.29.208.206:9999 | ?? | 3468 | 4 | 5/7 |
| socks5://82.149.217.54:1080 | RU | 1164 | 4 | 22/101 |
| socks5://1.10.186.131:1080 | TH | 4910 | 4 | 8/19 |
| socks5://160.119.151.50:1080 | UG | 4720 | 4 | 14/22 |
| socks5://124.120.108.240:1080 | ?? | 2783 | 4 | 6/8 |
| http://109.236.45.95:8989 | AL | 4565 | 3 | 84/270 |
| http://138.117.13.129:999 | AR | 6311 | 3 | 31/106 |
| http://3.26.199.107:1234 | AU | 3349 | 3 | 78/187 |
| http://3.26.199.107:9904 | AU | 3750 | 3 | 68/184 |
| http://143.208.152.62:3180 | BR | 4979 | 3 | 63/258 |
| http://35.183.29.62:19094 | CA | 968 | 3 | 54/189 |
| http://102.244.78.61:8080 | CM | 1480 | 3 | 122/163 |
| http://102.244.78.61:8082 | CM | 1282 | 3 | 123/163 |
| http://102.244.78.61:8083 | CM | 1464 | 3 | 125/162 |
| http://102.244.78.61:8084 | CM | 1260 | 3 | 116/162 |
