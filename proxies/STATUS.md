# Proxy status

Generated 2026-12-21T21:38:22Z by `harvest.py`.

- **1306** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3090** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24193** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 146/600 (24%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2487 |
| socks5 | 596 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 826 |
| US | 235 |
| CO | 154 |
| MX | 146 |
| PH | 145 |
| TH | 101 |
| BR | 89 |
| VE | 89 |
| BD | 85 |
| TR | 81 |
| IN | 71 |
| RU | 65 |
| PK | 64 |
| UA | 53 |
| EC | 51 |
| KE | 45 |
| PE | 39 |
| DO | 38 |
| VN | 36 |
| AR | 34 |
| ZA | 29 |
| CA | 26 |
| CL | 26 |
| IR | 26 |
| HK | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 2 | 2026-12-21 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-21 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 58 | 58 | 8 | 2026-12-21 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 59 | 59 | 14 | 2026-12-21 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-21 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 52 | 2026-12-21 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 159 | 159 | 23 | 2026-12-21 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-21 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-21 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 259 | 259 | 72 | 2026-12-21 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 330 | 330 | 72 | 2026-12-21 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-21 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-21 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 517 | 517 | 349 | 2026-12-21 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-21 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-21 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 445 | 2026-12-21 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1071 | 1071 | 256 | 2026-12-21 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1120 | 2026-12-21 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1747 | 1747 | 0 | 2026-12-21 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1773 | 1773 | 170 | 2026-12-21 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1589 | 2026-12-21 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1995 | 1995 | 629 | 2026-12-21 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2088 | 2088 | 1543 | 2026-12-21 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7524 | 7524 | 5810 | 2026-12-21 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13097 | 13097 | 1965 | 2026-12-21 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2973 | 46 | 129/173 |
| http://15.223.187.219:55865 | CA | 1023 | 26 | 85/177 |
| http://51.85.44.162:31819 | IL | 2870 | 26 | 76/115 |
| http://3.26.199.107:1234 | AU | 2273 | 25 | 70/176 |
| http://13.239.253.213:3128 | AU | 2361 | 25 | 84/228 |
| http://141.94.22.37:3128 | FR | 553 | 23 | 74/79 |
| http://203.86.122.227:3128 | HK | 1231 | 23 | 40/41 |
| http://20.98.234.24:8080 | US | 190 | 23 | 66/67 |
| http://18.230.23.72:25761 | BR | 2545 | 21 | 85/223 |
| http://78.12.246.160:3128 | MX | 1810 | 21 | 57/179 |
| http://78.12.246.160:9906 | MX | 1470 | 21 | 68/179 |
| http://51.85.44.162:8089 | IL | 2500 | 16 | 65/113 |
| http://56.112.93.245:32650 | CA | 5049 | 10 | 56/162 |
| http://3.26.199.107:9904 | AU | 2555 | 9 | 62/173 |
| http://15.232.45.244:3127 | ID | 3083 | 9 | 72/223 |
| http://160.22.45.114:8080 | ID | 6091 | 9 | 78/122 |
| http://176.111.37.5:39811 | HK | 3876 | 8 | 243/263 |
| http://49.156.44.115:8080 | KH | 2792 | 7 | 10/21 |
| http://181.188.203.40:999 | EC | 2284 | 6 | 76/160 |
| http://18.222.28.236:1256 | US | 908 | 6 | 60/135 |
| http://18.222.28.236:46232 | US | 948 | 6 | 51/134 |
| http://177.11.151.185:12323 | BR | 6172 | 5 | 38/134 |
| http://41.196.16.233:1976 | EG | 1054 | 5 | 11/13 |
| http://18.170.45.5:34702 | GB | 2300 | 5 | 47/185 |
| http://206.42.117.129:8080 | PK | 4556 | 5 | 8/22 |
| http://18.217.248.118:8000 | US | 988 | 5 | 38/102 |
| http://154.59.56.74:999 | VE | 5445 | 5 | 153/226 |
| http://16.51.5.77:58605 | AU | 3897 | 4 | 80/227 |
| http://35.183.78.223:58093 | CA | 1103 | 4 | 75/161 |
| http://47.110.226.74:19991 | CN | 3569 | 4 | 105/261 |
| http://177.234.217.89:999 | EC | 5018 | 4 | 47/88 |
| http://15.217.214.40:41371 | ES | 7906 | 4 | 76/227 |
| http://185.219.128.140:8888 | GB | 1287 | 4 | 12/24 |
| http://43.198.78.37:9571 | HK | 3261 | 4 | 72/230 |
| http://15.232.45.244:38353 | ID | 2204 | 4 | 59/218 |
| http://103.76.151.52:8181 | ID | 3486 | 4 | 6/22 |
| http://108.137.124.195:8998 | ID | 5696 | 4 | 78/222 |
| http://163.52.215.250:8080 | ID | 5099 | 4 | 7/10 |
| http://20.235.56.94:8080 | IN | 1170 | 4 | 45/49 |
| http://15.152.38.117:48871 | JP | 7179 | 4 | 78/227 |
| http://41.139.201.211:8080 | KE | 5753 | 4 | 5/17 |
| http://43.202.114.177:31192 | KR | 2392 | 4 | 71/173 |
| http://43.202.114.177:7428 | KR | 2459 | 4 | 90/177 |
| http://78.12.136.220:443 | MX | 7615 | 4 | 64/185 |
| http://154.59.56.78:999 | VE | 2108 | 4 | 150/219 |
| socks5://200.115.70.140:1080 | BR | 3342 | 4 | 4/4 |
| socks5://212.112.115.242:1080 | KG | 3749 | 4 | 11/29 |
| http://168.196.115.217:65000 | AR | 5635 | 3 | 20/103 |
| http://16.26.208.68:1256 | AU | 2534 | 3 | 58/203 |
| http://3.96.141.200:8084 | CA | 5765 | 3 | 35/89 |
| http://186.194.161.201:999 | CO | 2555 | 3 | 22/119 |
| http://45.186.6.104:3128 | EC | 623 | 3 | 228/241 |
| http://45.240.232.61:8080 | EG | 2793 | 3 | 108/243 |
| http://213.131.85.28:1981 | EG | 987 | 3 | 31/76 |
| http://18.175.170.244:23666 | GB | 7504 | 3 | 64/175 |
| http://36.89.90.97:3128 | ID | 2602 | 3 | 28/125 |
| http://45.198.20.246:8080 | ID | 2438 | 3 | 39/125 |
| http://103.76.108.63:8080 | ID | 6364 | 3 | 7/39 |
| http://103.133.26.50:8080 | ID | 1414 | 3 | 109/164 |
| http://103.133.26.72:8080 | ID | 2521 | 3 | 127/189 |
| http://103.133.26.73:3128 | ID | 1460 | 3 | 144/241 |
| http://103.160.184.230:8080 | ID | 6257 | 3 | 25/129 |
| http://103.166.33.88:8088 | ID | 6526 | 3 | 27/134 |
| http://103.183.8.183:8080 | ID | 5285 | 3 | 31/124 |
| http://103.208.103.30:8080 | ID | 5008 | 3 | 32/118 |
| http://121.101.129.131:8080 | ID | 5555 | 3 | 34/129 |
| http://157.20.128.119:8080 | ID | 7530 | 3 | 20/88 |
| http://165.99.100.31:8080 | ID | 7748 | 3 | 28/103 |
| http://165.101.43.241:8080 | ID | 6505 | 3 | 6/29 |
| http://203.201.190.36:8080 | ID | 6889 | 3 | 30/120 |
| http://51.16.4.39:1461 | IL | 6554 | 3 | 75/247 |
| http://103.48.68.126:83 | IN | 5221 | 3 | 23/109 |
| http://103.230.150.58:8080 | IN | 6789 | 3 | 29/138 |
| http://102.210.40.125:8080 | KE | 6925 | 3 | 20/81 |
| http://110.74.195.34:25 | KH | 4510 | 3 | 86/256 |
| http://38.7.20.200:999 | MX | 1496 | 3 | 30/118 |
| http://45.168.239.59:999 | MX | 1620 | 3 | 16/73 |
| http://45.174.243.96:999 | MX | 4550 | 3 | 70/211 |
| http://177.242.147.118:999 | MX | 7943 | 3 | 13/58 |
| http://187.172.122.19:999 | MX | 2259 | 3 | 3/3 |
| http://109.172.80.158:443 | NL | 5439 | 3 | 6/14 |
| http://38.43.111.74:3128 | PE | 4010 | 3 | 4/6 |
| http://203.6.208.185:8080 | PK | 2323 | 3 | 6/11 |
| http://192.203.0.142:999 | PR | 5700 | 3 | 49/191 |
| http://45.177.16.137:999 | PY | 6244 | 3 | 48/195 |
| http://170.245.132.82:9000 | PY | 7500 | 3 | 3/3 |
| http://1.10.248.240:80 | TH | 1728 | 3 | 25/102 |
| http://1.20.101.30:80 | TH | 6337 | 3 | 35/126 |
| http://45.136.253.145:3128 | TH | 1200 | 3 | 52/67 |
| http://176.88.168.113:8080 | TR | 5991 | 3 | 5/23 |
| http://201.7.31.168:8080 | TR | 4792 | 3 | 18/93 |
| http://24.72.215.236:8246 | US | 5395 | 3 | 56/232 |
| http://138.2.217.100:8888 | US | 2133 | 3 | 13/17 |
| http://160.19.41.43:80 | US | 1664 | 3 | 37/136 |
| http://38.183.212.8:999 | VE | 2242 | 3 | 42/123 |
| http://154.59.56.76:999 | VE | 1343 | 3 | 155/223 |
| http://161.22.33.25:999 | VE | 2996 | 3 | 4/19 |
| http://161.22.33.94:999 | VE | 3735 | 3 | 5/17 |
| http://161.22.33.109:999 | VE | 3365 | 3 | 36/148 |
| http://113.176.46.96:8080 | VN | 4141 | 3 | 4/6 |
