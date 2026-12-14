# Proxy status

Generated 2026-12-14T08:44:39Z by `harvest.py`.

- **902** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1962** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25099** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 149/600 (25%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1520 |
| socks5 | 430 |
| socks4 | 12 |

| country | entries |
|---|---|
| ID | 410 |
| US | 171 |
| ?? | 105 |
| PH | 87 |
| MX | 82 |
| CO | 81 |
| BR | 66 |
| VE | 58 |
| IN | 54 |
| RU | 53 |
| CN | 51 |
| TH | 41 |
| TR | 41 |
| BD | 35 |
| AR | 32 |
| EC | 31 |
| PK | 28 |
| DO | 25 |
| ZA | 23 |
| DE | 21 |
| CA | 19 |
| KE | 19 |
| HK | 18 |
| NL | 18 |
| UA | 17 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 2 | 2 | 1 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 26 | 26 | 2 | 2026-12-14 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 55 | 55 | 15 | 2026-12-14 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-14 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 63 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 236 | 236 | 43 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-14 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 452 | 452 | 336 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 487 | 487 | 40 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 682 | 682 | 222 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 983 | 983 | 252 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1115 | 2026-12-14 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1706 | 1706 | 213 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1579 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2219 | 2219 | 191 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2472 | 2472 | 724 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2495 | 2495 | 1700 | 2026-12-14 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6568 | 6568 | 5157 | 2026-12-14 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13082 | 13082 | 2587 | 2026-12-14 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2668 | 119 | 229/248 |
| http://15.229.149.81:3128 | BR | 2521 | 31 | 114/158 |
| http://45.186.6.104:3128 | EC | 894 | 29 | 215/226 |
| socks5://101.36.104.46:10808 | JP | 675 | 24 | 206/248 |
| http://15.229.149.81:1080 | BR | 2314 | 12 | 96/150 |
| http://16.28.101.55:2080 | ZA | 2238 | 12 | 71/188 |
| http://13.239.253.213:29050 | AU | 3401 | 11 | 49/160 |
| http://16.51.53.116:23517 | AU | 2106 | 11 | 65/164 |
| http://15.223.187.219:55865 | CA | 1441 | 11 | 70/162 |
| http://51.85.44.162:31819 | IL | 1428 | 11 | 61/100 |
| http://3.26.199.107:1234 | AU | 1847 | 10 | 55/161 |
| http://13.239.253.213:3128 | AU | 2299 | 10 | 69/213 |
| http://51.16.4.39:1461 | IL | 1496 | 10 | 62/232 |
| http://18.142.95.213:8095 | SG | 1928 | 10 | 57/208 |
| http://18.222.28.236:1256 | US | 1128 | 10 | 49/120 |
| http://16.28.101.55:8480 | ZA | 2303 | 10 | 51/165 |
| http://43.202.114.177:7428 | KR | 1941 | 9 | 77/162 |
| http://78.14.19.3:3128 | MX | 1338 | 9 | 67/208 |
| http://13.215.184.250:3128 | SG | 2051 | 9 | 62/134 |
| http://16.174.124.173:425 | CA | 1225 | 8 | 62/216 |
| http://35.183.78.223:58093 | CA | 993 | 8 | 61/146 |
| http://141.94.22.37:3128 | FR | 3271 | 8 | 59/64 |
| http://203.86.122.227:3128 | HK | 1045 | 8 | 25/26 |
| http://43.207.113.167:7579 | JP | 1743 | 8 | 58/200 |
| http://187.245.214.245:999 | MX | 1802 | 8 | 8/8 |
| http://20.98.234.24:8080 | US | 430 | 8 | 51/52 |
| http://43.198.78.37:9571 | HK | 1763 | 7 | 58/215 |
| http://15.232.45.244:3127 | ID | 2972 | 7 | 60/208 |
| http://15.152.38.117:48871 | JP | 1802 | 7 | 65/212 |
| http://15.152.38.117:5773 | JP | 1872 | 7 | 41/188 |
| http://52.195.147.51:3128 | JP | 1712 | 7 | 73/212 |
| http://34.43.46.91:80 | US | 649 | 7 | 236/248 |
| http://13.245.183.150:31346 | ZA | 2341 | 7 | 37/165 |
| socks5://5.255.109.35:1080 | NL | 1004 | 7 | 9/10 |
| http://3.26.199.107:9904 | AU | 1949 | 6 | 48/158 |
| http://16.26.208.68:18596 | AU | 2767 | 6 | 80/213 |
| http://16.51.5.77:16637 | AU | 2718 | 6 | 58/188 |
| http://16.51.53.116:8466 | AU | 2309 | 6 | 45/164 |
| http://18.230.23.72:25761 | BR | 2469 | 6 | 70/208 |
| http://18.230.23.72:26881 | BR | 1951 | 6 | 47/164 |
| http://18.157.159.247:13401 | DE | 1028 | 6 | 58/208 |
| http://43.207.113.167:4921 | JP | 1572 | 6 | 52/199 |
| http://52.195.147.51:5001 | JP | 2042 | 6 | 59/208 |
| http://43.202.114.177:31192 | KR | 2372 | 6 | 57/158 |
| http://78.12.136.220:443 | MX | 3265 | 6 | 50/170 |
| http://78.12.246.160:3128 | MX | 1416 | 6 | 42/164 |
| http://78.12.246.160:9906 | MX | 1274 | 6 | 53/164 |
| http://47.129.130.0:9898 | SG | 4968 | 6 | 59/165 |
| http://16.51.5.77:58605 | AU | 3196 | 5 | 66/212 |
| http://111.201.101.131:8888 | CN | 3734 | 5 | 5/5 |
| http://51.17.99.116:37158 | IL | 1632 | 5 | 49/134 |
| http://51.17.99.116:40013 | IL | 1666 | 5 | 55/136 |
| http://16.176.232.186:1222 | AU | 2307 | 4 | 59/164 |
| http://185.191.239.248:3128 | CH | 2713 | 4 | 164/247 |
| http://45.65.137.218:999 | CO | 4708 | 4 | 122/213 |
| http://18.157.159.247:23949 | DE | 1088 | 4 | 35/132 |
| http://108.137.124.195:8998 | ID | 3010 | 4 | 64/207 |
| http://40.192.70.191:11223 | IN | 2683 | 4 | 38/92 |
| http://40.192.70.191:4980 | IN | 2401 | 4 | 28/78 |
| http://78.14.19.3:3125 | MX | 1208 | 4 | 37/108 |
| http://187.172.50.220:999 | MX | 3368 | 4 | 6/8 |
| http://206.135.47.108:999 | MX | 4566 | 4 | 58/116 |
| http://38.172.181.51:999 | VE | 7938 | 4 | 21/39 |
| socks5://124.41.231.181:1080 | NP | 5931 | 4 | 4/4 |
| socks5://190.218.162.253:1080 | PA | 2698 | 4 | 4/4 |
| socks5://104.222.245.104:20014 | US | 4332 | 4 | 9/16 |
| http://16.26.208.68:1256 | AU | 2730 | 3 | 47/188 |
| http://16.176.232.186:6547 | AU | 4185 | 3 | 42/160 |
| http://35.183.78.223:6666 | CA | 870 | 3 | 48/144 |
| http://184.70.113.34:3128 | CA | 7663 | 3 | 68/246 |
| http://102.244.78.61:8080 | CM | 1428 | 3 | 104/137 |
| http://102.244.78.61:8081 | CM | 1426 | 3 | 100/134 |
| http://102.244.78.61:8082 | CM | 1385 | 3 | 105/137 |
| http://102.244.78.61:8083 | CM | 1390 | 3 | 106/136 |
| http://102.244.78.61:8085 | CM | 1429 | 3 | 102/138 |
| http://102.244.78.61:8086 | CM | 1394 | 3 | 98/136 |
| http://102.244.78.61:8087 | CM | 1382 | 3 | 100/138 |
| http://102.244.78.61:8090 | CM | 1431 | 3 | 102/140 |
| http://114.249.231.106:8888 | CN | 6557 | 3 | 15/43 |
| http://114.249.236.84:8888 | CN | 6585 | 3 | 4/8 |
| http://123.121.129.83:8888 | CN | 2125 | 3 | 7/16 |
| http://181.78.25.252:999 | CO | 4323 | 3 | 18/82 |
| http://15.232.45.244:38353 | ID | 2642 | 3 | 48/203 |
| http://103.69.106.158:8181 | ID | 7811 | 3 | 10/36 |
| http://103.133.26.72:8080 | ID | 1208 | 3 | 115/174 |
| http://103.133.26.73:3128 | ID | 1227 | 3 | 132/226 |
| http://103.133.26.119:8080 | ID | 1593 | 3 | 99/158 |
| http://202.47.185.35:8080 | ID | 1379 | 3 | 47/219 |
| http://13.209.65.136:18108 | KR | 2542 | 3 | 46/146 |
| http://202.166.220.40:8080 | NP | 6335 | 3 | 33/148 |
| http://13.215.184.250:55059 | SG | 2163 | 3 | 38/116 |
| http://45.136.253.145:3128 | TH | 965 | 3 | 40/52 |
| socks5://85.187.5.96:1080 | BG | 1577 | 3 | 5/10 |
| socks5://177.26.121.27:1080 | BR | 4370 | 3 | 4/8 |
| socks5://45.137.98.74:1080 | DE | 5148 | 3 | 4/6 |
| socks5://91.107.179.68:10809 | DE | 1671 | 3 | 100/181 |
| socks5://101.36.104.239:10808 | JP | 1439 | 3 | 201/248 |
| socks5://102.0.41.192:1080 | KE | 5023 | 3 | 5/10 |
| socks5://212.118.41.183:1080 | NL | 897 | 3 | 7/8 |
| socks5://176.122.106.90:1080 | UA | 1638 | 3 | 3/3 |
