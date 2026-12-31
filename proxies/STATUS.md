# Proxy status

Generated 2026-12-31T20:50:41Z by `harvest.py`.

- **1098** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2491** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25710** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 109/600 (18%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2093 |
| socks5 | 393 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 711 |
| ?? | 145 |
| PH | 122 |
| MX | 112 |
| CO | 97 |
| TR | 82 |
| IN | 78 |
| BR | 76 |
| TH | 74 |
| BD | 66 |
| US | 63 |
| VE | 62 |
| RU | 58 |
| EC | 45 |
| UA | 44 |
| PK | 36 |
| KE | 31 |
| DO | 28 |
| PE | 28 |
| VN | 27 |
| AR | 26 |
| CL | 26 |
| CN | 21 |
| IR | 21 |
| EG | 20 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 18 | 18 | 5 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-31 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 43 | 2026-12-31 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 73 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 255 | 255 | 26 | 2026-12-31 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 425 | 425 | 251 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 450 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 681 | 681 | 1 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 935 | 935 | 188 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1068 | 1068 | 404 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1104 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-31 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1935 | 1935 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2158 | 2158 | 151 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2395 | 2388 | 1721 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2455 | 2448 | 640 | 2026-12-31 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 8008 | 8008 | 6252 | 2026-12-31 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14630 | 14623 | 1787 | 2026-12-31 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 1119 | 43 | 94/99 |
| http://43.212.249.212:3128 | TW | 2272 | 19 | 19/19 |
| socks5://57.128.231.218:1006 | PL | 3048 | 18 | 19/27 |
| socks5://57.128.231.218:1009 | PL | 2003 | 18 | 20/28 |
| http://52.74.26.202:8080 | SG | 859 | 17 | 17/17 |
| http://42.96.12.16:55555 | VN | 1380 | 17 | 17/17 |
| http://43.216.197.62:26130 | MY | 2188 | 14 | 106/251 |
| http://56.228.13.15:443 | SE | 1297 | 11 | 89/197 |
| http://43.212.249.212:80 | TW | 2024 | 11 | 11/11 |
| http://154.59.56.74:999 | VE | 4043 | 10 | 171/246 |
| socks5://57.128.231.218:1007 | PL | 2750 | 9 | 17/27 |
| http://13.209.65.136:18108 | KR | 3270 | 8 | 77/181 |
| http://102.244.78.61:8081 | CM | 1529 | 7 | 127/169 |
| http://102.244.78.61:8082 | CM | 1521 | 7 | 131/172 |
| http://102.244.78.61:8089 | CM | 1533 | 7 | 127/171 |
| http://102.244.78.61:8090 | CM | 1577 | 7 | 129/175 |
| http://190.12.150.244:999 | EC | 1494 | 7 | 212/279 |
| http://15.229.149.81:3128 | BR | 1871 | 6 | 148/193 |
| http://217.52.247.73:1981 | EG | 5437 | 6 | 10/24 |
| http://103.165.41.114:3128 | ID | 3836 | 6 | 32/62 |
| http://16.26.208.68:18596 | AU | 2302 | 5 | 109/248 |
| http://41.33.44.155:1976 | EG | 1481 | 5 | 8/11 |
| http://103.129.92.138:8082 | ID | 3127 | 5 | 35/116 |
| http://201.4.68.252:8080 | TR | 6376 | 5 | 20/69 |
| http://44.200.234.67:17046 | US | 4561 | 5 | 78/243 |
| http://103.161.16.194:60099 | VN | 2673 | 5 | 16/18 |
| socks5://57.128.231.218:1005 | PL | 2893 | 5 | 19/29 |
| http://45.186.6.104:3128 | EC | 984 | 4 | 242/261 |
| http://103.133.26.50:8080 | ID | 1171 | 4 | 125/184 |
| http://103.133.26.72:8080 | ID | 2246 | 4 | 142/209 |
| http://103.133.26.73:3128 | ID | 1201 | 4 | 160/261 |
| http://103.133.26.119:8080 | ID | 1544 | 4 | 124/193 |
| http://103.176.96.228:8082 | ID | 4243 | 4 | 37/121 |
| http://206.135.62.8:999 | MX | 5241 | 4 | 35/147 |
| http://45.136.253.145:3128 | TH | 978 | 4 | 68/87 |
| http://61.216.156.222:60808 | TW | 3467 | 4 | 29/146 |
| http://190.94.245.234:8080 | VE | 4448 | 4 | 5/6 |
| socks5://101.36.104.46:10808 | JP | 823 | 4 | 231/283 |
| socks5://101.36.104.239:10808 | JP | 1693 | 4 | 224/283 |
| socks5://183.106.215.208:1080 | KR | 1372 | 4 | 63/169 |
| socks5://129.222.104.137:1080 | NE | 2197 | 4 | 13/30 |
| socks5://213.27.29.153:51000 | RU | 6691 | 4 | 19/72 |
| http://201.190.178.191:8080 | AR | 4644 | 3 | 69/216 |
| http://103.146.54.25:8080 | BD | 1494 | 3 | 28/109 |
| http://201.149.100.32:8085 | BR | 7220 | 3 | 3/3 |
| http://36.50.92.164:8080 | ID | 2921 | 3 | 30/123 |
| http://103.54.171.46:8080 | ID | 4697 | 3 | 45/164 |
| http://103.76.91.108:8080 | ID | 7514 | 3 | 16/41 |
| http://103.78.83.29:8083 | ID | 1086 | 3 | 3/3 |
| http://103.153.149.59:8034 | ID | 2584 | 3 | 43/196 |
| http://103.156.16.227:8080 | ID | 7702 | 3 | 29/157 |
| http://103.176.94.178:8080 | ID | 3022 | 3 | 50/136 |
| http://115.178.50.122:8080 | ID | 3403 | 3 | 29/133 |
| http://163.227.146.38:8080 | ID | 3161 | 3 | 84/283 |
| http://40.192.70.191:11223 | IN | 2026 | 3 | 68/127 |
| http://103.48.68.110:82 | IN | 5651 | 3 | 4/5 |
| http://187.245.214.245:999 | MX | 5812 | 3 | 29/43 |
| http://206.135.47.108:999 | MX | 2819 | 3 | 72/151 |
| http://206.135.52.21:8080 | MX | 6850 | 3 | 19/47 |
| http://206.135.53.146:999 | MX | 7248 | 3 | 36/150 |
| http://193.43.140.146:8080 | SY | 6322 | 3 | 4/10 |
| http://154.59.56.72:999 | VE | 3385 | 3 | 175/242 |
| http://154.59.56.76:999 | VE | 2310 | 3 | 168/243 |
| http://154.59.56.79:999 | VE | 2593 | 3 | 3/3 |
| socks5://103.189.63.149:53053 | ID | 4515 | 3 | 44/225 |
| socks5://47.247.129.238:1080 | IN | 7127 | 3 | 8/18 |
| socks5://103.86.187.126:1080 | PH | 6428 | 3 | 6/13 |
| socks5://38.10.71.218:1080 | TR | 6696 | 3 | 17/88 |
| socks5://212.111.195.115:1080 | UA | 5139 | 3 | 16/45 |
| socks5://71.44.207.66:1080 | US | 5009 | 3 | 32/123 |
| http://203.171.115.116:8080 | AF | 5909 | 2 | 23/116 |
| http://168.196.115.217:65000 | AR | 5572 | 2 | 24/123 |
| http://181.209.110.27:999 | AR | 5004 | 2 | 40/192 |
| http://200.114.81.219:8080 | AR | 6748 | 2 | 37/149 |
| http://3.26.199.107:1234 | AU | 2230 | 2 | 86/196 |
| http://3.26.199.107:9904 | AU | 2074 | 2 | 74/193 |
| http://3.106.248.225:5984 | AU | 1964 | 2 | 8/11 |
| http://13.239.253.213:3128 | AU | 3003 | 2 | 101/248 |
| http://16.51.53.116:23517 | AU | 2132 | 2 | 93/199 |
| http://103.129.214.52:8080 | BD | 4968 | 2 | 6/22 |
| http://113.212.111.132:8080 | BD | 7914 | 2 | 10/31 |
| http://88.87.6.135:3030 | BG | 3764 | 2 | 38/189 |
| http://18.230.23.72:25761 | BR | 3073 | 2 | 100/243 |
| http://18.230.23.72:26881 | BR | 2309 | 2 | 71/199 |
| http://15.223.187.219:35507 | CA | 4887 | 2 | 70/196 |
| http://15.223.187.219:55865 | CA | 4357 | 2 | 100/197 |
| http://35.183.78.223:58093 | CA | 1315 | 2 | 90/181 |
| http://35.183.78.223:6666 | CA | 1478 | 2 | 74/179 |
| http://102.244.78.61:8080 | CM | 1539 | 2 | 129/172 |
| http://102.244.78.61:8083 | CM | 1532 | 2 | 132/171 |
| http://102.244.78.61:8084 | CM | 1539 | 2 | 123/171 |
| http://102.244.78.61:8085 | CM | 1576 | 2 | 131/173 |
| http://102.244.78.61:8086 | CM | 1537 | 2 | 123/171 |
| http://102.244.78.61:8087 | CM | 1550 | 2 | 127/173 |
| http://102.244.78.61:8088 | CM | 1510 | 2 | 127/171 |
| http://38.19.43.106:999 | CO | 7230 | 2 | 16/95 |
| http://45.167.126.42:999 | CO | 6593 | 2 | 11/70 |
| http://181.78.175.66:999 | CO | 3619 | 2 | 55/273 |
| http://190.2.213.169:999 | CO | 2657 | 2 | 30/205 |
| http://190.85.43.6:8080 | CO | 5517 | 2 | 8/26 |
