# Proxy status

Generated 2026-12-23T23:50:42Z by `harvest.py`.

- **2332** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **4135** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25160** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 285/600 (48%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3201 |
| socks5 | 926 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 859 |
| ?? | 436 |
| US | 356 |
| MX | 182 |
| PH | 182 |
| CO | 168 |
| TH | 149 |
| BR | 131 |
| TR | 117 |
| IN | 114 |
| BD | 109 |
| VE | 96 |
| RU | 91 |
| UA | 66 |
| EC | 60 |
| VN | 54 |
| KE | 51 |
| DO | 47 |
| PE | 44 |
| PK | 43 |
| CL | 37 |
| ZA | 37 |
| CN | 36 |
| AR | 34 |
| JP | 31 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 93 | 93 | 13 | 2026-12-23 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-23 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 121 | 121 | 32 | 2026-12-23 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 388 | 388 | 28 | 2026-12-23 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 421 | 421 | 99 | 2026-12-23 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 517 | 517 | 106 | 2026-12-23 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 588 | 588 | 380 | 2026-12-23 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 446 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1117 | 2026-12-23 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1747 | 1747 | 306 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1754 | 1754 | 216 | 2026-12-23 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-23 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1845 | 1845 | 367 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1895 | 1888 | 686 | 2026-12-23 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1977 | 1970 | 1360 | 2026-12-23 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7652 | 7652 | 5948 | 2026-12-23 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13814 | 13807 | 1650 | 2026-12-23 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1653 | 51 | 134/178 |
| http://51.85.44.162:31819 | IL | 1876 | 31 | 81/120 |
| http://141.94.22.37:3128 | FR | 571 | 28 | 79/84 |
| http://78.12.246.160:9906 | MX | 1120 | 26 | 73/184 |
| http://51.85.44.162:8089 | IL | 1590 | 21 | 70/118 |
| http://176.111.37.5:39811 | HK | 756 | 13 | 248/268 |
| http://154.59.56.74:999 | VE | 5924 | 10 | 158/231 |
| http://20.235.56.94:8080 | IN | 1066 | 9 | 50/54 |
| http://103.133.26.50:8080 | ID | 1519 | 8 | 114/169 |
| http://103.133.26.73:3128 | ID | 1602 | 8 | 149/246 |
| http://45.136.253.145:3128 | TH | 1265 | 8 | 57/72 |
| http://154.59.56.76:999 | VE | 2230 | 8 | 160/228 |
| socks5://202.4.101.249:9090 | BD | 5727 | 8 | 33/86 |
| http://38.44.17.142:999 | DO | 4163 | 7 | 39/60 |
| http://103.130.61.60:8081 | ID | 2067 | 7 | 7/7 |
| http://195.158.8.123:3128 | UZ | 1629 | 7 | 173/266 |
| http://154.59.56.73:999 | VE | 2237 | 7 | 164/240 |
| http://38.188.247.12:999 | DO | 2354 | 6 | 45/111 |
| http://40.192.70.191:11223 | IN | 2469 | 6 | 57/112 |
| http://18.144.86.139:23407 | US | 1322 | 6 | 68/232 |
| http://54.198.140.56:4562 | US | 837 | 6 | 59/167 |
| socks5://102.223.123.27:1080 | KM | 2456 | 6 | 15/29 |
| http://16.174.124.173:425 | CA | 1569 | 5 | 81/236 |
| http://177.234.217.43:999 | EC | 4536 | 5 | 93/241 |
| http://41.196.16.233:1981 | EG | 1366 | 5 | 12/18 |
| http://85.137.245.60:8888 | HK | 3548 | 5 | 14/19 |
| http://78.14.19.3:3125 | MX | 1970 | 5 | 54/128 |
| http://78.14.19.3:3128 | MX | 2209 | 5 | 85/228 |
| http://43.216.197.62:26130 | MY | 2620 | 5 | 92/236 |
| http://180.180.156.70:80 | TH | 4563 | 5 | 39/125 |
| socks5://45.137.98.74:1080 | DE | 821 | 5 | 20/26 |
| socks5://101.36.104.46:10808 | JP | 1160 | 5 | 222/268 |
| socks5://148.230.244.96:1080 | MX | 7825 | 5 | 10/23 |
| socks5://183.81.76.239:1080 | VN | 3812 | 5 | 7/8 |
| http://16.26.208.68:18596 | AU | 2755 | 4 | 97/233 |
| http://103.76.46.131:8080 | BD | 2547 | 4 | 5/11 |
| http://187.94.16.59:39665 | BR | 3076 | 4 | 45/239 |
| http://40.177.104.199:38213 | CA | 1160 | 4 | 67/190 |
| http://40.177.104.199:48086 | CA | 1491 | 4 | 84/235 |
| http://102.244.78.61:8080 | CM | 1260 | 4 | 117/157 |
| http://102.244.78.61:8082 | CM | 1284 | 4 | 118/157 |
| http://102.244.78.61:8085 | CM | 1262 | 4 | 119/158 |
| http://102.244.78.61:8087 | CM | 1268 | 4 | 115/158 |
| http://102.244.78.61:8090 | CM | 1298 | 4 | 116/160 |
| http://114.244.211.247:8888 | CN | 3069 | 4 | 4/4 |
| http://114.252.207.231:8888 | CN | 6968 | 4 | 4/4 |
| http://131.221.42.249:4040 | CO | 7059 | 4 | 28/67 |
| http://38.156.238.24:999 | DO | 1431 | 4 | 47/233 |
| http://177.234.217.93:999 | EC | 3719 | 4 | 87/127 |
| http://181.79.170.57:999 | GT | 1627 | 4 | 4/4 |
| http://103.211.103.170:3128 | HK | 448 | 4 | 4/4 |
| http://103.30.193.21:8080 | ID | 4144 | 4 | 4/4 |
| http://103.151.22.66:8082 | ID | 1462 | 4 | 60/207 |
| http://103.158.210.92:8080 | ID | 5781 | 4 | 4/4 |
| http://103.176.97.221:8082 | ID | 1521 | 4 | 70/236 |
| http://103.250.128.8:8082 | ID | 4918 | 4 | 33/129 |
| http://160.191.63.29:8080 | ID | 2481 | 4 | 18/101 |
| http://160.191.173.53:8080 | ID | 7142 | 4 | 21/93 |
| http://165.99.150.24:8080 | ID | 7227 | 4 | 4/4 |
| http://182.253.109.24:8080 | ID | 3058 | 4 | 4/4 |
| http://40.192.70.191:4980 | IN | 2535 | 4 | 45/98 |
| http://65.20.230.118:9090 | IQ | 1254 | 4 | 31/133 |
| http://15.152.38.117:48871 | JP | 3026 | 4 | 82/232 |
| http://13.209.65.136:34155 | KR | 2154 | 4 | 48/135 |
| http://202.21.101.37:8088 | MN | 7738 | 4 | 27/132 |
| http://206.135.52.21:8080 | MX | 7640 | 4 | 11/32 |
| http://43.216.197.62:24344 | MY | 2008 | 4 | 49/130 |
| http://119.93.238.244:5050 | PH | 7392 | 4 | 17/62 |
| http://124.6.168.26:8282 | PH | 1572 | 4 | 24/97 |
| http://109.224.242.115:8080 | TR | 2720 | 4 | 11/39 |
| http://43.212.249.212:3128 | TW | 2007 | 4 | 4/4 |
| http://134.249.86.47:8080 | UA | 3827 | 4 | 24/132 |
| http://3.231.160.150:41552 | US | 771 | 4 | 31/99 |
| http://153.72.71.65:8080 | US | 994 | 4 | 4/4 |
| http://153.72.71.133:8080 | US | 1172 | 4 | 4/4 |
| http://153.72.71.191:8080 | US | 896 | 4 | 4/4 |
| http://153.72.224.64:8080 | US | 1263 | 4 | 4/4 |
| http://153.72.224.80:8080 | US | 711 | 4 | 4/4 |
| http://153.72.224.112:8080 | US | 585 | 4 | 4/4 |
| http://153.72.224.120:8080 | US | 494 | 4 | 4/4 |
| http://153.72.224.168:8080 | US | 397 | 4 | 4/4 |
| http://153.72.224.192:8080 | US | 1029 | 4 | 4/4 |
| http://153.72.224.224:8080 | US | 1091 | 4 | 4/4 |
| socks5://115.127.69.169:12332 | BD | 3068 | 4 | 26/60 |
| socks5://175.29.184.187:1080 | BD | 6039 | 4 | 6/13 |
| socks5://103.62.95.44:1080 | IN | 5681 | 4 | 4/4 |
| socks5://62.162.71.220:1080 | MK | 5190 | 4 | 6/13 |
| socks5://178.183.91.132:1080 | PL | 5057 | 4 | 7/10 |
| socks5://213.6.193.90:1080 | PS | 1093 | 4 | 8/27 |
| socks5://114.34.205.21:1080 | TW | 1346 | 4 | 4/4 |
| socks5://46.175.184.20:1080 | UA | 3083 | 4 | 7/13 |
| socks5://8.40.19.133:1080 | US | 297 | 4 | 28/106 |
| socks5://43.135.145.201:10808 | US | 544 | 4 | 7/33 |
| socks5://198.46.249.70:1080 | US | 2192 | 4 | 8/38 |
| http://45.232.0.2:8080 | AR | 1047 | 3 | 5/7 |
| http://3.26.199.107:1234 | AU | 3518 | 3 | 74/181 |
| http://13.239.253.213:3128 | AU | 2706 | 3 | 88/233 |
| http://103.161.151.157:8080 | BD | 4686 | 3 | 7/18 |
| http://213.169.33.10:8001 | BG | 7150 | 3 | 22/137 |
| http://15.229.149.81:1080 | BR | 1943 | 3 | 114/170 |
