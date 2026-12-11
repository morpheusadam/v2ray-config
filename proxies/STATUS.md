# Proxy status

Generated 2026-12-11T09:51:25Z by `harvest.py`.

- **912** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1934** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24525** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 131/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1606 |
| socks5 | 325 |
| socks4 | 3 |

| country | entries |
|---|---|
| ID | 481 |
| US | 122 |
| MX | 98 |
| CO | 92 |
| PH | 69 |
| RU | 66 |
| VE | 61 |
| BR | 60 |
| TH | 57 |
| IN | 53 |
| CN | 51 |
| CA | 38 |
| BD | 37 |
| DO | 35 |
| EC | 34 |
| TR | 34 |
| AR | 25 |
| DE | 25 |
| AU | 24 |
| VN | 22 |
| UA | 20 |
| SG | 19 |
| ZA | 19 |
| PE | 18 |
| JP | 17 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 61 | 61 | 15 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 85 | 85 | 12 | 2026-12-11 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-11 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 68 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 197 | 197 | 56 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 394 | 394 | 289 | 2026-12-11 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 664 | 664 | 164 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 721 | 721 | 68 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1007 | 1007 | 395 | 2026-12-11 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1591 | 1591 | 157 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1109 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2075 | 2075 | 201 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2296 | 2296 | 1590 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2348 | 2348 | 711 | 2026-12-11 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6351 | 6351 | 5048 | 2026-12-11 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11954 | 11954 | 2194 | 2026-12-11 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2399 | 113 | 223/242 |
| http://15.229.149.81:3128 | BR | 2859 | 25 | 108/152 |
| http://45.186.6.104:3128 | EC | 744 | 23 | 209/220 |
| socks5://101.36.104.46:10808 | JP | 2061 | 18 | 200/242 |
| http://20.235.56.94:8080 | IN | 1158 | 17 | 27/28 |
| http://213.131.85.28:1976 | EG | 991 | 10 | 36/56 |
| http://103.163.80.181:8085 | ID | 1475 | 10 | 34/38 |
| socks5://123.58.219.171:10808 | HK | 4213 | 8 | 181/242 |
| http://187.102.219.64:999 | AR | 6667 | 7 | 108/181 |
| http://45.65.137.218:999 | CO | 4872 | 7 | 117/207 |
| http://15.229.149.81:1080 | BR | 1767 | 6 | 90/144 |
| http://91.134.141.4:3128 | FR | 1234 | 6 | 29/44 |
| http://16.28.101.55:2080 | ZA | 2248 | 6 | 65/182 |
| http://13.239.253.213:16186 | AU | 2463 | 5 | 7/26 |
| http://13.239.253.213:29050 | AU | 2417 | 5 | 43/154 |
| http://16.51.53.116:23517 | AU | 3075 | 5 | 59/158 |
| http://15.223.187.219:35507 | CA | 854 | 5 | 44/155 |
| http://15.223.187.219:55865 | CA | 778 | 5 | 64/156 |
| http://108.131.152.118:2996 | IE | 837 | 5 | 36/202 |
| http://51.85.44.162:31819 | IL | 1835 | 5 | 55/94 |
| http://3.26.199.107:1234 | AU | 2368 | 4 | 49/155 |
| http://13.239.253.213:3128 | AU | 2461 | 4 | 63/207 |
| http://18.231.126.121:15444 | BR | 1943 | 4 | 49/182 |
| http://15.223.187.219:15039 | CA | 789 | 4 | 10/17 |
| http://35.183.29.62:8181 | CA | 893 | 4 | 68/210 |
| http://40.177.104.199:48086 | CA | 2404 | 4 | 61/209 |
| http://197.164.101.11:1976 | EG | 6563 | 4 | 28/42 |
| http://52.214.92.206:34783 | IE | 1115 | 4 | 36/96 |
| http://52.214.92.206:5014 | IE | 1059 | 4 | 39/117 |
| http://108.131.152.118:10000 | IE | 1198 | 4 | 55/207 |
| http://51.16.4.39:1461 | IL | 1477 | 4 | 56/226 |
| http://51.16.4.39:47142 | IL | 1562 | 4 | 41/158 |
| http://40.192.70.191:11223 | IN | 2197 | 4 | 33/86 |
| http://78.12.246.160:15479 | MX | 1854 | 4 | 5/26 |
| http://78.12.246.160:52360 | MX | 1982 | 4 | 5/19 |
| http://18.142.95.213:8095 | SG | 1952 | 4 | 51/202 |
| http://18.222.28.236:1256 | US | 917 | 4 | 43/114 |
| http://18.222.28.236:46232 | US | 932 | 4 | 38/113 |
| http://34.43.46.91:443 | US | 996 | 4 | 222/242 |
| http://98.94.14.234:8181 | US | 770 | 4 | 10/48 |
| http://16.28.101.55:20298 | ZA | 2084 | 4 | 8/46 |
| http://16.28.101.55:8480 | ZA | 2022 | 4 | 45/159 |
| socks5://43.156.115.101:1080 | SG | 3124 | 4 | 4/4 |
| socks5://180.93.202.202:1080 | VN | 2296 | 4 | 4/4 |
| http://13.239.253.213:20000 | AU | 2503 | 3 | 4/14 |
| http://35.183.78.223:8084 | CA | 1000 | 3 | 7/19 |
| http://181.174.228.175:999 | CO | 6556 | 3 | 21/82 |
| http://15.217.214.40:35102 | ES | 1062 | 3 | 5/38 |
| http://45.198.10.53:9191 | ID | 2623 | 3 | 27/93 |
| http://52.214.92.206:3199 | IE | 1156 | 3 | 4/19 |
| http://108.131.152.118:6296 | IE | 3348 | 3 | 9/36 |
| http://51.16.4.39:4097 | IL | 3592 | 3 | 4/7 |
| http://13.208.246.143:46557 | JP | 3377 | 3 | 62/202 |
| http://43.202.114.177:7428 | KR | 2518 | 3 | 71/156 |
| http://78.14.19.3:3125 | MX | 1508 | 3 | 32/102 |
| http://78.14.19.3:3128 | MX | 1434 | 3 | 61/202 |
| http://13.215.184.250:3128 | SG | 2093 | 3 | 56/128 |
| http://13.215.184.250:55059 | SG | 2528 | 3 | 33/110 |
| http://1.20.101.15:80 | TH | 3217 | 3 | 30/100 |
| http://18.144.86.139:23407 | US | 1058 | 3 | 47/206 |
| http://54.198.140.56:4562 | US | 765 | 3 | 44/141 |
| http://98.94.14.234:36508 | US | 1065 | 3 | 54/202 |
| http://38.63.98.55:999 | VE | 6039 | 3 | 45/106 |
| http://143.255.85.225:999 | VE | 7121 | 3 | 45/173 |
| http://154.59.56.73:999 | VE | 7494 | 3 | 147/214 |
| http://13.245.161.189:51292 | ZA | 3110 | 3 | 56/202 |
| socks5://103.18.78.157:1080 | ID | 4780 | 3 | 32/145 |
| socks5://102.223.123.27:1080 | KM | 5243 | 3 | 3/3 |
| socks5://148.230.249.114:1080 | MX | 2827 | 3 | 3/3 |
| socks5://31.14.20.246:1080 | RO | 2009 | 3 | 3/3 |
| socks5://43.156.152.110:1080 | SG | 4982 | 3 | 5/6 |
| socks5://46.160.90.7:1080 | UA | 1125 | 3 | 5/13 |
| http://79.106.165.246:8989 | AL | 5474 | 2 | 4/11 |
| http://103.146.54.6:8080 | BD | 4262 | 2 | 9/42 |
| http://103.146.54.25:8080 | BD | 6189 | 2 | 12/68 |
| http://177.190.118.239:999 | BR | 6908 | 2 | 6/15 |
| http://16.174.124.173:425 | CA | 1615 | 2 | 56/210 |
| http://35.183.78.223:58093 | CA | 1688 | 2 | 55/140 |
| http://35.183.78.223:6666 | CA | 1780 | 2 | 44/138 |
| http://102.244.78.61:8080 | CM | 1209 | 2 | 101/131 |
| http://102.244.78.61:8082 | CM | 1204 | 2 | 102/131 |
| http://102.244.78.61:8083 | CM | 1218 | 2 | 102/130 |
| http://102.244.78.61:8084 | CM | 1221 | 2 | 96/130 |
| http://102.244.78.61:8085 | CM | 1244 | 2 | 99/132 |
| http://102.244.78.61:8088 | CM | 1251 | 2 | 98/130 |
| http://102.244.78.61:8090 | CM | 1268 | 2 | 99/134 |
| http://111.192.61.250:8888 | CN | 7984 | 2 | 3/18 |
| http://111.196.29.237:8888 | CN | 3231 | 2 | 2/2 |
| http://111.201.126.87:8888 | CN | 7990 | 2 | 4/25 |
| http://114.246.196.9:8888 | CN | 5084 | 2 | 2/2 |
| http://123.121.113.161:8888 | CN | 7310 | 2 | 36/67 |
| http://123.121.140.180:8888 | CN | 3707 | 2 | 2/2 |
| http://158.247.125.5:9443 | CO | 3494 | 2 | 32/37 |
| http://179.1.213.233:999 | CO | 6658 | 2 | 19/74 |
| http://186.97.192.59:999 | CO | 6591 | 2 | 43/226 |
| http://85.214.10.133:3128 | DE | 2855 | 2 | 3/4 |
| http://38.159.37.173:999 | DO | 3715 | 2 | 35/197 |
| http://200.26.170.170:9001 | DO | 452 | 2 | 2/2 |
| http://177.234.217.82:999 | EC | 2379 | 2 | 49/139 |
| http://181.78.198.7:8080 | EC | 5734 | 2 | 4/14 |
