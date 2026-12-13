# Proxy status

Generated 2026-12-13T05:13:42Z by `harvest.py`.

- **705** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1705** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24428** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 91/600 (15%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1355 |
| socks5 | 345 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 402 |
| US | 130 |
| PH | 85 |
| MX | 74 |
| CO | 71 |
| BR | 55 |
| ?? | 54 |
| VE | 50 |
| IN | 49 |
| RU | 41 |
| BD | 36 |
| TR | 35 |
| CN | 33 |
| PK | 33 |
| TH | 31 |
| CA | 29 |
| EC | 28 |
| DO | 26 |
| EG | 26 |
| AR | 25 |
| AU | 22 |
| UA | 20 |
| PE | 18 |
| JP | 17 |
| VN | 17 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 1 | 1 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 59 | 59 | 13 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 62 | 62 | 11 | 2026-12-13 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-13 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 52 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 178 | 178 | 41 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 258 | 258 | 183 | 2026-12-13 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-13 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 531 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 606 | 606 | 37 | 2026-12-13 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 620 | 620 | 154 | 2026-12-13 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-13 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 764 | 764 | 325 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1118 | 2026-12-13 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-13 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1829 | 1829 | 350 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2109 | 2109 | 167 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2339 | 2339 | 1616 | 2026-12-13 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2405 | 2405 | 688 | 2026-12-13 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6477 | 6477 | 5137 | 2026-12-13 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12760 | 12760 | 2216 | 2026-12-13 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 892 | 116 | 226/245 |
| http://15.229.149.81:3128 | BR | 2597 | 28 | 111/155 |
| http://45.186.6.104:3128 | EC | 960 | 26 | 212/223 |
| socks5://101.36.104.46:10808 | JP | 966 | 21 | 203/245 |
| http://20.235.56.94:8080 | IN | 1045 | 20 | 30/31 |
| socks5://123.58.219.171:10808 | HK | 2814 | 11 | 184/245 |
| http://15.229.149.81:1080 | BR | 2178 | 9 | 93/147 |
| http://91.134.141.4:3128 | FR | 1099 | 9 | 32/47 |
| http://16.28.101.55:2080 | ZA | 2581 | 9 | 68/185 |
| http://13.239.253.213:29050 | AU | 3310 | 8 | 46/157 |
| http://16.51.53.116:23517 | AU | 1976 | 8 | 62/161 |
| http://15.223.187.219:55865 | CA | 966 | 8 | 67/159 |
| http://51.85.44.162:31819 | IL | 1464 | 8 | 58/97 |
| http://3.26.199.107:1234 | AU | 2113 | 7 | 52/158 |
| http://13.239.253.213:3128 | AU | 2636 | 7 | 66/210 |
| http://18.231.126.121:15444 | BR | 3186 | 7 | 52/185 |
| http://35.183.29.62:8181 | CA | 1399 | 7 | 71/213 |
| http://40.177.104.199:48086 | CA | 1469 | 7 | 64/212 |
| http://108.131.152.118:10000 | IE | 2533 | 7 | 58/210 |
| http://51.16.4.39:1461 | IL | 1509 | 7 | 59/229 |
| http://51.16.4.39:47142 | IL | 1759 | 7 | 44/161 |
| http://18.142.95.213:8095 | SG | 1892 | 7 | 54/205 |
| http://18.222.28.236:1256 | US | 1053 | 7 | 46/117 |
| http://34.43.46.91:443 | US | 2589 | 7 | 225/245 |
| http://16.28.101.55:8480 | ZA | 2879 | 7 | 48/162 |
| http://43.202.114.177:7428 | KR | 1579 | 6 | 74/159 |
| http://78.14.19.3:3128 | MX | 1288 | 6 | 64/205 |
| http://13.215.184.250:3128 | SG | 2689 | 6 | 59/131 |
| http://13.245.161.189:51292 | ZA | 2942 | 6 | 59/205 |
| http://16.174.124.173:425 | CA | 1617 | 5 | 59/213 |
| http://35.183.78.223:58093 | CA | 1186 | 5 | 58/143 |
| http://141.94.22.37:3128 | FR | 925 | 5 | 56/61 |
| http://203.86.122.227:3128 | HK | 2001 | 5 | 22/23 |
| http://43.207.113.167:7579 | JP | 1843 | 5 | 55/197 |
| http://187.245.214.245:999 | MX | 5951 | 5 | 5/5 |
| http://20.98.234.24:8080 | US | 491 | 5 | 48/49 |
| socks5://62.210.91.185:1080 | FR | 2025 | 5 | 5/5 |
| socks5://121.169.46.116:1090 | KR | 3333 | 5 | 162/245 |
| http://3.26.98.202:34927 | AU | 3763 | 4 | 6/8 |
| http://16.174.124.173:4499 | CA | 1130 | 4 | 40/147 |
| http://35.183.29.62:19094 | CA | 1916 | 4 | 44/160 |
| http://18.170.45.5:34702 | GB | 980 | 4 | 36/167 |
| http://43.198.78.37:9571 | HK | 1676 | 4 | 55/212 |
| http://15.232.45.244:3127 | ID | 2613 | 4 | 57/205 |
| http://51.17.99.135:2024 | IL | 1487 | 4 | 59/162 |
| http://13.233.172.115:57644 | IN | 3458 | 4 | 22/63 |
| http://15.152.38.117:48871 | JP | 1621 | 4 | 62/209 |
| http://15.152.38.117:5773 | JP | 2859 | 4 | 38/185 |
| http://52.195.147.51:3128 | JP | 1806 | 4 | 70/209 |
| http://34.43.46.91:80 | US | 3839 | 4 | 233/245 |
| http://13.245.161.189:8095 | ZA | 3516 | 4 | 31/162 |
| http://13.245.183.150:31346 | ZA | 3020 | 4 | 34/162 |
| http://13.245.183.150:8182 | ZA | 2322 | 4 | 72/213 |
| socks5://5.255.109.35:1080 | NL | 1296 | 4 | 6/7 |
| socks5://85.209.47.37:1080 | UA | 3303 | 4 | 4/4 |
| socks5://69.87.200.101:20040 | US | 4373 | 4 | 5/6 |
| http://109.236.45.95:8989 | AL | 5622 | 3 | 76/241 |
| http://3.26.199.107:9904 | AU | 3576 | 3 | 45/155 |
| http://16.26.208.68:18596 | AU | 2232 | 3 | 77/210 |
| http://16.51.5.77:16637 | AU | 2135 | 3 | 55/185 |
| http://16.51.53.116:8466 | AU | 1848 | 3 | 42/161 |
| http://18.230.23.72:25761 | BR | 1756 | 3 | 67/205 |
| http://18.230.23.72:26881 | BR | 2372 | 3 | 44/161 |
| http://18.231.214.206:14559 | BR | 3124 | 3 | 65/223 |
| http://40.177.104.199:38213 | CA | 1127 | 3 | 47/167 |
| http://18.157.159.247:13401 | DE | 2717 | 3 | 55/205 |
| http://177.234.217.235:999 | EC | 4092 | 3 | 119/214 |
| http://15.217.214.40:41371 | ES | 1180 | 3 | 61/209 |
| http://18.163.182.106:18452 | HK | 4042 | 3 | 52/212 |
| http://18.166.56.240:39593 | HK | 3363 | 3 | 52/167 |
| http://18.166.56.240:51400 | HK | 5097 | 3 | 28/79 |
| http://103.147.247.169:8080 | ID | 7384 | 3 | 19/116 |
| http://51.85.44.162:8089 | IL | 1538 | 3 | 48/95 |
| http://43.207.113.167:4921 | JP | 1852 | 3 | 49/196 |
| http://52.195.147.51:5001 | JP | 1705 | 3 | 56/205 |
| http://43.202.114.177:31192 | KR | 2329 | 3 | 54/155 |
| http://78.12.136.220:443 | MX | 1003 | 3 | 47/167 |
| http://78.12.246.160:3128 | MX | 2152 | 3 | 39/161 |
| http://78.12.246.160:9906 | MX | 2304 | 3 | 50/161 |
| http://43.216.197.62:24344 | MY | 2622 | 3 | 30/107 |
| http://43.216.197.62:26130 | MY | 2412 | 3 | 72/213 |
| http://47.129.105.10:6147 | SG | 1821 | 3 | 59/162 |
| http://47.129.130.0:18799 | SG | 4342 | 3 | 43/161 |
| http://47.129.130.0:9898 | SG | 4467 | 3 | 56/162 |
| http://195.62.50.208:8080 | TR | 2775 | 3 | 11/38 |
| http://210.176.45.235:8080 | TW | 1972 | 3 | 3/3 |
| http://3.21.247.154:59330 | US | 1110 | 3 | 47/201 |
| http://38.172.160.16:999 | VE | 6514 | 3 | 113/196 |
| socks5://183.60.148.6:20000 | CN | 4994 | 3 | 14/23 |
| socks5://37.44.209.68:1080 | CZ | 2589 | 3 | 3/3 |
| socks5://45.207.219.34:1080 | HK | 916 | 3 | 3/3 |
| socks5://199.180.133.183:1080 | ID | 4644 | 3 | 4/7 |
| socks5://178.92.72.205:1080 | IN | 4336 | 3 | 29/114 |
| socks5://212.112.115.211:1080 | KG | 2946 | 3 | 4/10 |
| socks5://5.255.97.22:1080 | NL | 5565 | 3 | 10/24 |
| socks5://194.44.116.121:1080 | UA | 4481 | 3 | 3/3 |
| socks5://69.87.200.101:20183 | US | 261 | 3 | 6/9 |
| socks5://104.222.245.104:20062 | US | 6328 | 3 | 3/3 |
| http://181.209.118.250:999 | AR | 6982 | 2 | 2/2 |
| http://190.123.83.137:999 | AR | 6620 | 2 | 63/82 |
