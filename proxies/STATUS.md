# Proxy status

Generated 2026-12-27T18:47:24Z by `harvest.py`.

- **1465** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3535** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24916** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 162/600 (27%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3081 |
| socks5 | 451 |
| socks4 | 3 |

| country | entries |
|---|---|
| ID | 894 |
| ?? | 539 |
| PH | 165 |
| CO | 149 |
| MX | 146 |
| BR | 98 |
| BD | 94 |
| VE | 92 |
| US | 88 |
| IN | 87 |
| TH | 86 |
| TR | 83 |
| RU | 65 |
| EC | 58 |
| PK | 56 |
| UA | 48 |
| KE | 44 |
| PE | 40 |
| DO | 38 |
| AR | 37 |
| VN | 31 |
| IR | 29 |
| ZA | 29 |
| CL | 25 |
| CN | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 2 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 61 | 61 | 3 | 2026-12-27 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-27 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 118 | 118 | 33 | 2026-12-27 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 65 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 211 | 211 | 3 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 213 | 213 | 23 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 353 | 353 | 86 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 398 | 398 | 248 | 2026-12-27 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-27 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1201 | 1201 | 82 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1228 | 1228 | 206 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1137 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1691 | 1691 | 147 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2036 | 2029 | 639 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2189 | 2182 | 1272 | 2026-12-27 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7833 | 7833 | 6042 | 2026-12-27 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13916 | 13909 | 1581 | 2026-12-27 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2340 | 58 | 141/185 |
| http://141.94.22.37:3128 | FR | 829 | 35 | 86/91 |
| http://176.111.37.5:39811 | HK | 997 | 20 | 255/275 |
| http://85.137.245.60:8888 | HK | 7102 | 12 | 21/26 |
| http://78.14.19.3:3128 | MX | 1413 | 12 | 92/235 |
| http://43.212.249.212:3128 | TW | 2648 | 11 | 11/11 |
| http://102.244.78.61:8081 | CM | 1860 | 10 | 120/161 |
| http://20.98.234.24:8080 | US | 403 | 10 | 77/79 |
| http://103.161.16.194:60099 | VN | 1211 | 10 | 10/10 |
| socks5://57.128.231.218:1005 | PL | 3186 | 10 | 12/21 |
| socks5://57.128.231.218:1006 | PL | 3579 | 10 | 11/19 |
| socks5://57.128.231.218:1008 | PL | 3152 | 10 | 11/19 |
| socks5://57.128.231.218:1009 | PL | 1901 | 10 | 12/20 |
| http://42.96.12.16:55555 | ?? | 1383 | 9 | 9/9 |
| http://52.74.26.202:8080 | ?? | 868 | 9 | 9/9 |
| http://52.195.147.51:3128 | JP | 1798 | 8 | 94/239 |
| http://43.202.114.177:7428 | KR | 6553 | 8 | 99/189 |
| http://154.59.56.72:999 | VE | 3057 | 8 | 169/234 |
| http://194.224.186.253:8000 | ?? | 2265 | 8 | 8/8 |
| http://108.137.124.195:8998 | ID | 3724 | 7 | 87/234 |
| socks5://91.237.241.106:1080 | UA | 6122 | 7 | 15/25 |
| http://35.43.246.3:28152 | ES | 1239 | 6 | 34/90 |
| http://43.216.197.62:26130 | MY | 3769 | 6 | 98/243 |
| http://18.224.94.46:18058 | US | 1110 | 6 | 50/121 |
| http://200.59.191.27:999 | VE | 3212 | 6 | 183/270 |
| socks5://121.169.46.116:1090 | KR | 1458 | 6 | 184/275 |
| socks5://171.253.94.71:1040 | ?? | 1650 | 6 | 6/6 |
| http://190.188.131.87:8080 | AR | 3237 | 5 | 57/189 |
| http://103.140.167.232:8080 | BD | 4691 | 5 | 8/18 |
| http://35.183.29.62:8181 | CA | 4344 | 5 | 92/243 |
| http://35.183.78.223:58093 | CA | 1765 | 5 | 84/173 |
| http://197.164.101.13:1976 | EG | 1857 | 5 | 10/12 |
| http://43.155.62.157:443 | HK | 4133 | 5 | 139/178 |
| http://15.232.45.244:3127 | ID | 5202 | 5 | 80/235 |
| http://38.211.24.89:7777 | ID | 6295 | 5 | 6/10 |
| http://160.22.45.6:8080 | ID | 6655 | 5 | 40/156 |
| http://187.245.214.243:999 | MX | 2564 | 5 | 8/13 |
| http://201.218.175.249:999 | MX | 4530 | 5 | 8/12 |
| http://43.216.197.62:24344 | MY | 2717 | 5 | 54/137 |
| http://38.158.83.193:999 | PE | 3105 | 5 | 44/139 |
| http://18.144.86.139:23407 | US | 2951 | 5 | 73/239 |
| http://27.75.193.247:3128 | ?? | 7473 | 5 | 5/5 |
| http://43.213.46.8:1080 | ?? | 1908 | 5 | 5/5 |
| http://43.213.46.8:3128 | ?? | 2004 | 5 | 5/5 |
| http://43.213.72.152:3128 | ?? | 2056 | 5 | 5/5 |
| http://43.213.79.120:3128 | ?? | 1919 | 5 | 5/5 |
| http://161.246.52.57:3128 | ?? | 3355 | 5 | 5/5 |
| http://182.253.151.55:3128 | ?? | 2749 | 5 | 5/5 |
| socks5://82.149.217.54:1080 | RU | 2838 | 5 | 23/102 |
| http://109.236.45.95:8989 | AL | 3654 | 4 | 85/271 |
| http://3.26.199.107:1234 | AU | 2594 | 4 | 79/188 |
| http://3.26.199.107:9904 | AU | 2532 | 4 | 69/185 |
| http://35.183.29.62:19094 | CA | 1446 | 4 | 55/190 |
| http://102.244.78.61:8080 | CM | 1823 | 4 | 123/164 |
| http://102.244.78.61:8082 | CM | 1810 | 4 | 124/164 |
| http://102.244.78.61:8083 | CM | 1818 | 4 | 126/163 |
| http://102.244.78.61:8084 | CM | 1802 | 4 | 117/163 |
| http://102.244.78.61:8085 | CM | 1812 | 4 | 125/165 |
| http://102.244.78.61:8086 | CM | 1832 | 4 | 117/163 |
| http://102.244.78.61:8087 | CM | 1897 | 4 | 121/165 |
| http://102.244.78.61:8088 | CM | 1781 | 4 | 121/163 |
| http://102.244.78.61:8089 | CM | 1830 | 4 | 120/163 |
| http://102.244.78.61:8090 | CM | 1855 | 4 | 122/167 |
| http://38.211.76.65:999 | CO | 6732 | 4 | 43/196 |
| http://190.12.150.244:999 | EC | 2072 | 4 | 205/271 |
| http://31.58.57.82:1111 | ID | 4070 | 4 | 19/71 |
| http://103.28.112.184:8080 | ID | 4718 | 4 | 10/29 |
| http://103.184.181.71:8080 | ID | 5237 | 4 | 6/11 |
| http://103.227.186.254:6080 | ID | 6427 | 4 | 6/12 |
| http://182.253.73.13:443 | ID | 6230 | 4 | 36/109 |
| http://202.146.230.102:8080 | ID | 4035 | 4 | 38/169 |
| http://202.154.18.80:8082 | ID | 6370 | 4 | 7/16 |
| http://94.183.51.134:8080 | IR | 6685 | 4 | 5/12 |
| http://38.225.34.109:999 | PE | 7620 | 4 | 8/22 |
| http://119.93.64.216:8082 | PH | 6160 | 4 | 41/188 |
| http://154.59.56.78:999 | VE | 2617 | 4 | 157/231 |
| http://36.64.181.83:8080 | ?? | 5994 | 4 | 5/9 |
| http://38.210.179.4:999 | ?? | 2238 | 4 | 4/4 |
| http://157.66.16.38:8070 | ?? | 3489 | 4 | 4/4 |
| http://180.178.127.71:8080 | ?? | 5517 | 4 | 5/9 |
| http://181.78.95.217:999 | ?? | 7214 | 4 | 7/9 |
| http://45.117.60.148:443 | BD | 2423 | 3 | 6/16 |
| http://103.132.187.30:8080 | BD | 4720 | 3 | 8/13 |
| http://177.66.42.70:999 | BR | 6230 | 3 | 11/57 |
| http://185.191.239.248:3128 | CH | 7688 | 3 | 178/274 |
| http://38.211.68.70:999 | CO | 4620 | 3 | 36/185 |
| http://131.100.50.158:3128 | CO | 6159 | 3 | 45/157 |
| http://131.221.42.249:4040 | CO | 3630 | 3 | 34/74 |
| http://177.93.33.246:999 | CO | 5066 | 3 | 7/22 |
| http://177.234.217.91:999 | EC | 5269 | 3 | 32/61 |
| http://43.252.107.151:8080 | ID | 7980 | 3 | 6/12 |
| http://45.198.11.183:9191 | ID | 2209 | 3 | 5/16 |
| http://103.87.85.198:80 | ID | 2763 | 3 | 10/23 |
| http://103.97.141.137:8082 | ID | 4442 | 3 | 29/70 |
| http://103.129.92.138:8082 | ID | 3073 | 3 | 29/108 |
| http://103.130.61.61:8081 | ID | 2364 | 3 | 219/275 |
| http://103.139.126.41:3128 | ID | 4044 | 3 | 22/96 |
| http://103.146.38.23:1111 | ID | 2226 | 3 | 6/16 |
| http://103.147.246.124:8080 | ID | 5386 | 3 | 8/22 |
| http://103.170.97.67:8080 | ID | 1294 | 3 | 8/12 |
