# Proxy status

Generated 2026-12-04T21:42:28Z by `harvest.py`.

- **1478** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3760** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24292** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 136/600 (23%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3363 |
| socks5 | 376 |
| socks4 | 21 |

| country | entries |
|---|---|
| ID | 1040 |
| ?? | 477 |
| PH | 195 |
| CO | 158 |
| MX | 147 |
| BR | 112 |
| VE | 101 |
| TH | 87 |
| US | 87 |
| BD | 83 |
| RU | 79 |
| IN | 78 |
| TR | 77 |
| PK | 75 |
| CN | 70 |
| EC | 62 |
| NL | 62 |
| DO | 46 |
| AR | 43 |
| VN | 40 |
| CL | 39 |
| ZA | 36 |
| DE | 33 |
| EG | 30 |
| PE | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 0 | 2026-12-04 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-04 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-04 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 128 | 128 | 14 | 2026-12-04 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 37 | 2026-12-04 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 65 | 2026-12-04 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 160 | 160 | 20 | 2026-12-04 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-04 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-04 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 259 | 259 | 71 | 2026-12-04 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 284 | 284 | 150 | 2026-12-04 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 367 | 367 | 268 | 2026-12-04 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-04 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-04 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-04 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-04 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-04 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1055 | 1055 | 219 | 2026-12-04 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1377 | 1377 | 153 | 2026-12-04 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1136 | 2026-12-04 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1798 | 1798 | 387 | 2026-12-04 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-04 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1883 | 1883 | 743 | 2026-12-04 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2037 | 2037 | 1218 | 2026-12-04 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5976 | 5976 | 4808 | 2026-12-04 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12102 | 12102 | 2000 | 2026-12-04 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 978 | 100 | 210/229 |
| http://45.155.226.177:3128 | HK | 932 | 38 | 43/45 |
| http://20.98.234.24:8080 | US | 408 | 33 | 33/33 |
| http://45.135.95.185:3128 | RU | 1800 | 27 | 27/27 |
| http://172.104.210.252:1080 | US | 381 | 17 | 17/17 |
| http://43.155.62.157:443 | HK | 838 | 14 | 111/132 |
| http://103.130.61.61:8081 | ID | 5525 | 13 | 191/229 |
| http://15.229.149.81:1080 | BR | 2807 | 12 | 78/131 |
| http://15.229.149.81:3128 | BR | 3499 | 12 | 95/139 |
| http://141.94.22.37:3128 | FR | 789 | 11 | 42/45 |
| http://45.186.6.104:3128 | EC | 889 | 10 | 196/207 |
| socks5://123.58.219.171:10808 | HK | 928 | 10 | 170/229 |
| http://45.161.128.36:8080 | BR | 4622 | 8 | 13/28 |
| http://131.221.42.249:4040 | CO | 2302 | 7 | 16/28 |
| http://203.86.122.227:3128 | HK | 1009 | 7 | 7/7 |
| http://43.128.144.133:18080 | KR | 6352 | 7 | 7/7 |
| socks5://5.255.117.250:1080 | NL | 953 | 7 | 68/214 |
| http://114.249.233.148:8888 | CN | 1235 | 6 | 19/25 |
| http://77.238.247.132:3128 | NL | 748 | 6 | 12/21 |
| http://4.144.146.21:80 | SG | 860 | 6 | 111/121 |
| http://45.65.138.48:999 | CO | 2627 | 5 | 125/229 |
| http://158.247.125.5:9443 | CO | 689 | 5 | 23/24 |
| http://190.12.150.244:999 | EC | 5021 | 5 | 170/225 |
| http://154.59.56.78:999 | VE | 6112 | 5 | 129/185 |
| http://38.156.137.160:999 | ?? | 2512 | 5 | 5/5 |
| socks5://101.36.104.46:10808 | JP | 4458 | 5 | 187/229 |
| http://138.122.251.1:8080 | BR | 7811 | 4 | 21/69 |
| http://35.183.29.62:8181 | CA | 3520 | 4 | 62/197 |
| http://114.244.212.147:8888 | CN | 3001 | 4 | 18/28 |
| http://123.113.148.34:8888 | CN | 4282 | 4 | 8/14 |
| http://38.188.247.12:999 | DO | 5179 | 4 | 22/72 |
| http://177.234.217.92:999 | EC | 5418 | 4 | 53/78 |
| http://198.244.254.77:3128 | GB | 2746 | 4 | 91/113 |
| http://38.226.242.71:8080 | ID | 5345 | 4 | 56/168 |
| http://38.226.243.61:8080 | ID | 6751 | 4 | 39/132 |
| http://103.97.141.137:8082 | ID | 1755 | 4 | 14/24 |
| http://103.98.117.98:8080 | ID | 7635 | 4 | 24/69 |
| http://103.133.26.50:8080 | ID | 1268 | 4 | 93/130 |
| http://103.133.26.72:8080 | ID | 1136 | 4 | 100/155 |
| http://103.133.26.73:3128 | ID | 1204 | 4 | 117/207 |
| http://103.133.26.119:8080 | ID | 1480 | 4 | 84/139 |
| http://103.163.80.181:8085 | ID | 1162 | 4 | 23/25 |
| http://103.176.96.140:8082 | ID | 4866 | 4 | 8/42 |
| http://121.101.132.38:8090 | ID | 2832 | 4 | 16/27 |
| http://160.22.45.78:8097 | ID | 2232 | 4 | 12/29 |
| http://20.235.56.94:8080 | IN | 1046 | 4 | 14/15 |
| http://200.121.48.105:999 | PE | 1072 | 4 | 18/65 |
| http://122.52.157.170:8082 | PH | 1774 | 4 | 15/59 |
| http://138.84.65.248:8082 | PH | 5582 | 4 | 15/59 |
| http://103.134.1.14:8080 | PK | 6044 | 4 | 41/198 |
| http://125.209.77.50:8082 | PK | 1824 | 4 | 10/28 |
| http://45.136.253.145:3128 | TH | 988 | 4 | 25/33 |
| http://113.53.29.133:80 | TH | 2136 | 4 | 8/17 |
| http://201.4.65.174:8080 | TR | 5662 | 4 | 7/19 |
| http://154.3.76.16:999 | VE | 7917 | 4 | 23/37 |
| http://161.22.32.31:8080 | VE | 3259 | 4 | 58/107 |
| http://112.211.134.23:3128 | ?? | 3864 | 4 | 6/8 |
| http://144.79.136.157:8181 | ?? | 4860 | 4 | 4/4 |
| http://158.58.187.50:3128 | ?? | 1426 | 4 | 5/6 |
| http://181.224.175.240:999 | ?? | 7238 | 4 | 4/4 |
| http://213.131.85.27:1981 | ?? | 1353 | 4 | 4/4 |
| http://27.147.152.52:12051 | BD | 4619 | 3 | 11/48 |
| http://45.115.114.41:2379 | BD | 6089 | 3 | 55/195 |
| http://56.112.92.32:4904 | CA | 5937 | 3 | 45/139 |
| http://114.244.221.178:8888 | CN | 1145 | 3 | 82/152 |
| http://114.246.192.106:8888 | CN | 1786 | 3 | 8/16 |
| http://114.248.85.85:8888 | CN | 1595 | 3 | 16/25 |
| http://181.78.172.141:999 | CO | 3180 | 3 | 5/7 |
| http://200.110.173.17:999 | CO | 6269 | 3 | 33/147 |
| http://185.73.103.23:3128 | CZ | 6293 | 3 | 15/60 |
| http://45.185.163.111:999 | EC | 5357 | 3 | 31/49 |
| http://177.234.217.235:999 | EC | 1864 | 3 | 109/198 |
| http://200.63.104.131:8089 | EC | 5413 | 3 | 31/103 |
| http://15.217.107.97:9675 | ES | 4310 | 3 | 36/128 |
| http://43.99.60.244:8089 | HK | 754 | 3 | 95/179 |
| http://36.50.92.164:8080 | ID | 5068 | 3 | 16/69 |
| http://38.253.240.183:9191 | ID | 4271 | 3 | 35/129 |
| http://49.0.0.25:8080 | ID | 5588 | 3 | 16/64 |
| http://101.255.151.89:8181 | ID | 4126 | 3 | 10/35 |
| http://103.46.186.17:8090 | ID | 4961 | 3 | 48/221 |
| http://103.82.246.19:6080 | ID | 3869 | 3 | 46/165 |
| http://103.97.141.142:8080 | ID | 6036 | 3 | 25/65 |
| http://103.145.176.162:8080 | ID | 3203 | 3 | 43/207 |
| http://103.153.134.62:1111 | ID | 4905 | 3 | 8/29 |
| http://103.166.158.213:8080 | ID | 4570 | 3 | 46/212 |
| http://103.169.129.8:8082 | ID | 1142 | 3 | 10/20 |
| http://103.176.96.242:8090 | ID | 5119 | 3 | 6/22 |
| http://103.193.144.1:8080 | ID | 3154 | 3 | 6/17 |
| http://144.79.181.51:8080 | ID | 2410 | 3 | 18/57 |
| http://157.20.253.187:80 | ID | 2798 | 3 | 20/72 |
| http://157.66.36.86:8080 | ID | 1559 | 3 | 6/11 |
| http://160.22.206.23:8082 | ID | 5579 | 3 | 9/28 |
| http://160.187.174.71:8080 | ID | 3984 | 3 | 24/59 |
| http://163.227.146.38:8080 | ID | 4192 | 3 | 67/229 |
| http://163.227.149.137:3128 | ID | 5786 | 3 | 22/73 |
| http://202.51.106.229:8080 | ID | 6387 | 3 | 29/142 |
| http://52.214.92.206:5014 | IE | 1160 | 3 | 32/104 |
| http://108.131.152.118:10000 | IE | 2496 | 3 | 49/194 |
| http://103.168.211.172:80 | IN | 5642 | 3 | 19/65 |
| http://210.16.85.42:8080 | IN | 5086 | 3 | 13/65 |
