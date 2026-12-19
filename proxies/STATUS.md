# Proxy status

Generated 2026-12-19T17:39:57Z by `harvest.py`.

- **1225** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3255** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24527** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 110/600 (18%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2637 |
| socks5 | 613 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 896 |
| US | 205 |
| PH | 181 |
| CO | 129 |
| MX | 123 |
| ?? | 114 |
| TH | 103 |
| BR | 95 |
| BD | 89 |
| RU | 88 |
| VE | 88 |
| IN | 80 |
| TR | 77 |
| PK | 62 |
| UA | 53 |
| EC | 49 |
| VN | 48 |
| PE | 41 |
| DO | 37 |
| KE | 35 |
| AR | 34 |
| JP | 31 |
| ZA | 28 |
| CL | 25 |
| CA | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 2 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 36 | 36 | 8 | 2026-12-19 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-19 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 127 | 127 | 37 | 2026-12-19 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 73 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 208 | 208 | 8 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 231 | 231 | 62 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 309 | 309 | 66 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 341 | 341 | 201 | 2026-12-19 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 455 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1018 | 1018 | 235 | 2026-12-19 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1451 | 1451 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1132 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1748 | 1748 | 188 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1590 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1870 | 1870 | 1346 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2270 | 2270 | 982 | 2026-12-19 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7352 | 7352 | 5735 | 2026-12-19 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14243 | 14243 | 2460 | 2026-12-19 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2117 | 42 | 125/169 |
| http://15.229.149.81:1080 | BR | 3008 | 23 | 107/161 |
| http://16.28.101.55:2080 | ZA | 2254 | 23 | 82/199 |
| http://15.223.187.219:55865 | CA | 836 | 22 | 81/173 |
| http://51.85.44.162:31819 | IL | 1417 | 22 | 72/111 |
| http://3.26.199.107:1234 | AU | 2366 | 21 | 66/172 |
| http://13.239.253.213:3128 | AU | 2106 | 21 | 80/224 |
| http://78.14.19.3:3128 | MX | 2624 | 20 | 78/219 |
| http://13.215.184.250:3128 | SG | 4294 | 20 | 73/145 |
| http://16.174.124.173:425 | CA | 1438 | 19 | 73/227 |
| http://141.94.22.37:3128 | FR | 486 | 19 | 70/75 |
| http://203.86.122.227:3128 | HK | 1300 | 19 | 36/37 |
| http://20.98.234.24:8080 | US | 79 | 19 | 62/63 |
| http://18.230.23.72:25761 | BR | 1906 | 17 | 81/219 |
| http://18.157.159.247:13401 | DE | 3639 | 17 | 69/219 |
| http://78.12.246.160:3128 | MX | 4046 | 17 | 53/175 |
| http://78.12.246.160:9906 | MX | 3568 | 17 | 64/175 |
| http://40.192.70.191:11223 | IN | 2122 | 15 | 49/103 |
| http://13.209.65.136:18108 | KR | 2414 | 14 | 57/157 |
| http://40.177.104.199:38213 | CA | 1352 | 13 | 60/181 |
| http://40.177.104.199:48086 | CA | 2187 | 13 | 77/226 |
| http://51.85.44.162:8089 | IL | 1283 | 12 | 61/109 |
| http://13.245.183.150:8182 | ZA | 2824 | 12 | 85/227 |
| http://56.112.93.245:8142 | CA | 2335 | 11 | 67/175 |
| http://43.216.197.62:26130 | MY | 2503 | 11 | 85/227 |
| http://47.129.105.10:6147 | SG | 4203 | 11 | 72/176 |
| http://18.144.86.139:23407 | US | 1374 | 11 | 61/223 |
| http://187.245.214.245:999 | MX | 1211 | 7 | 15/19 |
| http://3.231.160.150:41552 | US | 3635 | 7 | 24/90 |
| http://16.28.101.55:8480 | ZA | 2108 | 7 | 61/176 |
| socks5://101.36.104.46:10808 | JP | 2117 | 7 | 216/259 |
| socks5://160.119.151.50:1080 | UG | 4247 | 7 | 7/7 |
| http://18.230.23.72:26881 | BR | 1795 | 6 | 57/175 |
| http://56.112.92.32:11980 | CA | 4017 | 6 | 46/169 |
| http://56.112.92.32:4904 | CA | 4322 | 6 | 59/169 |
| http://56.112.93.245:32650 | CA | 4456 | 6 | 52/158 |
| http://190.12.150.244:999 | EC | 3721 | 6 | 192/255 |
| http://18.222.231.188:9999 | US | 866 | 6 | 14/42 |
| http://54.198.140.56:8049 | US | 1170 | 6 | 16/32 |
| socks5://121.169.46.116:1090 | KR | 3416 | 6 | 172/259 |
| http://3.26.199.107:9904 | AU | 2094 | 5 | 58/169 |
| http://18.231.214.206:14559 | BR | 2201 | 5 | 76/237 |
| http://18.231.214.206:443 | BR | 5360 | 5 | 48/175 |
| http://102.244.78.61:8085 | CM | 1314 | 5 | 112/149 |
| http://102.244.78.61:8087 | CM | 1292 | 5 | 108/149 |
| http://102.244.78.61:8088 | CM | 1294 | 5 | 110/147 |
| http://181.78.195.136:999 | EC | 5947 | 5 | 5/5 |
| http://15.232.45.244:3127 | ID | 3068 | 5 | 68/219 |
| http://160.22.45.114:8080 | ID | 3332 | 5 | 74/118 |
| http://13.209.65.136:34155 | KR | 4278 | 5 | 41/126 |
| http://43.216.197.62:24344 | MY | 3368 | 5 | 42/121 |
| http://165.154.162.73:8888 | US | 2408 | 5 | 160/259 |
| http://154.59.56.72:999 | VE | 3739 | 5 | 156/218 |
| http://154.59.56.73:999 | VE | 4629 | 5 | 157/231 |
| http://154.59.56.76:999 | VE | 2961 | 5 | 152/219 |
| socks5://177.253.209.58:1080 | CO | 4699 | 5 | 5/5 |
| socks5://176.122.106.90:1080 | UA | 2068 | 5 | 8/14 |
| http://138.117.13.129:999 | AR | 4897 | 4 | 25/91 |
| http://168.194.34.196:9001 | AR | 1422 | 4 | 106/257 |
| http://16.18.22.211:9090 | CH | 3303 | 4 | 80/219 |
| http://185.191.239.248:3128 | CH | 4351 | 4 | 172/258 |
| http://102.244.78.61:8083 | CM | 1283 | 4 | 114/147 |
| http://102.244.78.61:8089 | CM | 1293 | 4 | 108/147 |
| http://102.244.78.61:8090 | CM | 1332 | 4 | 109/151 |
| http://181.119.177.229:999 | GT | 6378 | 4 | 34/153 |
| http://176.111.37.5:39811 | HK | 783 | 4 | 239/259 |
| http://190.61.37.142:999 | HN | 6890 | 4 | 27/97 |
| http://187.251.224.167:80 | MX | 1550 | 4 | 84/255 |
| http://154.208.58.97:8081 | PK | 4744 | 4 | 5/13 |
| http://43.156.237.221:80 | SG | 1647 | 4 | 60/257 |
| socks5://177.253.196.99:1080 | CO | 632 | 4 | 9/21 |
| socks5://177.253.213.4:1080 | CO | 1703 | 4 | 4/4 |
| socks5://45.137.98.74:1080 | DE | 5875 | 4 | 12/17 |
| socks5://101.36.104.239:10808 | JP | 2203 | 4 | 210/259 |
| socks5://138.2.216.186:1080 | US | 6459 | 4 | 64/253 |
| http://13.239.253.213:29050 | AU | 2197 | 3 | 59/171 |
| http://45.115.114.41:2379 | BD | 6701 | 3 | 67/225 |
| http://45.171.129.0:8080 | BR | 5055 | 3 | 3/3 |
| http://3.96.141.200:8084 | CA | 3069 | 3 | 32/85 |
| http://216.28.154.10:999 | CO | 4085 | 3 | 17/62 |
| http://157.100.63.247:999 | EC | 5161 | 3 | 24/56 |
| http://177.234.217.45:999 | EC | 1325 | 3 | 68/190 |
| http://177.234.217.46:999 | EC | 3581 | 3 | 75/206 |
| http://148.230.27.77:999 | GT | 4582 | 3 | 6/8 |
| http://38.58.116.17:3125 | ID | 4602 | 3 | 3/3 |
| http://38.183.146.5:7777 | ID | 2552 | 3 | 31/114 |
| http://38.211.24.58:8080 | ID | 7149 | 3 | 26/90 |
| http://38.226.241.242:8080 | ID | 3693 | 3 | 56/247 |
| http://43.229.254.221:8181 | ID | 5111 | 3 | 28/109 |
| http://103.125.19.94:8080 | ID | 6761 | 3 | 35/122 |
| http://103.144.18.91:8080 | ID | 3748 | 3 | 45/172 |
| http://103.157.78.63:8080 | ID | 1968 | 3 | 28/90 |
| http://103.176.96.123:8082 | ID | 5845 | 3 | 59/204 |
| http://103.176.96.180:8090 | ID | 4340 | 3 | 11/61 |
| http://108.137.124.195:8123 | ID | 2612 | 3 | 50/176 |
| http://144.79.181.39:8090 | ID | 2698 | 3 | 23/136 |
| http://13.203.226.116:4519 | IN | 1799 | 3 | 13/17 |
| http://5.200.72.62:3128 | IR | 1262 | 3 | 8/71 |
| http://52.195.147.51:3128 | JP | 2238 | 3 | 82/223 |
| http://102.203.101.155:8080 | KE | 6608 | 3 | 44/203 |
