# Proxy status

Generated 2026-12-07T01:29:03Z by `harvest.py`.

- **1524** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3135** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24227** endpoints on record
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
| http | 2851 |
| socks5 | 278 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 924 |
| PH | 177 |
| CO | 150 |
| MX | 144 |
| ?? | 118 |
| US | 103 |
| TH | 101 |
| VE | 95 |
| BR | 84 |
| IN | 79 |
| RU | 77 |
| TR | 77 |
| BD | 74 |
| CN | 67 |
| EC | 57 |
| DO | 50 |
| PK | 45 |
| AR | 43 |
| VN | 42 |
| CL | 36 |
| PE | 31 |
| DE | 30 |
| EG | 28 |
| KE | 28 |
| LY | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 1 | 2026-12-07 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-07 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 84 | 84 | 4 | 2026-12-07 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-07 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 144 | 144 | 10 | 2026-12-07 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 145 | 145 | 33 | 2026-12-07 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 36 | 2026-12-07 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 69 | 2026-12-07 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 160 | 160 | 45 | 2026-12-07 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-07 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-07 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 324 | 324 | 232 | 2026-12-07 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-07 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-07 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-07 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-07 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-12-07 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1431 | 1431 | 222 | 2026-12-07 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1442 | 1442 | 94 | 2026-12-07 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1134 | 2026-12-07 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1781 | 1781 | 170 | 2026-12-07 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-07 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2074 | 2074 | 715 | 2026-12-07 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2112 | 2112 | 1311 | 2026-12-07 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6060 | 6060 | 4845 | 2026-12-07 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13096 | 13096 | 2429 | 2026-12-07 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1182 | 105 | 215/234 |
| http://45.155.226.177:3128 | HK | 927 | 43 | 48/50 |
| http://20.98.234.24:8080 | US | 533 | 38 | 38/38 |
| http://45.135.95.185:3128 | RU | 2545 | 32 | 32/32 |
| http://15.229.149.81:1080 | BR | 2565 | 17 | 83/136 |
| http://15.229.149.81:3128 | BR | 2378 | 17 | 100/144 |
| http://141.94.22.37:3128 | FR | 686 | 16 | 47/50 |
| http://45.186.6.104:3128 | EC | 719 | 15 | 201/212 |
| http://203.86.122.227:3128 | HK | 2093 | 12 | 12/12 |
| http://190.12.150.244:999 | EC | 4492 | 10 | 175/230 |
| socks5://101.36.104.46:10808 | JP | 941 | 10 | 192/234 |
| http://20.235.56.94:8080 | IN | 1179 | 9 | 19/20 |
| http://137.31.54.52:80 | US | 250 | 8 | 9/14 |
| http://137.31.54.52:9443 | US | 299 | 8 | 9/14 |
| http://137.31.54.52:9480 | US | 273 | 8 | 9/14 |
| socks5://103.88.234.239:40011 | MX | 479 | 7 | 7/7 |
| http://102.244.78.61:8082 | CM | 1327 | 6 | 96/123 |
| http://123.113.149.18:8888 | CN | 2038 | 6 | 16/24 |
| http://45.65.137.218:999 | CO | 1968 | 6 | 110/199 |
| http://177.234.217.84:999 | EC | 4665 | 6 | 49/81 |
| http://163.227.252.3:8080 | ID | 4183 | 6 | 23/65 |
| http://34.43.46.91:443 | US | 4393 | 6 | 215/234 |
| http://206.135.47.108:999 | MX | 5740 | 5 | 52/102 |
| socks5://103.82.246.255:1080 | ID | 2519 | 5 | 13/34 |
| http://45.175.171.71:8085 | BR | 3590 | 4 | 39/232 |
| http://45.173.7.10:999 | CO | 2101 | 4 | 49/229 |
| http://217.52.247.88:1976 | EG | 1164 | 4 | 9/43 |
| http://217.52.247.88:1981 | EG | 1129 | 4 | 10/44 |
| http://31.58.57.82:1111 | ID | 4729 | 4 | 11/30 |
| http://113.192.12.227:8080 | ID | 6126 | 4 | 5/22 |
| http://144.79.241.247:3128 | ID | 1789 | 4 | 7/11 |
| http://151.158.133.157:8080 | ID | 3283 | 4 | 24/98 |
| http://160.22.45.114:8080 | ID | 2059 | 4 | 61/93 |
| http://175.107.30.110:8080 | PK | 7299 | 4 | 23/112 |
| http://104.129.203.85:9480 | US | 245 | 4 | 4/4 |
| http://195.158.8.123:3128 | UZ | 3465 | 4 | 151/232 |
| socks5://101.36.104.239:10808 | JP | 2035 | 4 | 189/234 |
| socks5://45.61.188.134:44499 | US | 1792 | 4 | 107/201 |
| socks5://104.222.245.104:20118 | US | 1278 | 4 | 4/4 |
| http://79.106.79.154:8989 | AL | 5468 | 3 | 54/190 |
| http://168.194.34.196:9001 | AR | 6329 | 3 | 98/232 |
| http://187.86.161.2:8080 | BR | 4366 | 3 | 32/70 |
| http://102.244.78.61:8080 | CM | 1296 | 3 | 94/123 |
| http://102.244.78.61:8081 | CM | 1331 | 3 | 92/120 |
| http://102.244.78.61:8083 | CM | 1284 | 3 | 96/122 |
| http://102.244.78.61:8084 | CM | 1280 | 3 | 90/122 |
| http://102.244.78.61:8085 | CM | 1284 | 3 | 92/124 |
| http://102.244.78.61:8086 | CM | 1285 | 3 | 88/122 |
| http://102.244.78.61:8087 | CM | 1279 | 3 | 92/124 |
| http://102.244.78.61:8088 | CM | 1301 | 3 | 91/122 |
| http://102.244.78.61:8089 | CM | 1288 | 3 | 91/122 |
| http://102.244.78.61:8090 | CM | 1320 | 3 | 94/126 |
| http://114.249.226.144:8888 | CN | 2877 | 3 | 16/30 |
| http://24.152.58.125:999 | CO | 4175 | 3 | 31/119 |
| http://181.78.25.252:999 | CO | 5058 | 3 | 15/68 |
| http://181.78.172.141:999 | CO | 2123 | 3 | 9/12 |
| http://181.225.75.97:4040 | CO | 6821 | 3 | 47/203 |
| http://186.148.180.131:999 | CO | 7304 | 3 | 11/51 |
| http://91.107.186.23:8081 | DE | 3710 | 3 | 15/60 |
| http://170.80.200.246:999 | DO | 5629 | 3 | 11/38 |
| http://45.245.208.180:8080 | EG | 1305 | 3 | 77/107 |
| http://197.164.101.11:1981 | EG | 1174 | 3 | 26/51 |
| http://197.164.101.14:1976 | EG | 1239 | 3 | 76/206 |
| http://102.164.252.150:8080 | GQ | 7579 | 3 | 79/193 |
| http://103.4.81.218:8082 | ID | 2442 | 3 | 10/29 |
| http://103.130.61.61:8081 | ID | 2981 | 3 | 195/234 |
| http://103.133.26.50:8080 | ID | 1393 | 3 | 97/135 |
| http://103.133.26.72:8080 | ID | 1356 | 3 | 104/160 |
| http://103.133.26.73:3128 | ID | 1336 | 3 | 121/212 |
| http://103.133.26.119:8080 | ID | 1597 | 3 | 88/144 |
| http://103.144.54.43:8082 | ID | 5825 | 3 | 31/108 |
| http://103.151.23.89:8082 | ID | 6739 | 3 | 48/132 |
| http://103.152.140.182:8090 | ID | 3648 | 3 | 15/42 |
| http://103.156.75.42:8989 | ID | 2040 | 3 | 28/67 |
| http://103.188.252.65:1234 | ID | 5680 | 3 | 27/145 |
| http://180.211.93.104:8080 | ID | 4534 | 3 | 4/8 |
| http://210.87.93.41:8080 | ID | 5600 | 3 | 13/72 |
| http://13.233.172.115:57644 | IN | 1922 | 3 | 16/52 |
| http://103.209.88.96:8080 | IN | 7124 | 3 | 4/7 |
| http://158.58.187.50:3128 | IR | 1293 | 3 | 8/11 |
| http://43.202.114.177:7428 | KR | 5509 | 3 | 68/148 |
| http://45.168.239.59:999 | MX | 4344 | 3 | 12/44 |
| http://187.223.198.251:8080 | MX | 6648 | 3 | 5/8 |
| http://206.135.47.110:999 | MX | 5196 | 3 | 57/105 |
| http://49.157.158.178:8084 | PH | 3036 | 3 | 35/203 |
| http://112.211.134.23:3128 | PH | 2565 | 3 | 9/13 |
| http://115.147.254.250:6040 | PH | 4647 | 3 | 38/183 |
| http://1.20.101.15:80 | TH | 3913 | 3 | 26/92 |
| http://45.136.253.145:3128 | TH | 1087 | 3 | 29/38 |
| http://38.172.181.0:999 | VE | 1964 | 3 | 78/141 |
| http://190.94.213.6:999 | VE | 1758 | 3 | 5/18 |
| http://196.216.132.35:8080 | ZA | 6374 | 3 | 11/31 |
| socks5://130.255.95.177:4080 | IQ | 3729 | 3 | 34/124 |
| socks5://187.133.166.26:1080 | MX | 1542 | 3 | 3/3 |
| socks5://5.255.113.177:1080 | NL | 2346 | 3 | 9/12 |
| socks5://37.194.229.37:1080 | RU | 4254 | 3 | 9/31 |
| socks5://83.237.11.138:1080 | RU | 5389 | 3 | 13/57 |
| socks5://185.190.58.203:1080 | SG | 5475 | 3 | 3/3 |
| http://131.221.65.109:8090 | AR | 5725 | 2 | 26/106 |
| http://138.117.13.65:999 | AR | 7440 | 2 | 53/230 |
