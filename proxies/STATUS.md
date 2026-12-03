# Proxy status

Generated 2026-12-03T20:17:04Z by `harvest.py`.

- **1463** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3973** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23855** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 210/600 (35%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3602 |
| socks5 | 355 |
| socks4 | 16 |

| country | entries |
|---|---|
| ID | 1035 |
| ?? | 453 |
| PH | 202 |
| CO | 177 |
| MX | 154 |
| NL | 112 |
| BR | 110 |
| VE | 109 |
| TH | 104 |
| US | 97 |
| TR | 93 |
| IN | 86 |
| PK | 81 |
| BD | 80 |
| RU | 76 |
| CN | 71 |
| EC | 63 |
| DO | 58 |
| AR | 55 |
| VN | 45 |
| CL | 39 |
| ZA | 39 |
| DE | 36 |
| EG | 32 |
| KE | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 1 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 103 | 103 | 20 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 138 | 138 | 29 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 140 | 140 | 50 | 2026-12-03 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 35 | 2026-12-03 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 87 | 2026-12-03 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 150 | 150 | 11 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 261 | 261 | 166 | 2026-12-03 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-03 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-03 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 455 | 2026-12-03 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1208 | 1208 | 131 | 2026-12-03 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1280 | 1280 | 219 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1536 | 1536 | 182 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1137 | 2026-12-03 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1815 | 1815 | 1039 | 2026-12-03 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1845 | 1845 | 670 | 2026-12-03 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5962 | 5962 | 4833 | 2026-12-03 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12446 | 12446 | 1992 | 2026-12-03 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1077 | 99 | 209/228 |
| http://45.155.226.177:3128 | HK | 916 | 37 | 42/44 |
| http://20.98.234.24:8080 | US | 300 | 32 | 32/32 |
| http://103.237.102.191:11111 | DE | 722 | 31 | 215/228 |
| http://45.135.95.185:3128 | RU | 2490 | 26 | 26/26 |
| http://172.104.210.252:1080 | US | 367 | 16 | 16/16 |
| http://43.155.62.157:443 | HK | 3399 | 13 | 110/131 |
| http://103.130.61.61:8081 | ID | 1434 | 12 | 190/228 |
| http://15.229.149.81:1080 | BR | 2554 | 11 | 77/130 |
| http://15.229.149.81:3128 | BR | 3231 | 11 | 94/138 |
| http://91.134.141.4:3128 | FR | 1435 | 10 | 23/30 |
| http://141.94.22.37:3128 | FR | 760 | 10 | 41/44 |
| http://45.186.6.104:3128 | EC | 715 | 9 | 195/206 |
| socks5://123.58.219.171:10808 | HK | 1708 | 9 | 169/228 |
| http://45.161.128.36:8080 | BR | 4700 | 7 | 12/27 |
| http://34.43.46.91:80 | US | 1409 | 7 | 220/228 |
| http://16.26.208.68:18596 | AU | 4605 | 6 | 69/193 |
| http://200.126.94.179:999 | CL | 4601 | 6 | 19/53 |
| http://131.221.42.249:4040 | CO | 2558 | 6 | 15/27 |
| http://203.86.122.227:3128 | HK | 1069 | 6 | 6/6 |
| http://43.128.144.133:18080 | KR | 2169 | 6 | 6/6 |
| socks5://5.255.117.250:1080 | NL | 4946 | 6 | 67/213 |
| http://114.249.208.142:8888 | CN | 7556 | 5 | 13/20 |
| http://114.249.233.148:8888 | CN | 3208 | 5 | 18/24 |
| http://160.19.146.210:2022 | ID | 4617 | 5 | 46/171 |
| http://45.43.60.220:8080 | JP | 4888 | 5 | 130/227 |
| http://49.156.44.116:8080 | KH | 2404 | 5 | 29/62 |
| http://77.238.247.132:3128 | NL | 730 | 5 | 11/20 |
| http://4.144.146.21:80 | SG | 967 | 5 | 110/120 |
| http://176.236.222.13:8080 | TR | 4593 | 5 | 21/58 |
| http://194.124.37.118:8080 | TR | 4542 | 5 | 18/65 |
| http://45.232.152.2:8080 | AR | 6034 | 4 | 17/51 |
| http://206.42.16.94:8080 | BR | 6926 | 4 | 21/101 |
| http://184.70.113.34:3128 | CA | 5675 | 4 | 63/226 |
| http://45.175.137.250:999 | CL | 7872 | 4 | 11/51 |
| http://114.249.214.42:8888 | CN | 6462 | 4 | 12/23 |
| http://38.9.213.86:999 | CO | 7175 | 4 | 12/30 |
| http://45.65.138.48:999 | CO | 1956 | 4 | 124/228 |
| http://158.247.125.5:9443 | CO | 2652 | 4 | 22/23 |
| http://190.12.150.244:999 | EC | 7578 | 4 | 169/224 |
| http://51.17.99.135:2024 | IL | 1983 | 4 | 50/145 |
| http://154.59.56.78:999 | VE | 4944 | 4 | 128/184 |
| http://38.156.137.160:999 | ?? | 6283 | 4 | 4/4 |
| http://213.131.85.27:1976 | ?? | 1381 | 4 | 4/4 |
| socks5://101.36.104.46:10808 | JP | 2468 | 4 | 186/228 |
| socks5://95.31.115.101:9150 | RU | 3692 | 4 | 33/48 |
| http://187.102.219.42:999 | AR | 1413 | 3 | 131/223 |
| http://103.124.226.80:3128 | BD | 7716 | 3 | 11/28 |
| http://202.125.72.149:3128 | BD | 3191 | 3 | 4/10 |
| http://45.163.196.50:8083 | BR | 3988 | 3 | 11/44 |
| http://138.122.251.1:8080 | BR | 6693 | 3 | 20/68 |
| http://15.223.187.219:15039 | CA | 4166 | 3 | 3/3 |
| http://35.183.29.62:8181 | CA | 3629 | 3 | 61/196 |
| http://41.79.233.182:8080 | CD | 6345 | 3 | 10/44 |
| http://45.160.14.33:999 | CL | 6001 | 3 | 10/25 |
| http://190.102.233.100:999 | CL | 4576 | 3 | 32/205 |
| http://114.244.212.147:8888 | CN | 1998 | 3 | 17/27 |
| http://123.113.148.34:8888 | CN | 2611 | 3 | 7/13 |
| http://45.167.126.43:999 | CO | 4747 | 3 | 20/78 |
| http://45.179.200.89:999 | CO | 3671 | 3 | 16/57 |
| http://179.1.241.200:999 | CO | 3880 | 3 | 56/179 |
| http://181.79.84.254:999 | CO | 2412 | 3 | 10/42 |
| http://38.188.247.12:999 | DO | 5583 | 3 | 21/71 |
| http://177.234.217.92:999 | EC | 6744 | 3 | 52/77 |
| http://41.33.60.42:8081 | EG | 6369 | 3 | 77/226 |
| http://197.164.101.11:1976 | EG | 6607 | 3 | 19/28 |
| http://197.164.101.14:1981 | EG | 5588 | 3 | 64/198 |
| http://198.244.254.77:3128 | GB | 2491 | 3 | 90/112 |
| http://85.117.61.112:8080 | GE | 7467 | 3 | 27/122 |
| http://89.135.59.77:8090 | HU | 7552 | 3 | 6/19 |
| http://38.226.242.71:8080 | ID | 2496 | 3 | 55/167 |
| http://38.226.243.61:8080 | ID | 6764 | 3 | 38/131 |
| http://103.24.214.190:8082 | ID | 7911 | 3 | 23/64 |
| http://103.97.141.137:8082 | ID | 3500 | 3 | 13/23 |
| http://103.98.117.98:8080 | ID | 4615 | 3 | 23/68 |
| http://103.131.18.198:8080 | ID | 1271 | 3 | 14/47 |
| http://103.132.54.242:8182 | ID | 3962 | 3 | 11/33 |
| http://103.133.26.50:8080 | ID | 1266 | 3 | 92/129 |
| http://103.133.26.72:8080 | ID | 1230 | 3 | 99/154 |
| http://103.133.26.73:3128 | ID | 1323 | 3 | 116/206 |
| http://103.133.26.119:8080 | ID | 1625 | 3 | 83/138 |
| http://103.144.54.53:8082 | ID | 4263 | 3 | 33/110 |
| http://103.145.34.65:8080 | ID | 4312 | 3 | 8/38 |
| http://103.147.134.79:8082 | ID | 1294 | 3 | 25/68 |
| http://103.153.63.146:8080 | ID | 6729 | 3 | 24/134 |
| http://103.156.248.53:8080 | ID | 7275 | 3 | 41/222 |
| http://103.163.80.181:8085 | ID | 1282 | 3 | 22/24 |
| http://103.175.236.180:8382 | ID | 6402 | 3 | 59/214 |
| http://103.176.96.113:8082 | ID | 2640 | 3 | 18/69 |
| http://103.176.96.140:8082 | ID | 4336 | 3 | 7/41 |
| http://103.176.96.220:8082 | ID | 3924 | 3 | 13/34 |
| http://103.176.97.34:8082 | ID | 5362 | 3 | 9/16 |
| http://103.176.97.62:8082 | ID | 1261 | 3 | 44/141 |
| http://103.179.252.229:1111 | ID | 6569 | 3 | 46/218 |
| http://103.208.100.65:8080 | ID | 7419 | 3 | 34/189 |
| http://119.235.220.194:3128 | ID | 3092 | 3 | 13/48 |
| http://121.101.132.38:8090 | ID | 2355 | 3 | 15/26 |
| http://144.79.241.253:3128 | ID | 6169 | 3 | 41/214 |
| http://160.19.18.219:8080 | ID | 2547 | 3 | 22/148 |
| http://160.19.19.31:8080 | ID | 7087 | 3 | 33/180 |
