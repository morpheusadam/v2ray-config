# Proxy status

Generated 2026-12-27T21:53:53Z by `harvest.py`.

- **1174** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3034** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25197** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 114/600 (19%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2603 |
| socks5 | 426 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 743 |
| ?? | 584 |
| PH | 132 |
| CO | 122 |
| MX | 113 |
| BR | 83 |
| TH | 81 |
| BD | 77 |
| IN | 72 |
| VE | 71 |
| US | 70 |
| TR | 66 |
| RU | 55 |
| EC | 46 |
| UA | 44 |
| PK | 37 |
| KE | 35 |
| PE | 33 |
| VN | 28 |
| AR | 27 |
| DO | 26 |
| ZA | 24 |
| CN | 23 |
| IR | 22 |
| LY | 20 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 2 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 85 | 85 | 8 | 2026-12-27 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-27 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 145 | 145 | 42 | 2026-12-27 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 64 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 190 | 190 | 27 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 316 | 316 | 1 | 2026-12-27 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 448 | 448 | 304 | 2026-12-27 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-27 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-27 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 694 | 694 | 253 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1162 | 1162 | 155 | 2026-12-27 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1257 | 1257 | 188 | 2026-12-27 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1261 | 1261 | 80 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1441 | 1434 | 656 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1112 | 2026-12-27 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1695 | 1688 | 1032 | 2026-12-27 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-27 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7827 | 7827 | 6112 | 2026-12-27 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13924 | 13917 | 1689 | 2026-12-27 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2229 | 59 | 142/186 |
| http://141.94.22.37:3128 | FR | 1363 | 36 | 87/92 |
| http://176.111.37.5:39811 | HK | 1251 | 21 | 256/276 |
| http://78.14.19.3:3128 | MX | 3415 | 13 | 93/236 |
| http://43.212.249.212:3128 | TW | 1743 | 12 | 12/12 |
| http://103.161.16.194:60099 | VN | 4797 | 11 | 11/11 |
| socks5://57.128.231.218:1005 | PL | 1467 | 11 | 13/22 |
| socks5://57.128.231.218:1006 | PL | 5389 | 11 | 12/20 |
| socks5://57.128.231.218:1008 | PL | 1750 | 11 | 12/20 |
| socks5://57.128.231.218:1009 | PL | 1427 | 11 | 13/21 |
| http://42.96.12.16:55555 | ?? | 1829 | 10 | 10/10 |
| http://52.74.26.202:8080 | ?? | 915 | 10 | 10/10 |
| http://52.195.147.51:3128 | JP | 3659 | 9 | 95/240 |
| http://43.202.114.177:7428 | KR | 5968 | 9 | 100/190 |
| http://194.224.186.253:8000 | ?? | 1360 | 9 | 9/9 |
| http://35.43.246.3:28152 | ES | 1254 | 7 | 35/91 |
| http://43.216.197.62:26130 | MY | 4189 | 7 | 99/244 |
| socks5://171.253.94.71:1040 | ?? | 3310 | 7 | 7/7 |
| http://190.188.131.87:8080 | AR | 6258 | 6 | 58/190 |
| http://35.183.78.223:58093 | CA | 1251 | 6 | 85/174 |
| http://197.164.101.13:1976 | EG | 1641 | 6 | 11/13 |
| http://15.232.45.244:3127 | ID | 5006 | 6 | 81/236 |
| http://38.158.83.193:999 | PE | 6025 | 6 | 45/140 |
| http://18.144.86.139:23407 | US | 1896 | 6 | 74/240 |
| http://27.75.193.247:3128 | ?? | 4074 | 6 | 6/6 |
| http://43.213.46.8:1080 | ?? | 1786 | 6 | 6/6 |
| http://43.213.46.8:3128 | ?? | 1875 | 6 | 6/6 |
| http://43.213.72.152:3128 | ?? | 1921 | 6 | 6/6 |
| http://43.213.79.120:3128 | ?? | 2672 | 6 | 6/6 |
| http://161.246.52.57:3128 | ?? | 2600 | 6 | 6/6 |
| http://3.26.199.107:1234 | AU | 2618 | 5 | 80/189 |
| http://3.26.199.107:9904 | AU | 2327 | 5 | 70/186 |
| http://38.211.76.65:999 | CO | 3864 | 5 | 44/197 |
| http://157.66.16.38:8070 | ?? | 3458 | 5 | 5/5 |
| http://181.78.95.217:999 | ?? | 1725 | 5 | 8/10 |
| http://103.132.187.30:8080 | BD | 3577 | 4 | 9/14 |
| http://177.66.42.70:999 | BR | 5557 | 4 | 12/58 |
| http://38.211.68.70:999 | CO | 4234 | 4 | 37/186 |
| http://131.221.42.249:4040 | CO | 4317 | 4 | 35/75 |
| http://43.252.107.151:8080 | ID | 4399 | 4 | 7/13 |
| http://103.87.85.198:80 | ID | 4969 | 4 | 11/24 |
| http://103.97.141.137:8082 | ID | 5845 | 4 | 30/71 |
| http://103.130.61.61:8081 | ID | 1568 | 4 | 220/276 |
| http://160.22.45.114:8080 | ID | 7310 | 4 | 86/135 |
| http://78.12.136.220:54515 | MX | 7251 | 4 | 57/186 |
| http://177.244.28.18:999 | MX | 3605 | 4 | 7/11 |
| http://124.107.121.65:8082 | PH | 1840 | 4 | 8/26 |
| http://192.203.0.198:999 | PR | 4643 | 4 | 47/172 |
| http://56.228.13.15:443 | SE | 1125 | 4 | 82/190 |
| http://56.228.13.15:56343 | SE | 1093 | 4 | 63/174 |
| http://89.43.135.182:8085 | SY | 6926 | 4 | 19/94 |
| http://43.212.249.212:80 | TW | 2215 | 4 | 4/4 |
| http://3.21.247.154:59330 | US | 1747 | 4 | 58/232 |
| http://204.186.254.106:8080 | US | 4375 | 4 | 8/16 |
| http://161.22.32.31:8080 | VE | 7350 | 4 | 79/154 |
| http://103.82.20.76:8080 | VN | 1191 | 4 | 78/274 |
| http://13.245.183.150:8182 | ZA | 4733 | 4 | 99/244 |
| http://3.106.248.225:5984 | ?? | 2286 | 4 | 4/4 |
| http://85.192.24.212:80 | ?? | 913 | 4 | 4/4 |
| http://103.68.215.119:8080 | ?? | 2491 | 4 | 5/6 |
| http://107.189.11.28:8443 | ?? | 858 | 4 | 4/4 |
| http://116.80.43.197:6000 | ?? | 2738 | 4 | 4/4 |
| http://116.80.49.185:6000 | ?? | 3704 | 4 | 4/4 |
| http://163.61.245.179:8080 | ?? | 2677 | 4 | 5/7 |
| http://181.209.109.171:3128 | ?? | 5744 | 4 | 4/4 |
| http://186.180.66.138:8080 | ?? | 4899 | 4 | 6/7 |
| socks5://163.53.204.178:9813 | IN | 3178 | 4 | 54/275 |
| http://138.121.91.70:999 | AR | 2558 | 3 | 6/12 |
| http://13.239.253.213:3128 | AU | 3836 | 3 | 95/241 |
| http://103.81.104.201:3128 | BD | 7660 | 3 | 15/49 |
| http://103.187.136.9:3838 | BD | 5751 | 3 | 6/10 |
| http://128.201.29.12:8666 | BR | 7710 | 3 | 14/72 |
| http://114.246.196.42:8888 | CN | 1649 | 3 | 5/12 |
| http://190.60.60.37:8080 | CO | 1658 | 3 | 32/148 |
| http://45.224.23.237:999 | EC | 1999 | 3 | 8/11 |
| http://177.234.217.44:999 | EC | 3444 | 3 | 78/176 |
| http://177.234.217.83:999 | EC | 4321 | 3 | 65/123 |
| http://181.188.203.40:999 | EC | 4158 | 3 | 83/173 |
| http://41.33.203.115:1981 | EG | 6604 | 3 | 10/33 |
| http://84.36.141.180:1976 | EG | 6591 | 3 | 83/262 |
| http://197.164.101.10:1981 | EG | 4217 | 3 | 38/103 |
| http://217.52.247.73:1976 | EG | 1343 | 3 | 4/17 |
| http://217.52.247.73:1981 | EG | 1338 | 3 | 4/17 |
| http://35.43.246.3:31071 | ES | 3303 | 3 | 25/90 |
| http://161.97.88.191:3128 | FR | 2264 | 3 | 14/61 |
| http://101.255.211.46:8181 | ID | 6217 | 3 | 5/15 |
| http://103.30.193.21:8080 | ID | 6845 | 3 | 8/12 |
| http://103.78.113.28:8080 | ID | 2953 | 3 | 21/97 |
| http://103.169.132.70:8080 | ID | 2044 | 3 | 19/99 |
| http://103.176.97.195:8082 | ID | 3384 | 3 | 19/104 |
| http://103.188.169.95:8080 | ID | 5804 | 3 | 47/243 |
| http://103.188.173.99:8080 | ID | 2842 | 3 | 23/104 |
| http://144.79.95.211:8080 | ID | 3487 | 3 | 6/14 |
| http://163.61.112.246:8080 | ID | 6366 | 3 | 21/109 |
| http://203.175.103.45:3125 | ID | 6888 | 3 | 7/32 |
| http://51.85.44.162:31819 | IL | 6085 | 3 | 87/128 |
| http://51.85.44.162:8089 | IL | 5692 | 3 | 76/126 |
| http://206.135.47.106:999 | MX | 2604 | 3 | 49/129 |
| http://180.191.121.96:5050 | PH | 1106 | 3 | 22/97 |
| http://180.191.233.16:8085 | PH | 7497 | 3 | 40/226 |
