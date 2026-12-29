# Proxy status

Generated 2026-12-29T21:01:21Z by `harvest.py`.

- **1982** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3367** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **26013** endpoints on record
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
| http | 2956 |
| socks5 | 397 |
| socks4 | 14 |

| country | entries |
|---|---|
| ID | 943 |
| ?? | 209 |
| PH | 173 |
| CO | 156 |
| MX | 151 |
| BR | 102 |
| VE | 102 |
| BD | 96 |
| TH | 94 |
| IN | 87 |
| TR | 87 |
| US | 81 |
| RU | 60 |
| PK | 58 |
| KE | 53 |
| EC | 50 |
| DO | 48 |
| PE | 44 |
| UA | 44 |
| AR | 43 |
| ZA | 41 |
| VN | 36 |
| CL | 35 |
| CN | 33 |
| IR | 30 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 3 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 40 | 40 | 5 | 2026-12-29 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 42 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 56 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 234 | 234 | 30 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 312 | 312 | 28 | 2026-12-29 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 521 | 521 | 361 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 534 | 534 | 176 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 448 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1114 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1802 | 1802 | 349 | 2026-12-29 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1916 | 1916 | 216 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2270 | 2270 | 148 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2557 | 2550 | 618 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2686 | 2679 | 1787 | 2026-12-29 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7898 | 7898 | 6118 | 2026-12-29 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14689 | 14682 | 1857 | 2026-12-29 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 601 | 39 | 90/95 |
| http://176.111.37.5:39811 | HK | 720 | 24 | 259/279 |
| http://78.14.19.3:3128 | MX | 2938 | 16 | 96/239 |
| http://43.212.249.212:3128 | TW | 2162 | 15 | 15/15 |
| socks5://57.128.231.218:1006 | PL | 4160 | 14 | 15/23 |
| socks5://57.128.231.218:1009 | PL | 5492 | 14 | 16/24 |
| http://52.74.26.202:8080 | SG | 1184 | 13 | 13/13 |
| http://42.96.12.16:55555 | VN | 1461 | 13 | 13/13 |
| http://52.195.147.51:3128 | JP | 3124 | 12 | 98/243 |
| http://43.202.114.177:7428 | KR | 6080 | 12 | 103/193 |
| http://35.43.246.3:28152 | ES | 1421 | 10 | 38/94 |
| http://43.216.197.62:26130 | MY | 2063 | 10 | 102/247 |
| http://190.188.131.87:8080 | AR | 4289 | 9 | 61/193 |
| http://15.232.45.244:3127 | ID | 4514 | 9 | 84/239 |
| http://43.213.79.120:3128 | TW | 2071 | 9 | 9/9 |
| http://3.26.199.107:1234 | AU | 3046 | 8 | 83/192 |
| http://131.221.42.249:4040 | CO | 4065 | 7 | 38/78 |
| http://103.130.61.61:8081 | ID | 2131 | 7 | 223/279 |
| http://56.228.13.15:443 | SE | 1014 | 7 | 85/193 |
| http://56.228.13.15:56343 | SE | 1122 | 7 | 66/177 |
| http://43.212.249.212:80 | TW | 2607 | 7 | 7/7 |
| http://13.245.183.150:8182 | ZA | 2229 | 7 | 102/247 |
| http://13.239.253.213:3128 | AU | 2729 | 6 | 98/244 |
| http://35.43.246.3:31071 | ES | 1065 | 6 | 28/93 |
| http://78.12.246.254:44294 | MX | 3202 | 6 | 8/9 |
| http://170.245.132.85:999 | PY | 4123 | 6 | 8/10 |
| http://47.129.105.10:6147 | SG | 3310 | 6 | 87/196 |
| http://154.59.56.74:999 | VE | 2413 | 6 | 167/242 |
| http://16.51.5.77:58605 | AU | 4937 | 5 | 91/243 |
| http://35.43.85.195:443 | ES | 1218 | 5 | 45/95 |
| http://102.164.252.150:8080 | GQ | 5125 | 5 | 99/238 |
| http://51.16.4.39:1461 | IL | 6576 | 5 | 88/263 |
| http://116.80.48.76:6000 | JP | 1979 | 5 | 6/7 |
| http://78.12.246.254:30083 | MX | 2610 | 5 | 7/9 |
| http://206.135.47.109:999 | MX | 6796 | 5 | 44/100 |
| http://47.129.105.10:56945 | SG | 2670 | 5 | 73/196 |
| http://43.213.27.38:3128 | TW | 2355 | 5 | 6/8 |
| http://43.213.58.211:1111 | TW | 2481 | 5 | 5/5 |
| http://43.213.58.211:18538 | TW | 2593 | 5 | 5/5 |
| http://23.177.184.175:3128 | US | 662 | 5 | 46/131 |
| http://195.158.8.123:3128 | UZ | 1804 | 5 | 183/277 |
| http://38.172.160.16:999 | VE | 4533 | 5 | 136/230 |
| socks5://57.128.231.218:1007 | PL | 5605 | 5 | 13/23 |
| http://45.232.0.2:8080 | AR | 4280 | 4 | 11/18 |
| http://190.123.83.137:999 | AR | 1740 | 4 | 86/116 |
| http://16.26.208.68:1256 | AU | 3723 | 4 | 67/219 |
| http://16.51.53.116:23517 | AU | 3549 | 4 | 91/195 |
| http://15.223.187.219:55865 | CA | 991 | 4 | 97/193 |
| http://16.174.124.173:4499 | CA | 1306 | 4 | 66/181 |
| http://114.246.206.34:8888 | CN | 1885 | 4 | 9/14 |
| http://15.232.45.244:38353 | ID | 5087 | 4 | 66/234 |
| http://103.124.138.149:8080 | ID | 3740 | 4 | 44/225 |
| http://103.147.134.97:8082 | ID | 6247 | 4 | 8/10 |
| http://103.178.171.113:8181 | ID | 3599 | 4 | 48/203 |
| http://52.195.147.51:5001 | JP | 3022 | 4 | 79/239 |
| http://13.209.65.136:18108 | KR | 3591 | 4 | 73/177 |
| http://41.254.48.190:1976 | LY | 3123 | 4 | 9/56 |
| http://180.191.233.68:9090 | PH | 3125 | 4 | 42/255 |
| http://18.222.231.188:55985 | US | 1032 | 4 | 52/130 |
| http://98.94.14.234:36508 | US | 935 | 4 | 76/239 |
| http://165.154.162.73:8888 | US | 2014 | 4 | 169/279 |
| http://222.252.97.26:8008 | VN | 3692 | 4 | 34/236 |
| http://13.245.161.189:51292 | ZA | 3231 | 4 | 86/239 |
| socks5://170.82.230.106:1080 | BR | 1439 | 4 | 9/19 |
| socks5://149.248.18.106:1081 | US | 7001 | 4 | 17/67 |
| http://79.106.79.154:8989 | AL | 3003 | 3 | 68/235 |
| http://16.51.5.77:16637 | AU | 5351 | 3 | 79/219 |
| http://103.136.200.129:8080 | BD | 1593 | 3 | 28/86 |
| http://103.245.97.228:8889 | BD | 6413 | 3 | 22/109 |
| http://201.87.250.16:5050 | BR | 5130 | 3 | 11/55 |
| http://35.183.29.62:8181 | CA | 2534 | 3 | 95/247 |
| http://102.244.78.61:8080 | CM | 1180 | 3 | 126/168 |
| http://102.244.78.61:8081 | CM | 1235 | 3 | 123/165 |
| http://102.244.78.61:8082 | CM | 1201 | 3 | 127/168 |
| http://102.244.78.61:8083 | CM | 1193 | 3 | 129/167 |
| http://102.244.78.61:8084 | CM | 1188 | 3 | 120/167 |
| http://102.244.78.61:8085 | CM | 1188 | 3 | 128/169 |
| http://102.244.78.61:8086 | CM | 1186 | 3 | 120/167 |
| http://102.244.78.61:8087 | CM | 1173 | 3 | 124/169 |
| http://102.244.78.61:8088 | CM | 1215 | 3 | 124/167 |
| http://102.244.78.61:8089 | CM | 1231 | 3 | 123/167 |
| http://102.244.78.61:8090 | CM | 1234 | 3 | 125/171 |
| http://114.246.201.159:8888 | CN | 4718 | 3 | 4/5 |
| http://177.93.33.55:999 | CO | 2537 | 3 | 39/100 |
| http://181.129.183.19:53281 | CO | 4260 | 3 | 66/274 |
| http://38.44.17.142:999 | DO | 3045 | 3 | 46/71 |
| http://177.234.217.84:999 | EC | 1434 | 3 | 63/126 |
| http://190.12.150.244:999 | EC | 2697 | 3 | 208/275 |
| http://41.65.103.168:8080 | EG | 1202 | 3 | 48/109 |
| http://213.131.85.29:1981 | EG | 951 | 3 | 3/3 |
| http://85.137.245.60:8888 | HK | 2259 | 3 | 24/30 |
| http://49.213.59.108:8082 | ID | 5369 | 3 | 60/180 |
| http://103.46.186.126:8080 | ID | 2357 | 3 | 43/145 |
| http://103.56.80.57:8080 | ID | 4280 | 3 | 10/65 |
| http://103.69.107.70:8181 | ID | 7650 | 3 | 60/258 |
| http://103.82.246.19:6080 | ID | 2044 | 3 | 63/215 |
| http://103.138.70.145:8080 | ID | 1636 | 3 | 6/10 |
| http://103.139.126.41:3128 | ID | 4263 | 3 | 25/100 |
| http://103.154.77.62:1111 | ID | 3655 | 3 | 16/79 |
| http://103.155.199.228:8080 | ID | 2895 | 3 | 3/3 |
