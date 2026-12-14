# Proxy status

Generated 2026-12-14T04:22:50Z by `harvest.py`.

- **1106** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1934** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24998** endpoints on record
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
| http | 1482 |
| socks5 | 443 |
| socks4 | 9 |

| country | entries |
|---|---|
| ID | 373 |
| US | 200 |
| PH | 96 |
| CO | 75 |
| MX | 74 |
| BR | 65 |
| VE | 58 |
| CN | 56 |
| IN | 54 |
| RU | 53 |
| BD | 41 |
| PK | 39 |
| TH | 39 |
| TR | 38 |
| EC | 37 |
| AR | 34 |
| CA | 27 |
| DO | 27 |
| AU | 24 |
| HK | 23 |
| UA | 23 |
| ZA | 23 |
| KE | 22 |
| VN | 22 |
| KR | 18 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 1 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 62 | 62 | 17 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 84 | 84 | 11 | 2026-12-14 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-14 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 56 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 280 | 280 | 46 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 365 | 365 | 242 | 2026-12-14 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-14 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-14 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 811 | 811 | 58 | 2026-12-14 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 923 | 923 | 361 | 2026-12-14 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1109 | 1109 | 298 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1110 | 2026-12-14 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1694 | 1694 | 198 | 2026-12-14 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1579 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2219 | 2219 | 201 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2472 | 2472 | 724 | 2026-12-14 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2495 | 2495 | 1729 | 2026-12-14 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6568 | 6568 | 5141 | 2026-12-14 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13082 | 13082 | 2583 | 2026-12-14 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1493 | 118 | 228/247 |
| http://15.229.149.81:3128 | BR | 1775 | 30 | 113/157 |
| http://45.186.6.104:3128 | EC | 724 | 28 | 214/225 |
| socks5://101.36.104.46:10808 | JP | 941 | 23 | 205/247 |
| http://20.235.56.94:8080 | IN | 1172 | 22 | 32/33 |
| http://15.229.149.81:1080 | BR | 1717 | 11 | 95/149 |
| http://16.28.101.55:2080 | ZA | 2224 | 11 | 70/187 |
| http://13.239.253.213:29050 | AU | 1957 | 10 | 48/159 |
| http://16.51.53.116:23517 | AU | 2347 | 10 | 64/163 |
| http://15.223.187.219:55865 | CA | 994 | 10 | 69/161 |
| http://51.85.44.162:31819 | IL | 1943 | 10 | 60/99 |
| http://3.26.199.107:1234 | AU | 2417 | 9 | 54/160 |
| http://13.239.253.213:3128 | AU | 3110 | 9 | 68/212 |
| http://18.231.126.121:15444 | BR | 1838 | 9 | 54/187 |
| http://51.16.4.39:1461 | IL | 1555 | 9 | 61/231 |
| http://51.16.4.39:47142 | IL | 1433 | 9 | 46/163 |
| http://18.142.95.213:8095 | SG | 2066 | 9 | 56/207 |
| http://18.222.28.236:1256 | US | 1053 | 9 | 48/119 |
| http://16.28.101.55:8480 | ZA | 2086 | 9 | 50/164 |
| http://43.202.114.177:7428 | KR | 1792 | 8 | 76/161 |
| http://78.14.19.3:3128 | MX | 1417 | 8 | 66/207 |
| http://13.215.184.250:3128 | SG | 1750 | 8 | 61/133 |
| http://16.174.124.173:425 | CA | 1283 | 7 | 61/215 |
| http://35.183.78.223:58093 | CA | 993 | 7 | 60/145 |
| http://141.94.22.37:3128 | FR | 1346 | 7 | 58/63 |
| http://203.86.122.227:3128 | HK | 1680 | 7 | 24/25 |
| http://43.207.113.167:7579 | JP | 3022 | 7 | 57/199 |
| http://187.245.214.245:999 | MX | 4636 | 7 | 7/7 |
| http://20.98.234.24:8080 | US | 304 | 7 | 50/51 |
| http://43.198.78.37:9571 | HK | 3086 | 6 | 57/214 |
| http://15.232.45.244:3127 | ID | 2706 | 6 | 59/207 |
| http://13.233.172.115:57644 | IN | 2816 | 6 | 24/65 |
| http://15.152.38.117:48871 | JP | 2193 | 6 | 64/211 |
| http://15.152.38.117:5773 | JP | 1992 | 6 | 40/187 |
| http://52.195.147.51:3128 | JP | 2001 | 6 | 72/211 |
| http://34.43.46.91:80 | US | 431 | 6 | 235/247 |
| http://13.245.183.150:31346 | ZA | 1942 | 6 | 36/164 |
| socks5://5.255.109.35:1080 | NL | 1908 | 6 | 8/9 |
| http://3.26.199.107:9904 | AU | 2018 | 5 | 47/157 |
| http://16.26.208.68:18596 | AU | 2367 | 5 | 79/212 |
| http://16.51.5.77:16637 | AU | 2234 | 5 | 57/187 |
| http://16.51.53.116:8466 | AU | 2341 | 5 | 44/163 |
| http://18.230.23.72:25761 | BR | 2037 | 5 | 69/207 |
| http://18.230.23.72:26881 | BR | 3158 | 5 | 46/163 |
| http://18.231.214.206:14559 | BR | 1906 | 5 | 67/225 |
| http://18.157.159.247:13401 | DE | 956 | 5 | 57/207 |
| http://43.207.113.167:4921 | JP | 3117 | 5 | 51/198 |
| http://52.195.147.51:5001 | JP | 1760 | 5 | 58/207 |
| http://43.202.114.177:31192 | KR | 1984 | 5 | 56/157 |
| http://78.12.136.220:443 | MX | 1411 | 5 | 49/169 |
| http://78.12.246.160:3128 | MX | 1173 | 5 | 41/163 |
| http://78.12.246.160:9906 | MX | 1171 | 5 | 52/163 |
| http://43.216.197.62:24344 | MY | 1992 | 5 | 32/109 |
| http://43.216.197.62:26130 | MY | 1834 | 5 | 74/215 |
| http://47.129.105.10:6147 | SG | 1900 | 5 | 61/164 |
| http://47.129.130.0:18799 | SG | 5825 | 5 | 45/163 |
| http://47.129.130.0:9898 | SG | 4745 | 5 | 58/164 |
| http://38.172.160.16:999 | VE | 3003 | 5 | 115/198 |
| socks5://5.255.97.22:1080 | NL | 2226 | 5 | 12/26 |
| http://16.51.5.77:58605 | AU | 2372 | 4 | 65/211 |
| http://111.201.101.131:8888 | CN | 1921 | 4 | 4/4 |
| http://114.244.213.240:8888 | CN | 1814 | 4 | 4/4 |
| http://123.121.123.216:8888 | CN | 2447 | 4 | 35/71 |
| http://38.44.17.142:999 | DO | 4827 | 4 | 26/39 |
| http://51.17.99.116:37158 | IL | 1608 | 4 | 48/133 |
| http://51.17.99.116:40013 | IL | 1571 | 4 | 54/135 |
| http://18.61.230.250:36925 | IN | 2041 | 4 | 60/214 |
| http://47.129.105.10:56945 | SG | 1908 | 4 | 49/164 |
| socks5://47.247.129.218:1080 | IN | 3065 | 4 | 4/4 |
| socks5://104.222.242.132:20147 | US | 4190 | 4 | 7/10 |
| http://16.176.232.186:1222 | AU | 2828 | 3 | 58/163 |
| http://15.223.187.219:35507 | CA | 867 | 3 | 48/160 |
| http://185.191.239.248:3128 | CH | 1726 | 3 | 163/246 |
| http://45.65.137.218:999 | CO | 4023 | 3 | 121/212 |
| http://186.96.111.214:999 | CO | 3846 | 3 | 117/236 |
| http://18.157.159.247:23949 | DE | 976 | 3 | 34/131 |
| http://177.234.217.83:999 | EC | 4412 | 3 | 56/94 |
| http://177.234.217.91:999 | EC | 3976 | 3 | 18/33 |
| http://108.137.124.195:8998 | ID | 3372 | 3 | 63/206 |
| http://40.192.70.191:11223 | IN | 2172 | 3 | 37/91 |
| http://40.192.70.191:4980 | IN | 2305 | 3 | 27/77 |
| http://78.14.19.3:3125 | MX | 1255 | 3 | 36/107 |
| http://187.172.50.220:999 | MX | 3231 | 3 | 5/7 |
| http://206.135.47.108:999 | MX | 4811 | 3 | 57/115 |
| http://38.172.181.51:999 | VE | 2230 | 3 | 20/38 |
| http://138.59.11.224:999 | VE | 6109 | 3 | 19/101 |
| http://200.59.191.27:999 | VE | 2177 | 3 | 165/242 |
| socks5://27.112.79.97:1080 | ID | 1221 | 3 | 7/36 |
| socks5://102.223.123.27:1080 | KM | 2639 | 3 | 6/8 |
| socks5://170.80.16.69:1080 | NI | 918 | 3 | 5/9 |
| socks5://124.41.231.181:1080 | NP | 7025 | 3 | 3/3 |
| socks5://190.218.162.253:1080 | PA | 1560 | 3 | 3/3 |
| socks5://94.62.145.142:1080 | PT | 6140 | 3 | 4/6 |
| socks5://43.156.199.142:1080 | SG | 2415 | 3 | 6/9 |
| socks5://178.158.197.164:1080 | UA | 2317 | 3 | 3/3 |
| socks5://69.87.200.101:20089 | US | 2180 | 3 | 3/3 |
| socks5://69.87.200.101:20184 | US | 2204 | 3 | 3/3 |
| socks5://104.222.242.132:20089 | US | 5256 | 3 | 3/3 |
| socks5://104.222.245.104:20014 | US | 4151 | 3 | 8/15 |
| socks5://104.222.245.104:20038 | US | 3156 | 3 | 3/3 |
