# Proxy status

Generated 2026-12-15T14:48:00Z by `harvest.py`.

- **698** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1656** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24001** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 121/600 (20%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1226 |
| socks5 | 426 |
| socks4 | 4 |

| country | entries |
|---|---|
| ID | 322 |
| US | 195 |
| MX | 76 |
| PH | 71 |
| CO | 68 |
| IN | 65 |
| RU | 51 |
| BR | 49 |
| BD | 47 |
| VE | 43 |
| TR | 38 |
| TH | 37 |
| CN | 36 |
| EC | 27 |
| UA | 25 |
| CA | 24 |
| DO | 24 |
| KE | 24 |
| DE | 23 |
| JP | 22 |
| AR | 21 |
| PK | 19 |
| HK | 18 |
| VN | 18 |
| KH | 17 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 33 | 33 | 5 | 2026-12-15 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 35 | 35 | 10 | 2026-12-15 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-15 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 69 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 184 | 184 | 58 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 246 | 246 | 175 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-15 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-15 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 427 | 427 | 129 | 2026-12-15 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-15 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 454 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 737 | 737 | 141 | 2026-12-15 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 792 | 792 | 339 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1120 | 2026-12-15 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1710 | 1710 | 326 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1793 | 1793 | 186 | 2026-12-15 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2045 | 2045 | 728 | 2026-12-15 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2058 | 2058 | 1368 | 2026-12-15 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6617 | 6617 | 5302 | 2026-12-15 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11958 | 11958 | 1852 | 2026-12-15 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1281 | 121 | 231/250 |
| http://15.229.149.81:3128 | BR | 1919 | 33 | 116/160 |
| http://45.186.6.104:3128 | EC | 686 | 31 | 217/228 |
| socks5://101.36.104.46:10808 | JP | 1058 | 26 | 208/250 |
| http://15.229.149.81:1080 | BR | 2001 | 14 | 98/152 |
| http://16.28.101.55:2080 | ZA | 1929 | 14 | 73/190 |
| http://13.239.253.213:29050 | AU | 2192 | 13 | 51/162 |
| http://16.51.53.116:23517 | AU | 2444 | 13 | 67/166 |
| http://15.223.187.219:55865 | CA | 1041 | 13 | 72/164 |
| http://51.85.44.162:31819 | IL | 1793 | 13 | 63/102 |
| http://3.26.199.107:1234 | AU | 2224 | 12 | 57/163 |
| http://13.239.253.213:3128 | AU | 2152 | 12 | 71/215 |
| http://51.16.4.39:1461 | IL | 1499 | 12 | 64/234 |
| http://16.28.101.55:8480 | ZA | 1898 | 12 | 53/167 |
| http://43.202.114.177:7428 | KR | 2737 | 11 | 79/164 |
| http://78.14.19.3:3128 | MX | 1318 | 11 | 69/210 |
| http://13.215.184.250:3128 | SG | 1805 | 11 | 64/136 |
| http://16.174.124.173:425 | CA | 2052 | 10 | 64/218 |
| http://35.183.78.223:58093 | CA | 1233 | 10 | 63/148 |
| http://141.94.22.37:3128 | FR | 730 | 10 | 61/66 |
| http://203.86.122.227:3128 | HK | 2355 | 10 | 27/28 |
| http://43.207.113.167:7579 | JP | 6344 | 10 | 60/202 |
| http://20.98.234.24:8080 | US | 222 | 10 | 53/54 |
| http://43.198.78.37:9571 | HK | 7230 | 9 | 60/217 |
| http://15.152.38.117:48871 | JP | 1723 | 9 | 67/214 |
| http://52.195.147.51:3128 | JP | 1809 | 9 | 75/214 |
| socks5://5.255.109.35:1080 | NL | 4177 | 9 | 11/12 |
| http://3.26.199.107:9904 | AU | 2232 | 8 | 50/160 |
| http://16.26.208.68:18596 | AU | 3007 | 8 | 82/215 |
| http://16.51.5.77:16637 | AU | 3898 | 8 | 60/190 |
| http://16.51.53.116:8466 | AU | 2624 | 8 | 47/166 |
| http://18.230.23.72:25761 | BR | 1590 | 8 | 72/210 |
| http://18.230.23.72:26881 | BR | 2048 | 8 | 49/166 |
| http://18.157.159.247:13401 | DE | 2019 | 8 | 60/210 |
| http://43.207.113.167:4921 | JP | 6368 | 8 | 54/201 |
| http://52.195.147.51:5001 | JP | 1808 | 8 | 61/210 |
| http://43.202.114.177:31192 | KR | 2035 | 8 | 59/160 |
| http://78.12.136.220:443 | MX | 1273 | 8 | 52/172 |
| http://78.12.246.160:3128 | MX | 1177 | 8 | 44/166 |
| http://78.12.246.160:9906 | MX | 1072 | 8 | 55/166 |
| http://16.51.5.77:58605 | AU | 2205 | 7 | 68/214 |
| http://51.17.99.116:37158 | IL | 1647 | 7 | 51/136 |
| http://51.17.99.116:40013 | IL | 1814 | 7 | 57/138 |
| http://16.176.232.186:1222 | AU | 2351 | 6 | 61/166 |
| http://18.157.159.247:23949 | DE | 954 | 6 | 37/134 |
| http://108.137.124.195:8998 | ID | 2096 | 6 | 66/209 |
| http://40.192.70.191:11223 | IN | 3210 | 6 | 40/94 |
| http://40.192.70.191:4980 | IN | 2647 | 6 | 30/80 |
| http://78.14.19.3:3125 | MX | 1089 | 6 | 39/110 |
| http://16.26.208.68:1256 | AU | 2856 | 5 | 49/190 |
| http://16.176.232.186:6547 | AU | 2094 | 5 | 44/162 |
| http://35.183.78.223:6666 | CA | 1140 | 5 | 50/146 |
| http://102.244.78.61:8081 | CM | 1276 | 5 | 102/136 |
| http://102.244.78.61:8083 | CM | 1233 | 5 | 108/138 |
| http://102.244.78.61:8085 | CM | 1244 | 5 | 104/140 |
| http://102.244.78.61:8086 | CM | 1246 | 5 | 100/138 |
| http://103.133.26.72:8080 | ID | 3651 | 5 | 117/176 |
| http://103.133.26.73:3128 | ID | 1442 | 5 | 134/228 |
| http://103.133.26.119:8080 | ID | 1751 | 5 | 101/160 |
| http://13.209.65.136:18108 | KR | 2310 | 5 | 48/148 |
| http://45.136.253.145:3128 | TH | 1178 | 5 | 42/54 |
| socks5://101.36.104.239:10808 | JP | 6417 | 5 | 203/250 |
| http://3.26.98.202:34927 | AU | 3314 | 4 | 10/13 |
| http://3.96.141.200:8084 | CA | 918 | 4 | 27/76 |
| http://40.177.104.199:38213 | CA | 1513 | 4 | 51/172 |
| http://40.177.104.199:48086 | CA | 1332 | 4 | 68/217 |
| http://56.112.92.32:4904 | CA | 1545 | 4 | 52/160 |
| http://16.18.22.211:36560 | CH | 2702 | 4 | 71/200 |
| http://16.18.22.211:9090 | CH | 1186 | 4 | 73/210 |
| http://102.244.78.61:8084 | CM | 1253 | 4 | 101/138 |
| http://102.244.78.61:8088 | CM | 1258 | 4 | 103/138 |
| http://102.244.78.61:8089 | CM | 1262 | 4 | 102/138 |
| http://15.217.214.40:41371 | ES | 1857 | 4 | 65/214 |
| http://51.94.221.175:1857 | ES | 1091 | 4 | 62/191 |
| http://108.137.124.195:8123 | ID | 2172 | 4 | 42/167 |
| http://51.17.99.135:2024 | IL | 1200 | 4 | 63/167 |
| http://54.198.140.56:4562 | US | 784 | 4 | 48/149 |
| http://138.2.217.100:8888 | US | 7275 | 4 | 4/4 |
| http://13.245.161.189:51292 | ZA | 3640 | 4 | 63/210 |
| socks5://104.238.176.200:10808 | DE | 793 | 4 | 4/4 |
| socks5://180.148.4.168:1080 | VN | 3684 | 4 | 8/18 |
| http://3.26.98.202:40098 | AU | 4800 | 3 | 6/11 |
| http://3.96.141.200:15392 | CA | 1070 | 3 | 26/74 |
| http://16.174.124.173:4499 | CA | 3424 | 3 | 44/152 |
| http://56.112.92.32:11980 | CA | 1356 | 3 | 39/160 |
| http://63.180.203.233:1976 | DE | 873 | 3 | 45/162 |
| http://43.99.60.244:8089 | HK | 4039 | 3 | 103/200 |
| http://51.85.44.162:8089 | IL | 1944 | 3 | 52/100 |
| http://13.203.208.22:34396 | IN | 2096 | 3 | 5/8 |
| http://13.209.65.136:34155 | KR | 2361 | 3 | 33/117 |
| http://78.12.136.220:54515 | MX | 1182 | 3 | 40/160 |
| http://187.189.175.136:999 | MX | 2704 | 3 | 31/131 |
| http://18.144.86.139:26942 | US | 1155 | 3 | 38/158 |
| http://18.224.94.46:8084 | US | 1000 | 3 | 8/31 |
| http://34.220.80.147:1452 | US | 5299 | 3 | 5/39 |
| http://13.245.161.189:8095 | ZA | 2843 | 3 | 34/167 |
| http://13.245.183.150:8182 | ZA | 3214 | 3 | 76/218 |
| socks5://177.253.163.98:1080 | CO | 695 | 3 | 5/7 |
| socks5://131.222.244.3:9999 | TR | 5700 | 3 | 7/20 |
| http://103.138.145.130:8090 | BD | 3948 | 2 | 4/17 |
