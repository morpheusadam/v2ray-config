# Proxy status

Generated 2026-12-15T10:41:07Z by `harvest.py`.

- **681** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1901** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23596** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 87/600 (14%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1469 |
| socks5 | 424 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 380 |
| US | 200 |
| CO | 83 |
| PH | 82 |
| MX | 74 |
| IN | 65 |
| BR | 64 |
| VE | 57 |
| RU | 52 |
| CN | 48 |
| BD | 45 |
| TR | 45 |
| TH | 43 |
| EC | 29 |
| AR | 28 |
| VN | 26 |
| CA | 25 |
| DE | 24 |
| DO | 24 |
| UA | 24 |
| ZA | 24 |
| JP | 23 |
| KE | 22 |
| PK | 21 |
| HK | 19 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 26 | 26 | 8 | 2026-12-15 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 62 | 62 | 10 | 2026-12-15 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-15 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 73 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 160 | 160 | 50 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 160 | 160 | 12 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 175 | 175 | 44 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 223 | 223 | 166 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-15 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 578 | 578 | 150 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1131 | 2026-12-15 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1700 | 1700 | 312 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1793 | 1793 | 192 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2045 | 2045 | 728 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2058 | 2058 | 1369 | 2026-12-15 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6617 | 6617 | 5272 | 2026-12-15 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11958 | 11958 | 2015 | 2026-12-15 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2611 | 120 | 230/249 |
| http://15.229.149.81:3128 | BR | 5010 | 32 | 115/159 |
| http://45.186.6.104:3128 | EC | 724 | 30 | 216/227 |
| socks5://101.36.104.46:10808 | JP | 3199 | 25 | 207/249 |
| http://15.229.149.81:1080 | BR | 2665 | 13 | 97/151 |
| http://16.28.101.55:2080 | ZA | 2155 | 13 | 72/189 |
| http://13.239.253.213:29050 | AU | 2375 | 12 | 50/161 |
| http://16.51.53.116:23517 | AU | 2216 | 12 | 66/165 |
| http://15.223.187.219:55865 | CA | 932 | 12 | 71/163 |
| http://51.85.44.162:31819 | IL | 1335 | 12 | 62/101 |
| http://3.26.199.107:1234 | AU | 2354 | 11 | 56/162 |
| http://13.239.253.213:3128 | AU | 2325 | 11 | 70/214 |
| http://51.16.4.39:1461 | IL | 2260 | 11 | 63/233 |
| http://18.142.95.213:8095 | SG | 2850 | 11 | 58/209 |
| http://16.28.101.55:8480 | ZA | 2144 | 11 | 52/166 |
| http://43.202.114.177:7428 | KR | 2400 | 10 | 78/163 |
| http://78.14.19.3:3128 | MX | 1116 | 10 | 68/209 |
| http://13.215.184.250:3128 | SG | 2867 | 10 | 63/135 |
| http://16.174.124.173:425 | CA | 1479 | 9 | 63/217 |
| http://35.183.78.223:58093 | CA | 909 | 9 | 62/147 |
| http://141.94.22.37:3128 | FR | 635 | 9 | 60/65 |
| http://203.86.122.227:3128 | HK | 1194 | 9 | 26/27 |
| http://43.207.113.167:7579 | JP | 1989 | 9 | 59/201 |
| http://20.98.234.24:8080 | US | 250 | 9 | 52/53 |
| http://43.198.78.37:9571 | HK | 1789 | 8 | 59/216 |
| http://15.152.38.117:48871 | JP | 1688 | 8 | 66/213 |
| http://15.152.38.117:5773 | JP | 1772 | 8 | 42/189 |
| http://52.195.147.51:3128 | JP | 2054 | 8 | 74/213 |
| http://34.43.46.91:80 | US | 403 | 8 | 237/249 |
| socks5://5.255.109.35:1080 | NL | 3691 | 8 | 10/11 |
| http://3.26.199.107:9904 | AU | 2425 | 7 | 49/159 |
| http://16.26.208.68:18596 | AU | 2789 | 7 | 81/214 |
| http://16.51.5.77:16637 | AU | 2828 | 7 | 59/189 |
| http://16.51.53.116:8466 | AU | 2395 | 7 | 46/165 |
| http://18.230.23.72:25761 | BR | 1793 | 7 | 71/209 |
| http://18.230.23.72:26881 | BR | 2080 | 7 | 48/165 |
| http://18.157.159.247:13401 | DE | 3436 | 7 | 59/209 |
| http://43.207.113.167:4921 | JP | 1740 | 7 | 53/200 |
| http://52.195.147.51:5001 | JP | 1892 | 7 | 60/209 |
| http://43.202.114.177:31192 | KR | 2424 | 7 | 58/159 |
| http://78.12.136.220:443 | MX | 1706 | 7 | 51/171 |
| http://78.12.246.160:3128 | MX | 1403 | 7 | 43/165 |
| http://78.12.246.160:9906 | MX | 1463 | 7 | 54/165 |
| http://16.51.5.77:58605 | AU | 2855 | 6 | 67/213 |
| http://51.17.99.116:37158 | IL | 1235 | 6 | 50/135 |
| http://51.17.99.116:40013 | IL | 1276 | 6 | 56/137 |
| http://16.176.232.186:1222 | AU | 3157 | 5 | 60/165 |
| http://18.157.159.247:23949 | DE | 1751 | 5 | 36/133 |
| http://108.137.124.195:8998 | ID | 2104 | 5 | 65/208 |
| http://40.192.70.191:11223 | IN | 2339 | 5 | 39/93 |
| http://40.192.70.191:4980 | IN | 2569 | 5 | 29/79 |
| http://78.14.19.3:3125 | MX | 967 | 5 | 38/109 |
| socks5://190.218.162.253:1080 | PA | 4320 | 5 | 5/5 |
| http://16.26.208.68:1256 | AU | 3500 | 4 | 48/189 |
| http://16.176.232.186:6547 | AU | 3120 | 4 | 43/161 |
| http://35.183.78.223:6666 | CA | 886 | 4 | 49/145 |
| http://102.244.78.61:8081 | CM | 1296 | 4 | 101/135 |
| http://102.244.78.61:8083 | CM | 1291 | 4 | 107/137 |
| http://102.244.78.61:8085 | CM | 1304 | 4 | 103/139 |
| http://102.244.78.61:8086 | CM | 1299 | 4 | 99/137 |
| http://123.121.129.83:8888 | CN | 5104 | 4 | 8/17 |
| http://103.133.26.72:8080 | ID | 4499 | 4 | 116/175 |
| http://103.133.26.73:3128 | ID | 2556 | 4 | 133/227 |
| http://103.133.26.119:8080 | ID | 1768 | 4 | 100/159 |
| http://13.209.65.136:18108 | KR | 2025 | 4 | 47/147 |
| http://45.136.253.145:3128 | TH | 1165 | 4 | 41/53 |
| socks5://101.36.104.239:10808 | JP | 5226 | 4 | 202/249 |
| http://187.102.219.34:999 | AR | 4906 | 3 | 107/200 |
| http://3.26.98.202:34927 | AU | 3197 | 3 | 9/12 |
| http://3.96.141.200:8084 | CA | 1012 | 3 | 26/75 |
| http://40.177.104.199:38213 | CA | 1320 | 3 | 50/171 |
| http://40.177.104.199:48086 | CA | 1342 | 3 | 67/216 |
| http://56.112.92.32:4904 | CA | 1269 | 3 | 51/159 |
| http://16.18.22.211:36560 | CH | 1240 | 3 | 70/199 |
| http://16.18.22.211:9090 | CH | 980 | 3 | 72/209 |
| http://102.244.78.61:8084 | CM | 1301 | 3 | 100/137 |
| http://102.244.78.61:8088 | CM | 1295 | 3 | 102/137 |
| http://102.244.78.61:8089 | CM | 1299 | 3 | 101/137 |
| http://114.246.205.57:8888 | CN | 4238 | 3 | 3/3 |
| http://45.65.138.48:999 | CO | 3243 | 3 | 135/249 |
| http://15.217.107.97:45779 | ES | 2684 | 3 | 49/159 |
| http://15.217.107.97:9675 | ES | 1836 | 3 | 40/148 |
| http://15.217.214.40:41371 | ES | 1072 | 3 | 64/213 |
| http://51.94.221.175:1857 | ES | 886 | 3 | 61/190 |
| http://18.163.182.106:48333 | HK | 5769 | 3 | 31/150 |
| http://108.137.124.195:8123 | ID | 2443 | 3 | 41/166 |
| http://160.22.205.55:7777 | ID | 6021 | 3 | 3/3 |
| http://51.17.99.135:2024 | IL | 1324 | 3 | 62/166 |
| http://51.17.99.135:42052 | IL | 2426 | 3 | 38/151 |
| http://102.0.14.242:8080 | KE | 1431 | 3 | 8/47 |
| http://206.135.47.109:999 | MX | 5907 | 3 | 29/70 |
| http://193.33.157.24:8080 | SY | 3546 | 3 | 5/22 |
| http://54.198.140.56:4562 | US | 925 | 3 | 47/148 |
| http://138.2.217.100:8888 | US | 2192 | 3 | 3/3 |
| http://13.245.161.189:51292 | ZA | 2577 | 3 | 62/209 |
| socks5://104.238.176.200:10808 | DE | 1340 | 3 | 3/3 |
| socks5://185.143.176.162:1080 | GE | 4053 | 3 | 7/16 |
| socks5://123.58.219.171:10808 | HK | 4431 | 3 | 187/249 |
| socks5://178.237.2.126:1080 | IT | 916 | 3 | 5/8 |
| socks5://97.68.153.2:1080 | US | 4738 | 3 | 7/22 |
