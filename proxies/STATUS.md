# Proxy status

Generated 2026-12-09T04:17:56Z by `harvest.py`.

- **810** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2512** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23230** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 74/600 (12%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2246 |
| socks5 | 265 |
| socks4 | 1 |

| country | entries |
|---|---|
| ID | 697 |
| CH | 210 |
| CO | 119 |
| PH | 111 |
| ?? | 107 |
| MX | 85 |
| TH | 84 |
| RU | 74 |
| US | 71 |
| VE | 71 |
| BR | 68 |
| TR | 61 |
| CN | 44 |
| DO | 43 |
| EC | 43 |
| BD | 40 |
| AR | 39 |
| IN | 38 |
| PK | 27 |
| VN | 23 |
| ZA | 23 |
| EG | 21 |
| PE | 21 |
| SY | 21 |
| KH | 18 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 1 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 76 | 76 | 23 | 2026-12-09 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 146 | 146 | 48 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 148 | 148 | 11 | 2026-12-09 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 55 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 157 | 157 | 35 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 224 | 224 | 85 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 260 | 260 | 195 | 2026-12-09 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 625 | 625 | 106 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-09 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1410 | 1410 | 164 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1148 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1744 | 1744 | 176 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1927 | 1927 | 1299 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2006 | 2006 | 669 | 2026-12-09 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6136 | 6136 | 4928 | 2026-12-09 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 10996 | 10996 | 1673 | 2026-12-09 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2762 | 109 | 219/238 |
| http://20.98.234.24:8080 | US | 394 | 42 | 42/42 |
| http://15.229.149.81:3128 | BR | 2055 | 21 | 104/148 |
| http://141.94.22.37:3128 | FR | 774 | 20 | 51/54 |
| http://45.186.6.104:3128 | EC | 947 | 19 | 205/216 |
| http://203.86.122.227:3128 | HK | 988 | 16 | 16/16 |
| http://190.12.150.244:999 | EC | 5905 | 14 | 179/234 |
| socks5://101.36.104.46:10808 | JP | 810 | 14 | 196/238 |
| http://20.235.56.94:8080 | IN | 2007 | 13 | 23/24 |
| http://102.244.78.61:8082 | CM | 1397 | 10 | 100/127 |
| socks5://101.36.104.239:10808 | JP | 840 | 8 | 193/238 |
| socks5://45.61.188.134:44499 | US | 624 | 8 | 111/205 |
| http://102.244.78.61:8080 | CM | 1412 | 7 | 98/127 |
| http://102.244.78.61:8083 | CM | 1399 | 7 | 100/126 |
| http://102.244.78.61:8084 | CM | 1398 | 7 | 94/126 |
| http://102.244.78.61:8085 | CM | 1395 | 7 | 96/128 |
| http://102.244.78.61:8086 | CM | 1409 | 7 | 92/126 |
| http://102.244.78.61:8087 | CM | 1404 | 7 | 96/128 |
| http://102.244.78.61:8088 | CM | 1413 | 7 | 95/126 |
| http://102.244.78.61:8089 | CM | 1399 | 7 | 95/126 |
| http://103.133.26.50:8080 | ID | 1174 | 7 | 101/139 |
| http://103.133.26.72:8080 | ID | 1132 | 7 | 108/164 |
| http://103.133.26.73:3128 | ID | 1224 | 7 | 125/216 |
| http://103.133.26.119:8080 | ID | 1616 | 7 | 92/148 |
| http://158.58.187.50:3128 | IR | 1456 | 7 | 12/15 |
| http://45.136.253.145:3128 | TH | 987 | 7 | 33/42 |
| http://213.131.85.28:1976 | EG | 1222 | 6 | 32/52 |
| http://103.163.80.181:8085 | ID | 1188 | 6 | 30/34 |
| http://158.58.187.50:8080 | IR | 1423 | 6 | 10/15 |
| http://41.196.16.232:1981 | EG | 1240 | 5 | 5/5 |
| http://3.96.141.200:8084 | CA | 4219 | 4 | 20/64 |
| http://38.188.247.12:999 | DO | 4290 | 4 | 28/81 |
| http://31.24.252.97:8080 | IQ | 6564 | 4 | 28/71 |
| http://185.181.8.174:808 | NL | 1829 | 4 | 4/4 |
| socks5://123.58.219.171:10808 | HK | 903 | 4 | 177/238 |
| socks5://5.255.117.250:1080 | NL | 975 | 4 | 73/223 |
| http://187.102.219.64:999 | AR | 6823 | 3 | 104/177 |
| http://123.121.105.195:8888 | CN | 6021 | 3 | 14/22 |
| http://45.65.137.218:999 | CO | 6239 | 3 | 113/203 |
| http://41.196.16.232:1976 | EG | 1223 | 3 | 3/3 |
| http://198.244.254.77:3128 | GB | 3880 | 3 | 97/122 |
| http://36.93.163.219:8080 | ID | 7402 | 3 | 31/163 |
| http://103.165.212.26:8080 | ID | 5811 | 3 | 39/195 |
| http://103.175.238.206:8082 | ID | 2006 | 3 | 47/175 |
| http://112.215.62.81:8080 | ID | 4634 | 3 | 42/158 |
| http://160.22.92.2:8080 | ID | 5531 | 3 | 13/70 |
| http://108.131.152.118:6296 | IE | 1013 | 3 | 6/32 |
| http://206.135.56.50:8080 | MX | 7104 | 3 | 69/197 |
| http://128.0.7.188:8085 | SY | 1401 | 3 | 10/36 |
| http://107.191.40.150:2011 | US | 369 | 3 | 4/18 |
| http://195.158.8.123:3128 | UZ | 4173 | 3 | 154/236 |
| http://38.41.0.60:11201 | VE | 4128 | 3 | 62/164 |
| http://38.172.181.0:999 | VE | 5341 | 3 | 81/145 |
| http://118.70.13.38:41857 | VN | 6617 | 3 | 26/148 |
| socks5://103.36.11.18:8199 | ID | 4932 | 3 | 18/59 |
| socks5://5.255.117.127:1080 | NL | 965 | 3 | 9/14 |
| socks5://37.18.73.60:5566 | RU | 7439 | 3 | 73/135 |
| socks5://37.194.229.37:1080 | RU | 1947 | 3 | 12/35 |
| socks5://104.222.245.104:20118 | US | 4320 | 3 | 7/8 |
| http://103.92.218.121:9514 | BD | 7885 | 2 | 41/174 |
| http://15.229.149.81:1080 | BR | 2414 | 2 | 86/140 |
| http://45.161.144.16:6666 | BR | 2448 | 2 | 24/108 |
| http://187.108.238.122:8080 | BR | 3083 | 2 | 28/88 |
| http://102.244.78.61:8081 | CM | 1396 | 2 | 95/124 |
| http://38.211.68.83:999 | CO | 5930 | 2 | 30/81 |
| http://45.179.246.65:999 | CO | 7465 | 2 | 31/159 |
| http://138.121.15.230:999 | CO | 5677 | 2 | 28/162 |
| http://179.1.241.200:999 | CO | 5493 | 2 | 58/189 |
| http://154.88.132.50:8080 | DO | 668 | 2 | 23/101 |
| http://177.234.217.93:999 | EC | 4924 | 2 | 66/97 |
| http://45.240.232.62:8080 | EG | 7048 | 2 | 96/224 |
| http://91.134.141.4:3128 | FR | 771 | 2 | 25/40 |
| http://34.105.252.3:3128 | GB | 799 | 2 | 67/120 |
| http://43.252.236.158:8080 | ID | 3602 | 2 | 39/232 |
| http://103.19.59.168:3125 | ID | 7238 | 2 | 10/64 |
| http://103.90.67.46:8080 | ID | 3878 | 2 | 17/65 |
| http://103.110.10.166:8181 | ID | 4565 | 2 | 51/201 |
| http://103.122.64.156:8080 | ID | 7833 | 2 | 44/180 |
| http://103.131.19.51:8080 | ID | 6610 | 2 | 34/138 |
| http://103.165.41.114:3128 | ID | 6791 | 2 | 7/17 |
| http://103.167.222.16:3128 | ID | 4579 | 2 | 35/132 |
| http://103.171.241.14:8080 | ID | 1167 | 2 | 28/105 |
| http://103.189.117.82:1111 | ID | 7900 | 2 | 43/151 |
| http://103.191.251.197:8080 | ID | 4422 | 2 | 30/177 |
| http://103.247.23.204:8080 | ID | 1258 | 2 | 24/78 |
| http://103.250.128.8:8082 | ID | 7210 | 2 | 26/99 |
| http://115.178.50.122:8080 | ID | 6075 | 2 | 20/88 |
| http://154.19.38.195:1111 | ID | 2484 | 2 | 46/192 |
| http://157.10.97.185:8080 | ID | 3046 | 2 | 2/2 |
| http://157.66.16.38:8070 | ID | 7407 | 2 | 27/148 |
| http://160.19.18.173:3125 | ID | 6445 | 2 | 34/115 |
| http://160.22.197.120:8080 | ID | 3547 | 2 | 36/136 |
| http://160.25.119.29:8080 | ID | 7809 | 2 | 49/177 |
| http://163.61.245.26:1452 | ID | 3598 | 2 | 23/68 |
| http://210.87.92.212:8080 | ID | 1359 | 2 | 20/106 |
| http://43.167.221.153:8080 | JP | 1833 | 2 | 2/2 |
| http://38.58.66.167:999 | MX | 652 | 2 | 23/94 |
| http://45.174.243.96:999 | MX | 5417 | 2 | 65/186 |
| http://187.251.130.143:80 | MX | 2749 | 2 | 32/66 |
| http://190.235.208.166:8080 | PE | 4008 | 2 | 2/2 |
