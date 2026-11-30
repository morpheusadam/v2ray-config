# Proxy status

Generated 2026-11-30T01:37:28Z by `harvest.py`.

- **1319** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2955** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25015** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 129/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2524 |
| socks5 | 410 |
| socks4 | 21 |

| country | entries |
|---|---|
| ID | 703 |
| ?? | 391 |
| NL | 135 |
| PH | 133 |
| CO | 119 |
| MX | 110 |
| US | 93 |
| RU | 80 |
| CN | 79 |
| VE | 79 |
| BR | 76 |
| IN | 61 |
| TH | 60 |
| BD | 51 |
| PK | 51 |
| TR | 51 |
| EC | 45 |
| AR | 39 |
| EG | 33 |
| DO | 32 |
| SG | 28 |
| VN | 24 |
| DE | 23 |
| ZA | 22 |
| CL | 21 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 4 | 2026-11-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-11-30 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-11-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 31 | 2026-11-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 74 | 2026-11-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-11-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 174 | 174 | 15 | 2026-11-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 210 | 210 | 41 | 2026-11-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-11-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 289 | 289 | 69 | 2026-11-30 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-11-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-11-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 497 | 497 | 118 | 2026-11-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-11-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-11-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 564 | 564 | 430 | 2026-11-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-11-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1131 | 1131 | 195 | 2026-11-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1523 | 1523 | 279 | 2026-11-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1119 | 2026-11-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1649 | 1649 | 784 | 2026-11-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1759 | 1759 | 969 | 2026-11-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-11-30 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1860 | 1860 | 315 | 2026-11-30 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5881 | 5881 | 4743 | 2026-11-30 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12917 | 12917 | 2189 | 2026-11-30 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2065 | 93 | 203/222 |
| http://130.110.103.245:3128 | SA | 1594 | 68 | 204/222 |
| http://45.155.226.177:3128 | HK | 1432 | 31 | 36/38 |
| http://4.144.146.21:80 | SG | 861 | 29 | 105/114 |
| http://20.98.234.24:8080 | US | 412 | 26 | 26/26 |
| socks5://69.55.49.177:38182 | US | 2144 | 26 | 66/77 |
| http://103.237.102.191:11111 | DE | 1188 | 25 | 209/222 |
| http://45.135.95.185:3128 | RU | 1466 | 20 | 20/20 |
| http://103.163.80.181:8085 | ID | 1184 | 18 | 18/18 |
| http://50.238.106.26:3128 | US | 1217 | 18 | 18/18 |
| http://158.247.125.5:9443 | CO | 1771 | 17 | 17/17 |
| http://216.125.18.67:3128 | US | 733 | 17 | 17/17 |
| http://185.191.239.248:3128 | CH | 6517 | 15 | 158/221 |
| http://45.65.138.48:999 | CO | 1664 | 14 | 119/222 |
| http://129.153.97.250:9443 | US | 272 | 14 | 14/14 |
| http://190.12.150.244:999 | EC | 2444 | 13 | 164/218 |
| http://45.65.137.218:999 | CO | 4605 | 12 | 99/187 |
| http://198.244.254.77:3128 | GB | 3313 | 10 | 86/106 |
| socks5://172.104.210.252:1080 | US | 456 | 10 | 10/10 |
| http://45.185.163.111:999 | EC | 6931 | 8 | 28/42 |
| http://20.235.56.94:8080 | IN | 1053 | 8 | 8/8 |
| http://178.185.231.196:3128 | RU | 1250 | 8 | 8/8 |
| http://43.155.62.157:443 | HK | 965 | 7 | 104/125 |
| http://52.128.238.98:18080 | HK | 213 | 7 | 30/37 |
| http://103.130.61.61:8081 | ID | 2097 | 6 | 184/222 |
| http://123.121.116.218:8888 | ?? | 1501 | 6 | 6/6 |
| socks5://37.18.73.60:5566 | RU | 1450 | 6 | 63/119 |
| http://15.229.149.81:1080 | BR | 2414 | 5 | 71/124 |
| http://15.229.149.81:3128 | BR | 3403 | 5 | 88/132 |
| http://201.28.86.18:61804 | BR | 3776 | 5 | 31/43 |
| http://102.244.78.61:8087 | CM | 1450 | 5 | 83/112 |
| http://181.78.195.137:999 | EC | 3682 | 5 | 90/222 |
| http://197.164.101.11:1976 | EG | 1272 | 5 | 15/22 |
| http://51.68.102.5:3128 | FR | 1926 | 5 | 14/36 |
| http://38.41.27.150:11201 | VE | 5621 | 5 | 46/137 |
| http://154.59.56.72:999 | VE | 4671 | 5 | 134/181 |
| http://103.21.150.15:3128 | VN | 1018 | 5 | 17/34 |
| socks5://186.26.95.249:61445 | BR | 3753 | 5 | 52/206 |
| socks5://49.13.22.249:10805 | DE | 1687 | 5 | 81/140 |
| socks5://45.194.33.12:30001 | HK | 1120 | 5 | 44/98 |
| socks5://45.194.33.12:30002 | HK | 1026 | 5 | 42/66 |
| socks5://203.189.135.73:1080 | KH | 4626 | 5 | 53/204 |
| http://200.70.35.2:8080 | AR | 3868 | 4 | 32/100 |
| http://41.33.245.139:1981 | EG | 3313 | 4 | 33/60 |
| http://91.134.141.4:3128 | FR | 787 | 4 | 17/24 |
| http://141.94.22.37:3128 | FR | 776 | 4 | 35/38 |
| http://103.144.54.43:8082 | ID | 5569 | 4 | 26/96 |
| http://103.147.246.189:8181 | ID | 3211 | 4 | 8/14 |
| http://163.227.149.135:8080 | ID | 4317 | 4 | 42/217 |
| http://46.209.30.11:8080 | IR | 4122 | 4 | 50/85 |
| http://45.43.60.220:8080 | JP | 3287 | 4 | 125/221 |
| http://154.73.28.253:8080 | LY | 4303 | 4 | 23/54 |
| http://38.7.23.105:999 | MX | 2760 | 4 | 12/27 |
| http://31.57.178.195:8080 | SG | 6582 | 4 | 16/49 |
| http://47.129.105.10:56945 | SG | 2787 | 4 | 37/139 |
| http://38.172.160.16:999 | VE | 7615 | 4 | 102/173 |
| http://38.252.110.183:999 | VE | 4766 | 4 | 13/36 |
| http://5.252.155.29:3128 | ?? | 2212 | 4 | 4/4 |
| http://38.47.185.111:443 | ?? | 6277 | 4 | 4/4 |
| http://49.156.44.114:8080 | ?? | 5221 | 4 | 4/4 |
| socks5://103.36.11.18:8199 | ID | 4144 | 4 | 10/43 |
| socks5://212.237.125.216:6969 | IQ | 2136 | 4 | 51/214 |
| socks5://151.243.208.159:1080 | ?? | 2265 | 4 | 4/4 |
| http://15.223.187.219:35507 | CA | 4153 | 3 | 35/135 |
| http://114.246.196.98:8888 | CN | 7632 | 3 | 12/24 |
| http://114.249.208.204:8888 | CN | 2045 | 3 | 8/9 |
| http://123.121.127.248:8888 | CN | 1749 | 3 | 10/16 |
| http://152.200.200.217:999 | CO | 3628 | 3 | 51/200 |
| http://181.78.1.229:999 | CO | 4501 | 3 | 5/12 |
| http://190.2.214.66:999 | CO | 6695 | 3 | 17/72 |
| http://38.44.17.142:999 | DO | 2936 | 3 | 11/14 |
| http://45.186.6.104:3128 | EC | 839 | 3 | 189/200 |
| http://177.234.217.92:999 | EC | 1456 | 3 | 47/71 |
| http://177.234.217.93:999 | EC | 6704 | 3 | 58/81 |
| http://41.196.16.231:1981 | EG | 1251 | 3 | 12/51 |
| http://45.240.232.62:8080 | EG | 2785 | 3 | 88/208 |
| http://197.164.101.10:1981 | EG | 1384 | 3 | 18/49 |
| http://197.164.101.14:1976 | EG | 3406 | 3 | 71/194 |
| http://213.131.85.28:1976 | EG | 1220 | 3 | 25/36 |
| http://213.131.85.28:1981 | EG | 1223 | 3 | 17/35 |
| http://80.65.211.149:8888 | FR | 2584 | 3 | 39/101 |
| http://38.199.88.1:999 | GT | 693 | 3 | 24/42 |
| http://103.87.85.198:80 | ID | 6203 | 3 | 16/34 |
| http://103.130.82.64:8080 | ID | 2717 | 3 | 12/49 |
| http://103.133.26.50:8080 | ID | 1165 | 3 | 87/123 |
| http://103.133.26.72:8080 | ID | 2177 | 3 | 94/148 |
| http://103.133.26.73:3128 | ID | 1198 | 3 | 111/200 |
| http://103.189.63.149:56457 | ID | 7321 | 3 | 10/51 |
| http://103.237.134.242:7777 | ID | 7805 | 3 | 18/47 |
| http://110.74.195.34:25 | KH | 6391 | 3 | 79/215 |
| http://186.96.160.220:999 | MX | 5989 | 3 | 31/144 |
| http://187.190.58.152:80 | MX | 2566 | 3 | 78/220 |
| http://206.135.47.107:999 | MX | 6864 | 3 | 49/92 |
| http://38.158.83.233:999 | PE | 4237 | 3 | 18/56 |
| http://67.206.213.202:3120 | PR | 5619 | 3 | 39/135 |
| http://84.22.132.84:2080 | RU | 4274 | 3 | 11/18 |
| http://45.136.253.145:3128 | TH | 981 | 3 | 19/26 |
| http://92.249.110.22:8080 | UA | 1161 | 3 | 5/18 |
| http://69.87.216.54:7989 | US | 195 | 3 | 88/167 |
| http://154.59.56.74:999 | VE | 2041 | 3 | 127/185 |
