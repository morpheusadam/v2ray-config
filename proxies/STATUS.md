# Proxy status

Generated 2026-12-11T06:33:24Z by `harvest.py`.

- **844** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1955** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23859** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 134/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1629 |
| socks5 | 322 |
| socks4 | 4 |

| country | entries |
|---|---|
| ID | 469 |
| US | 132 |
| CO | 100 |
| MX | 100 |
| PH | 68 |
| BR | 66 |
| VE | 65 |
| CN | 59 |
| IN | 58 |
| RU | 56 |
| TH | 49 |
| DO | 39 |
| TR | 38 |
| CA | 34 |
| EC | 31 |
| AR | 30 |
| BD | 29 |
| AU | 27 |
| SG | 23 |
| VN | 21 |
| HK | 20 |
| JP | 20 |
| PK | 20 |
| UA | 20 |
| DE | 19 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 2 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 46 | 46 | 11 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 89 | 89 | 14 | 2026-12-11 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-11 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 61 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 182 | 182 | 44 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 349 | 349 | 244 | 2026-12-11 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-11 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 551 | 551 | 47 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 531 | 2026-12-11 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-11 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 662 | 662 | 150 | 2026-12-11 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 796 | 796 | 310 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1116 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1716 | 1716 | 194 | 2026-12-11 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1724 | 1724 | 365 | 2026-12-11 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1862 | 1862 | 1277 | 2026-12-11 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2028 | 2028 | 741 | 2026-12-11 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6351 | 6351 | 5041 | 2026-12-11 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11954 | 11954 | 1919 | 2026-12-11 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 4363 | 112 | 222/241 |
| http://15.229.149.81:3128 | BR | 2378 | 24 | 107/151 |
| http://45.186.6.104:3128 | EC | 720 | 22 | 208/219 |
| http://190.12.150.244:999 | EC | 3924 | 17 | 182/237 |
| socks5://101.36.104.46:10808 | JP | 1537 | 17 | 199/241 |
| http://20.235.56.94:8080 | IN | 1230 | 16 | 26/27 |
| socks5://101.36.104.239:10808 | JP | 1928 | 11 | 196/241 |
| http://213.131.85.28:1976 | EG | 1078 | 9 | 35/55 |
| http://103.163.80.181:8085 | ID | 1384 | 9 | 33/37 |
| socks5://123.58.219.171:10808 | HK | 1129 | 7 | 180/241 |
| http://187.102.219.64:999 | AR | 4576 | 6 | 107/180 |
| http://45.65.137.218:999 | CO | 4474 | 6 | 116/206 |
| http://195.158.8.123:3128 | UZ | 7652 | 6 | 157/239 |
| http://15.229.149.81:1080 | BR | 2475 | 5 | 89/143 |
| http://91.134.141.4:3128 | FR | 1288 | 5 | 28/43 |
| http://16.28.101.55:2080 | ZA | 2045 | 5 | 64/181 |
| http://13.239.253.213:16186 | AU | 2501 | 4 | 6/25 |
| http://13.239.253.213:29050 | AU | 2481 | 4 | 42/153 |
| http://16.51.53.116:23517 | AU | 4442 | 4 | 58/157 |
| http://15.223.187.219:35507 | CA | 936 | 4 | 43/154 |
| http://15.223.187.219:55865 | CA | 858 | 4 | 63/155 |
| http://38.41.184.73:999 | DO | 5170 | 4 | 30/114 |
| http://177.234.217.92:999 | EC | 2326 | 4 | 61/90 |
| http://108.131.152.118:2996 | IE | 1033 | 4 | 35/201 |
| http://51.85.44.162:31819 | IL | 1571 | 4 | 54/93 |
| http://15.152.38.117:5348 | JP | 2759 | 4 | 6/11 |
| http://47.129.105.10:56945 | SG | 3259 | 4 | 45/158 |
| http://47.129.105.10:6147 | SG | 3439 | 4 | 56/158 |
| http://16.28.101.55:59847 | ZA | 2364 | 4 | 8/37 |
| socks5://223.25.109.163:8199 | ID | 2954 | 4 | 8/32 |
| socks5://129.222.104.140:1080 | NE | 4205 | 4 | 4/4 |
| socks5://69.87.200.101:20014 | US | 1400 | 4 | 4/4 |
| http://3.26.199.107:1234 | AU | 2184 | 3 | 48/154 |
| http://3.26.199.107:42984 | AU | 2900 | 3 | 7/37 |
| http://3.26.199.107:9904 | AU | 2340 | 3 | 42/151 |
| http://13.239.253.213:3128 | AU | 2663 | 3 | 62/206 |
| http://16.51.53.116:15508 | AU | 2357 | 3 | 7/23 |
| http://16.51.53.116:28259 | AU | 3157 | 3 | 5/20 |
| http://16.51.53.116:8466 | AU | 3919 | 3 | 39/157 |
| http://16.176.232.186:1222 | AU | 4071 | 3 | 54/157 |
| http://45.115.114.41:2379 | BD | 3251 | 3 | 60/207 |
| http://18.231.126.121:15444 | BR | 2070 | 3 | 48/181 |
| http://18.231.126.121:54311 | BR | 2636 | 3 | 5/25 |
| http://15.223.187.219:15039 | CA | 1201 | 3 | 9/16 |
| http://35.183.29.62:8181 | CA | 884 | 3 | 67/209 |
| http://40.177.104.199:48086 | CA | 1345 | 3 | 60/208 |
| http://16.18.22.211:33705 | CH | 3690 | 3 | 4/16 |
| http://16.18.22.211:9090 | CH | 6776 | 3 | 67/201 |
| http://111.196.30.74:8888 | CN | 2488 | 3 | 44/90 |
| http://38.57.65.195:999 | DO | 5751 | 3 | 35/126 |
| http://197.164.101.11:1976 | EG | 1449 | 3 | 27/41 |
| http://103.188.169.94:7777 | ID | 6718 | 3 | 11/41 |
| http://108.137.124.195:8998 | ID | 2001 | 3 | 59/200 |
| http://52.214.92.206:34783 | IE | 977 | 3 | 35/95 |
| http://52.214.92.206:5014 | IE | 1194 | 3 | 38/116 |
| http://108.131.152.118:10000 | IE | 3426 | 3 | 54/206 |
| http://51.16.4.39:1461 | IL | 1925 | 3 | 55/225 |
| http://51.16.4.39:47142 | IL | 1857 | 3 | 40/157 |
| http://40.192.70.191:11223 | IN | 2591 | 3 | 32/85 |
| http://78.12.246.160:15479 | MX | 1116 | 3 | 4/25 |
| http://78.12.246.160:52360 | MX | 1327 | 3 | 4/18 |
| http://78.12.246.160:9906 | MX | 1622 | 3 | 47/157 |
| http://43.216.197.62:26130 | MY | 2705 | 3 | 69/209 |
| http://185.238.238.165:58080 | PL | 4920 | 3 | 68/131 |
| http://18.142.95.213:8095 | SG | 2204 | 3 | 50/201 |
| http://195.226.213.251:8888 | UA | 5066 | 3 | 103/235 |
| http://18.144.86.139:1081 | US | 1211 | 3 | 5/36 |
| http://18.222.28.236:1256 | US | 869 | 3 | 42/113 |
| http://18.222.28.236:46232 | US | 1082 | 3 | 37/112 |
| http://34.43.46.91:443 | US | 4969 | 3 | 221/241 |
| http://54.198.140.56:8049 | US | 1155 | 3 | 6/14 |
| http://98.94.14.234:8181 | US | 1086 | 3 | 9/47 |
| http://172.104.210.252:1080 | US | 800 | 3 | 23/29 |
| http://200.59.191.27:999 | VE | 5306 | 3 | 161/236 |
| http://16.28.101.55:20298 | ZA | 2112 | 3 | 7/45 |
| http://16.28.101.55:8480 | ZA | 2157 | 3 | 44/158 |
| socks5://43.156.115.101:1080 | SG | 2617 | 3 | 3/3 |
| socks5://180.93.202.202:1080 | VN | 2529 | 3 | 3/3 |
| http://64.76.33.108:999 | AR | 4548 | 2 | 27/94 |
| http://13.239.253.213:20000 | AU | 2419 | 2 | 3/13 |
| http://16.26.208.68:18596 | AU | 2556 | 2 | 74/206 |
| http://18.231.126.121:38025 | BR | 1918 | 2 | 3/15 |
| http://18.231.214.206:14559 | BR | 7995 | 2 | 62/219 |
| http://170.78.212.74:8080 | BR | 7215 | 2 | 8/37 |
| http://3.96.141.200:10911 | CA | 2849 | 2 | 2/2 |
| http://35.183.78.223:8084 | CA | 1398 | 2 | 6/18 |
| http://40.177.104.199:3619 | CA | 1165 | 2 | 2/2 |
| http://111.192.28.178:8888 | CN | 4728 | 2 | 11/37 |
| http://114.249.229.22:8888 | CN | 1654 | 2 | 11/34 |
| http://222.128.176.152:8888 | CN | 3489 | 2 | 19/43 |
| http://38.211.76.201:999 | CO | 4727 | 2 | 39/73 |
| http://181.174.228.175:999 | CO | 7760 | 2 | 20/81 |
| http://181.205.205.170:999 | CO | 3096 | 2 | 45/198 |
| http://209.14.113.2:999 | CO | 2386 | 2 | 29/147 |
| http://45.224.149.77:999 | EC | 6013 | 2 | 14/62 |
| http://15.217.107.97:45779 | ES | 1727 | 2 | 45/151 |
| http://15.217.214.40:35102 | ES | 961 | 2 | 4/37 |
| http://18.170.45.5:29220 | GB | 6819 | 2 | 2/2 |
| http://18.175.170.244:23666 | GB | 1398 | 2 | 51/153 |
| http://36.92.61.75:8080 | ID | 6022 | 2 | 16/65 |
