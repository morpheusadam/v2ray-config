# Proxy status

Generated 2027-01-01T21:09:00Z by `harvest.py`.

- **1492** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3317** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25978** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 130/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2858 |
| socks5 | 453 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 952 |
| ?? | 276 |
| PH | 172 |
| MX | 147 |
| CO | 129 |
| TH | 113 |
| BR | 102 |
| TR | 101 |
| IN | 98 |
| BD | 91 |
| VE | 86 |
| US | 85 |
| RU | 60 |
| KE | 57 |
| PK | 51 |
| EC | 49 |
| DO | 48 |
| UA | 42 |
| PE | 41 |
| AR | 37 |
| CL | 33 |
| VN | 33 |
| ZA | 33 |
| EG | 27 |
| SY | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 62 | 62 | 8 | 2027-01-01 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2027-01-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 118 | 118 | 31 | 2027-01-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 55 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 327 | 327 | 42 | 2027-01-01 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 501 | 501 | 18 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 445 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 722 | 722 | 522 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 859 | 859 | 168 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 869 | 869 | 226 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1113 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2027-01-01 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1906 | 1906 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2202 | 2202 | 153 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2513 | 2506 | 666 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2634 | 2627 | 1720 | 2027-01-01 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 8026 | 8026 | 6264 | 2027-01-01 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14159 | 14152 | 1980 | 2027-01-01 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 1173 | 45 | 96/101 |
| http://43.212.249.212:3128 | TW | 1962 | 21 | 21/21 |
| socks5://57.128.231.218:1006 | PL | 2593 | 20 | 21/29 |
| socks5://57.128.231.218:1009 | PL | 7390 | 20 | 22/30 |
| http://52.74.26.202:8080 | SG | 911 | 19 | 19/19 |
| http://42.96.12.16:55555 | VN | 1642 | 19 | 19/19 |
| http://43.212.249.212:80 | TW | 1895 | 13 | 13/13 |
| http://154.59.56.74:999 | VE | 1666 | 12 | 173/248 |
| socks5://57.128.231.218:1007 | PL | 3800 | 11 | 19/29 |
| http://13.209.65.136:18108 | KR | 3831 | 10 | 79/183 |
| http://102.244.78.61:8081 | CM | 1507 | 9 | 129/171 |
| http://102.244.78.61:8082 | CM | 1546 | 9 | 133/174 |
| http://102.244.78.61:8089 | CM | 1513 | 9 | 129/173 |
| http://102.244.78.61:8090 | CM | 1549 | 9 | 131/177 |
| http://15.229.149.81:3128 | BR | 1993 | 8 | 150/195 |
| http://217.52.247.73:1981 | EG | 1380 | 8 | 12/26 |
| http://16.26.208.68:18596 | AU | 3540 | 7 | 111/250 |
| http://103.161.16.194:60099 | VN | 3558 | 7 | 18/20 |
| socks5://101.36.104.46:10808 | JP | 1114 | 6 | 233/285 |
| socks5://183.106.215.208:1080 | KR | 5860 | 6 | 65/171 |
| http://115.178.50.122:8080 | ID | 3933 | 5 | 31/135 |
| http://40.192.70.191:11223 | IN | 3061 | 5 | 70/129 |
| http://206.135.52.21:8080 | MX | 4651 | 5 | 21/49 |
| http://206.135.53.146:999 | MX | 509 | 5 | 38/152 |
| http://3.106.248.225:5984 | AU | 2109 | 4 | 10/13 |
| http://18.230.23.72:25761 | BR | 2254 | 4 | 102/245 |
| http://35.183.78.223:58093 | CA | 1201 | 4 | 92/183 |
| http://35.183.78.223:6666 | CA | 1946 | 4 | 76/181 |
| http://102.244.78.61:8080 | CM | 1539 | 4 | 131/174 |
| http://102.244.78.61:8083 | CM | 1506 | 4 | 134/173 |
| http://102.244.78.61:8084 | CM | 1519 | 4 | 125/173 |
| http://102.244.78.61:8085 | CM | 2194 | 4 | 133/175 |
| http://102.244.78.61:8086 | CM | 1533 | 4 | 125/173 |
| http://102.244.78.61:8087 | CM | 1527 | 4 | 129/175 |
| http://102.244.78.61:8088 | CM | 1525 | 4 | 129/173 |
| http://41.65.103.168:8080 | EG | 1475 | 4 | 53/115 |
| http://45.245.208.180:8080 | EG | 3588 | 4 | 107/158 |
| http://49.0.26.97:8080 | ID | 2803 | 4 | 11/32 |
| http://103.183.8.135:8080 | ID | 5312 | 4 | 58/273 |
| http://103.227.243.73:8080 | ID | 4621 | 4 | 30/159 |
| http://103.250.128.8:8082 | ID | 1269 | 4 | 41/146 |
| http://110.76.145.118:1111 | ID | 1161 | 4 | 32/138 |
| http://160.20.38.58:3125 | ID | 1414 | 4 | 42/131 |
| http://160.22.207.75:8082 | ID | 1238 | 4 | 4/4 |
| http://163.61.112.241:8080 | ID | 7296 | 4 | 53/263 |
| http://110.173.190.153:8080 | IN | 1466 | 4 | 4/4 |
| http://130.250.199.73:999 | MX | 5692 | 4 | 23/87 |
| http://27.49.232.48:8095 | PH | 3137 | 4 | 10/58 |
| http://120.28.192.201:8081 | PH | 1341 | 4 | 13/44 |
| http://18.224.94.46:18058 | US | 1436 | 4 | 57/131 |
| http://161.22.32.31:8080 | VE | 4410 | 4 | 85/163 |
| socks5://103.191.218.119:69 | ID | 2046 | 4 | 78/271 |
| socks5://103.17.215.9:20021 | KH | 5708 | 4 | 24/64 |
| socks5://212.1.106.239:1080 | UA | 1421 | 4 | 4/4 |
| socks5://168.253.92.93:10808 | ZA | 5833 | 4 | 35/110 |
| http://200.110.218.13:999 | AR | 5636 | 3 | 6/21 |
| http://103.192.158.115:46 | BD | 2857 | 3 | 3/3 |
| http://46.10.209.230:8080 | BG | 3246 | 3 | 4/9 |
| http://45.171.254.212:8080 | BR | 5417 | 3 | 5/15 |
| http://45.229.157.97:3128 | BR | 6740 | 3 | 5/7 |
| http://143.95.220.183:8888 | BR | 7298 | 3 | 3/3 |
| http://177.130.104.118:33333 | BR | 2448 | 3 | 12/31 |
| http://200.201.134.184:8787 | BR | 2243 | 3 | 25/139 |
| http://201.150.148.227:8080 | BR | 5997 | 3 | 32/157 |
| http://45.167.124.250:999 | CO | 6851 | 3 | 4/5 |
| http://181.225.73.104:999 | CO | 4063 | 3 | 4/18 |
| http://38.95.89.180:999 | DO | 4140 | 3 | 7/15 |
| http://41.33.203.115:1981 | EG | 1757 | 3 | 14/42 |
| http://62.193.108.141:1976 | EG | 1537 | 3 | 5/21 |
| http://185.202.165.1:53281 | ES | 3856 | 3 | 12/49 |
| http://15.232.45.244:3127 | ID | 2889 | 3 | 89/245 |
| http://45.198.32.137:8080 | ID | 7203 | 3 | 31/118 |
| http://101.255.209.249:3128 | ID | 4761 | 3 | 7/26 |
| http://103.19.59.186:8080 | ID | 3472 | 3 | 7/20 |
| http://103.86.116.13:8085 | ID | 1362 | 3 | 3/3 |
| http://103.144.54.35:8082 | ID | 2261 | 3 | 8/35 |
| http://103.149.239.75:8181 | ID | 3343 | 3 | 3/3 |
| http://103.156.16.119:8818 | ID | 1415 | 3 | 5/7 |
| http://103.166.90.86:8090 | ID | 7336 | 3 | 7/31 |
| http://103.195.65.199:8080 | ID | 7357 | 3 | 28/135 |
| http://103.234.35.147:3128 | ID | 7046 | 3 | 66/274 |
| http://114.5.97.150:8080 | ID | 4883 | 3 | 5/9 |
| http://117.18.20.102:8081 | ID | 1663 | 3 | 5/7 |
| http://154.18.255.112:1080 | ID | 4370 | 3 | 21/123 |
| http://157.15.67.180:7777 | ID | 6532 | 3 | 7/18 |
| http://160.22.134.73:1111 | ID | 2476 | 3 | 32/135 |
| http://160.22.207.180:8082 | ID | 4289 | 3 | 38/158 |
| http://160.25.196.31:8080 | ID | 3812 | 3 | 19/113 |
| http://163.52.239.17:7777 | ID | 2241 | 3 | 5/7 |
| http://192.42.85.22:8080 | ID | 4055 | 3 | 40/158 |
| http://202.73.27.109:8082 | ID | 1261 | 3 | 8/19 |
| http://210.79.141.157:8080 | ID | 4171 | 3 | 3/3 |
| http://43.207.113.167:7579 | JP | 6364 | 3 | 86/237 |
| http://52.195.147.51:3128 | JP | 3436 | 3 | 103/249 |
| http://116.80.45.139:6000 | JP | 1698 | 3 | 9/13 |
| http://116.80.49.78:6000 | JP | 1694 | 3 | 13/27 |
| http://116.80.49.152:6000 | JP | 3743 | 3 | 16/27 |
| http://116.80.49.185:6000 | JP | 2741 | 3 | 10/13 |
| http://102.0.16.14:8080 | KE | 4182 | 3 | 12/39 |
| http://13.209.65.136:34155 | KR | 2332 | 3 | 60/152 |
