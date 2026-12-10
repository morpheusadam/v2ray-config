# Proxy status

Generated 2026-12-10T03:54:33Z by `harvest.py`.

- **964** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2102** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23517** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 128/600 (21%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1785 |
| socks5 | 314 |
| socks4 | 3 |

| country | entries |
|---|---|
| ID | 569 |
| US | 125 |
| CO | 96 |
| PH | 96 |
| RU | 81 |
| MX | 76 |
| TH | 69 |
| VE | 64 |
| BR | 63 |
| TR | 50 |
| CN | 47 |
| IN | 47 |
| BD | 43 |
| DO | 40 |
| AR | 31 |
| EC | 31 |
| PK | 29 |
| CA | 24 |
| EG | 24 |
| VN | 24 |
| AU | 23 |
| SG | 23 |
| ZA | 23 |
| PE | 20 |
| UA | 20 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 80 | 80 | 22 | 2026-12-10 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 135 | 135 | 14 | 2026-12-10 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 73 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 182 | 182 | 65 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 294 | 294 | 35 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 323 | 323 | 241 | 2026-12-10 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 431 | 431 | 129 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 564 | 564 | 132 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-10 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1440 | 1440 | 144 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1134 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1656 | 1656 | 209 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1796 | 1796 | 1282 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1969 | 1969 | 690 | 2026-12-10 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6188 | 6188 | 4982 | 2026-12-10 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 10743 | 10743 | 1963 | 2026-12-10 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2132 | 110 | 220/239 |
| http://20.98.234.24:8080 | US | 75 | 43 | 43/43 |
| http://15.229.149.81:3128 | BR | 1807 | 22 | 105/149 |
| http://45.186.6.104:3128 | EC | 558 | 20 | 206/217 |
| http://203.86.122.227:3128 | HK | 1308 | 17 | 17/17 |
| http://190.12.150.244:999 | EC | 6076 | 15 | 180/235 |
| socks5://101.36.104.46:10808 | JP | 1280 | 15 | 197/239 |
| http://20.235.56.94:8080 | IN | 1357 | 14 | 24/25 |
| socks5://101.36.104.239:10808 | JP | 1279 | 9 | 194/239 |
| socks5://45.61.188.134:44499 | US | 306 | 9 | 112/206 |
| http://102.244.78.61:8080 | CM | 1148 | 8 | 99/128 |
| http://102.244.78.61:8085 | CM | 1174 | 8 | 97/129 |
| http://102.244.78.61:8086 | CM | 4215 | 8 | 93/127 |
| http://102.244.78.61:8088 | CM | 1148 | 8 | 96/127 |
| http://102.244.78.61:8089 | CM | 1176 | 8 | 96/127 |
| http://103.133.26.50:8080 | ID | 1583 | 8 | 102/140 |
| http://103.133.26.72:8080 | ID | 1729 | 8 | 109/165 |
| http://103.133.26.73:3128 | ID | 1572 | 8 | 126/217 |
| http://103.133.26.119:8080 | ID | 1860 | 8 | 93/149 |
| http://45.136.253.145:3128 | TH | 1290 | 8 | 34/43 |
| http://213.131.85.28:1976 | EG | 2034 | 7 | 33/53 |
| http://103.163.80.181:8085 | ID | 1557 | 7 | 31/35 |
| http://38.188.247.12:999 | DO | 3457 | 5 | 29/82 |
| socks5://123.58.219.171:10808 | HK | 3552 | 5 | 178/239 |
| socks5://5.255.117.250:1080 | NL | 4735 | 5 | 74/224 |
| http://187.102.219.64:999 | AR | 5084 | 4 | 105/178 |
| http://45.65.137.218:999 | CO | 4264 | 4 | 114/204 |
| http://198.244.254.77:3128 | GB | 2800 | 4 | 98/123 |
| http://160.22.92.2:8080 | ID | 6740 | 4 | 14/71 |
| http://195.158.8.123:3128 | UZ | 3109 | 4 | 155/237 |
| http://38.172.181.0:999 | VE | 2796 | 4 | 82/146 |
| socks5://103.36.11.18:8199 | ID | 3135 | 4 | 19/60 |
| socks5://5.255.117.127:1080 | NL | 597 | 4 | 10/15 |
| socks5://37.18.73.60:5566 | RU | 1202 | 4 | 74/136 |
| socks5://104.222.245.104:20118 | US | 5575 | 4 | 8/9 |
| http://15.229.149.81:1080 | BR | 2201 | 3 | 87/141 |
| http://38.211.68.83:999 | CO | 5479 | 3 | 31/82 |
| http://45.240.232.62:8080 | EG | 3068 | 3 | 97/225 |
| http://91.134.141.4:3128 | FR | 2743 | 3 | 26/41 |
| http://34.105.252.3:3128 | GB | 6457 | 3 | 68/121 |
| http://103.131.19.51:8080 | ID | 6329 | 3 | 35/139 |
| http://103.165.41.114:3128 | ID | 2162 | 3 | 8/18 |
| http://103.189.117.82:1111 | ID | 7034 | 3 | 44/152 |
| http://160.25.119.29:8080 | ID | 6660 | 3 | 50/178 |
| http://43.167.221.153:8080 | JP | 4209 | 3 | 3/3 |
| http://38.58.66.167:999 | MX | 4075 | 3 | 24/95 |
| http://101.51.121.149:80 | TH | 2190 | 3 | 24/103 |
| http://16.28.101.55:2080 | ZA | 2261 | 3 | 62/179 |
| http://102.23.234.93:8080 | ZA | 3364 | 3 | 7/14 |
| socks5://103.118.85.144:1080 | BD | 2170 | 3 | 15/68 |
| socks5://183.60.148.6:20000 | CN | 3107 | 3 | 11/17 |
| socks5://91.107.179.68:10809 | DE | 3983 | 3 | 94/172 |
| socks5://82.180.146.251:10800 | IN | 4093 | 3 | 38/78 |
| socks5://5.133.99.199:1080 | IT | 1049 | 3 | 3/3 |
| socks5://5.255.113.177:1080 | NL | 1618 | 3 | 13/17 |
| socks5://202.142.167.194:1080 | PK | 5239 | 3 | 12/26 |
| socks5://107.174.30.92:1080 | US | 2982 | 3 | 68/135 |
| http://187.102.219.42:999 | AR | 6173 | 2 | 136/234 |
| http://3.26.98.202:34927 | AU | 7695 | 2 | 2/2 |
| http://13.239.253.213:16186 | AU | 2173 | 2 | 4/23 |
| http://13.239.253.213:29050 | AU | 4369 | 2 | 40/151 |
| http://16.51.53.116:23517 | AU | 2777 | 2 | 56/155 |
| http://45.161.128.36:8080 | BR | 6870 | 2 | 16/38 |
| http://168.195.168.182:8080 | BR | 1956 | 2 | 62/234 |
| http://201.150.148.227:8080 | BR | 7302 | 2 | 20/111 |
| http://206.42.16.94:8080 | BR | 5338 | 2 | 23/112 |
| http://15.223.187.219:35507 | CA | 961 | 2 | 41/152 |
| http://15.223.187.219:55865 | CA | 773 | 2 | 61/153 |
| http://16.18.22.211:36560 | CH | 763 | 2 | 65/189 |
| http://123.121.113.161:8888 | CN | 3068 | 2 | 34/64 |
| http://45.173.7.10:999 | CO | 5857 | 2 | 51/234 |
| http://190.60.60.37:8080 | CO | 4283 | 2 | 20/111 |
| http://190.61.61.210:999 | CO | 6671 | 2 | 20/105 |
| http://200.10.30.5:8083 | CO | 7729 | 2 | 78/228 |
| http://46.232.249.209:40001 | DE | 5627 | 2 | 34/79 |
| http://63.180.203.233:37086 | DE | 1518 | 2 | 66/199 |
| http://91.107.186.23:8081 | DE | 5155 | 2 | 17/65 |
| http://38.41.184.73:999 | DO | 3927 | 2 | 28/112 |
| http://154.59.206.32:999 | DO | 7537 | 2 | 30/89 |
| http://177.234.217.84:999 | EC | 6575 | 2 | 51/86 |
| http://177.234.217.92:999 | EC | 5068 | 2 | 59/88 |
| http://177.234.245.231:999 | EC | 7836 | 2 | 7/25 |
| http://181.78.203.3:999 | EC | 6017 | 2 | 3/6 |
| http://84.36.141.180:1976 | EG | 4389 | 2 | 71/225 |
| http://197.164.101.14:1981 | EG | 1122 | 2 | 68/209 |
| http://213.131.85.28:1981 | EG | 1957 | 2 | 22/52 |
| http://35.43.85.195:27951 | ES | 748 | 2 | 16/45 |
| http://35.43.85.195:443 | ES | 918 | 2 | 23/55 |
| http://200.119.141.114:999 | GT | 5185 | 2 | 16/44 |
| http://39.109.76.241:8080 | HK | 6955 | 2 | 20/95 |
| http://38.211.24.130:8080 | ID | 6988 | 2 | 25/110 |
| http://45.198.10.189:9191 | ID | 7773 | 2 | 18/78 |
| http://49.0.0.25:8080 | ID | 2218 | 2 | 19/74 |
| http://103.18.77.90:8080 | ID | 6643 | 2 | 48/237 |
| http://103.130.82.13:8636 | ID | 6682 | 2 | 2/2 |
| http://103.131.19.42:8181 | ID | 7194 | 2 | 28/94 |
| http://103.155.196.182:8080 | ID | 4986 | 2 | 21/94 |
| http://103.169.39.138:8080 | ID | 1569 | 2 | 7/14 |
| http://103.170.96.192:8181 | ID | 7027 | 2 | 16/70 |
| http://103.173.138.225:8080 | ID | 6406 | 2 | 32/72 |
