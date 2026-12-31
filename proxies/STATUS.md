# Proxy status

Generated 2026-12-31T23:10:04Z by `harvest.py`.

- **1881** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3088** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25919** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 155/600 (26%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2635 |
| socks5 | 445 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 926 |
| PH | 162 |
| MX | 149 |
| CO | 128 |
| TH | 114 |
| IN | 100 |
| BR | 98 |
| US | 95 |
| TR | 90 |
| VE | 80 |
| BD | 79 |
| RU | 67 |
| ?? | 64 |
| UA | 53 |
| KE | 51 |
| PK | 49 |
| EC | 48 |
| DO | 45 |
| AR | 37 |
| PE | 36 |
| VN | 35 |
| CL | 34 |
| ZA | 34 |
| EG | 28 |
| CN | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 56 | 56 | 9 | 2026-12-31 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-31 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 130 | 130 | 34 | 2026-12-31 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 62 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 274 | 274 | 26 | 2026-12-31 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 471 | 471 | 298 | 2026-12-31 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-31 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 757 | 757 | 3 | 2026-12-31 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1084 | 1084 | 383 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1109 | 2026-12-31 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1646 | 1646 | 298 | 2026-12-31 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-31 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1922 | 1922 | 199 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2158 | 2158 | 151 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2395 | 2388 | 1714 | 2026-12-31 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2455 | 2448 | 640 | 2026-12-31 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 8008 | 8008 | 6255 | 2026-12-31 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14630 | 14623 | 1716 | 2026-12-31 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 821 | 44 | 95/100 |
| http://43.212.249.212:3128 | TW | 2009 | 20 | 20/20 |
| socks5://57.128.231.218:1006 | PL | 5175 | 19 | 20/28 |
| socks5://57.128.231.218:1009 | PL | 7168 | 19 | 21/29 |
| http://52.74.26.202:8080 | SG | 1142 | 18 | 18/18 |
| http://42.96.12.16:55555 | VN | 1767 | 18 | 18/18 |
| http://56.228.13.15:443 | SE | 1893 | 12 | 90/198 |
| http://43.212.249.212:80 | TW | 2228 | 12 | 12/12 |
| http://154.59.56.74:999 | VE | 2302 | 11 | 172/247 |
| socks5://57.128.231.218:1007 | PL | 3426 | 10 | 18/28 |
| http://13.209.65.136:18108 | KR | 2446 | 9 | 78/182 |
| http://102.244.78.61:8081 | CM | 1292 | 8 | 128/170 |
| http://102.244.78.61:8082 | CM | 1292 | 8 | 132/173 |
| http://102.244.78.61:8089 | CM | 1312 | 8 | 128/172 |
| http://102.244.78.61:8090 | CM | 1326 | 8 | 130/176 |
| http://15.229.149.81:3128 | BR | 1735 | 7 | 149/194 |
| http://217.52.247.73:1981 | EG | 4062 | 7 | 11/25 |
| http://103.165.41.114:3128 | ID | 4688 | 7 | 33/63 |
| http://16.26.208.68:18596 | AU | 3503 | 6 | 110/249 |
| http://41.33.44.155:1976 | EG | 1158 | 6 | 9/12 |
| http://103.129.92.138:8082 | ID | 1661 | 6 | 36/117 |
| http://44.200.234.67:17046 | US | 1985 | 6 | 79/244 |
| http://103.161.16.194:60099 | VN | 2325 | 6 | 17/19 |
| http://45.186.6.104:3128 | EC | 549 | 5 | 243/262 |
| http://103.133.26.50:8080 | ID | 1507 | 5 | 126/185 |
| http://103.133.26.72:8080 | ID | 2204 | 5 | 143/210 |
| http://103.133.26.73:3128 | ID | 2371 | 5 | 161/262 |
| http://103.133.26.119:8080 | ID | 1909 | 5 | 125/194 |
| http://103.176.96.228:8082 | ID | 5250 | 5 | 38/122 |
| http://206.135.62.8:999 | MX | 1657 | 5 | 36/148 |
| http://45.136.253.145:3128 | TH | 1301 | 5 | 69/88 |
| socks5://101.36.104.46:10808 | JP | 1340 | 5 | 232/284 |
| socks5://101.36.104.239:10808 | JP | 2256 | 5 | 225/284 |
| socks5://183.106.215.208:1080 | KR | 1655 | 5 | 64/170 |
| socks5://213.27.29.153:51000 | RU | 3505 | 5 | 20/73 |
| http://103.146.54.25:8080 | BD | 1604 | 4 | 29/110 |
| http://201.149.100.32:8085 | BR | 5823 | 4 | 4/4 |
| http://115.178.50.122:8080 | ID | 3551 | 4 | 30/134 |
| http://40.192.70.191:11223 | IN | 2174 | 4 | 69/128 |
| http://206.135.52.21:8080 | MX | 2557 | 4 | 20/48 |
| http://206.135.53.146:999 | MX | 5248 | 4 | 37/151 |
| socks5://71.44.207.66:1080 | US | 1744 | 4 | 33/124 |
| http://203.171.115.116:8080 | AF | 5881 | 3 | 24/117 |
| http://168.196.115.217:65000 | AR | 2967 | 3 | 25/124 |
| http://200.114.81.219:8080 | AR | 4061 | 3 | 38/150 |
| http://3.26.199.107:1234 | AU | 2217 | 3 | 87/197 |
| http://3.106.248.225:5984 | AU | 2281 | 3 | 9/12 |
| http://13.239.253.213:3128 | AU | 2472 | 3 | 102/249 |
| http://16.51.53.116:23517 | AU | 3817 | 3 | 94/200 |
| http://103.129.214.52:8080 | BD | 3049 | 3 | 7/23 |
| http://113.212.111.132:8080 | BD | 6561 | 3 | 11/32 |
| http://88.87.6.135:3030 | BG | 3297 | 3 | 39/190 |
| http://18.230.23.72:25761 | BR | 1953 | 3 | 101/244 |
| http://15.223.187.219:35507 | CA | 1142 | 3 | 71/197 |
| http://15.223.187.219:55865 | CA | 780 | 3 | 101/198 |
| http://35.183.78.223:58093 | CA | 949 | 3 | 91/182 |
| http://35.183.78.223:6666 | CA | 1288 | 3 | 75/180 |
| http://102.244.78.61:8080 | CM | 1308 | 3 | 130/173 |
| http://102.244.78.61:8083 | CM | 1291 | 3 | 133/172 |
| http://102.244.78.61:8084 | CM | 1303 | 3 | 124/172 |
| http://102.244.78.61:8085 | CM | 1294 | 3 | 132/174 |
| http://102.244.78.61:8086 | CM | 1271 | 3 | 124/172 |
| http://102.244.78.61:8087 | CM | 1297 | 3 | 128/174 |
| http://102.244.78.61:8088 | CM | 1342 | 3 | 128/172 |
| http://38.19.43.106:999 | CO | 5019 | 3 | 17/96 |
| http://177.234.217.43:999 | EC | 6768 | 3 | 102/257 |
| http://41.65.103.168:8080 | EG | 1373 | 3 | 52/114 |
| http://41.196.16.228:1981 | EG | 2058 | 3 | 10/15 |
| http://45.245.208.180:8080 | EG | 1042 | 3 | 106/157 |
| http://183.178.50.58:8080 | HK | 3307 | 3 | 27/118 |
| http://49.0.26.97:8080 | ID | 4122 | 3 | 10/31 |
| http://103.183.8.135:8080 | ID | 3310 | 3 | 57/272 |
| http://103.227.243.73:8080 | ID | 2007 | 3 | 29/158 |
| http://103.250.128.8:8082 | ID | 2915 | 3 | 40/145 |
| http://110.76.145.118:1111 | ID | 3782 | 3 | 31/137 |
| http://160.20.38.58:3125 | ID | 3573 | 3 | 41/130 |
| http://160.22.207.75:8082 | ID | 4820 | 3 | 3/3 |
| http://163.61.112.241:8080 | ID | 3576 | 3 | 52/262 |
| http://163.223.117.211:7777 | ID | 2276 | 3 | 22/98 |
| http://13.203.208.22:20517 | IN | 3878 | 3 | 19/41 |
| http://13.203.208.22:34396 | IN | 2810 | 3 | 29/42 |
| http://13.203.226.116:4519 | IN | 4778 | 3 | 31/42 |
| http://110.173.190.153:8080 | IN | 4200 | 3 | 3/3 |
| http://130.250.199.73:999 | MX | 4238 | 3 | 22/86 |
| http://186.96.15.70:8080 | MX | 2059 | 3 | 14/31 |
| http://187.245.214.244:999 | MX | 6442 | 3 | 21/43 |
| http://187.245.214.246:999 | MX | 5577 | 3 | 11/20 |
| http://201.139.180.34:999 | MX | 2785 | 3 | 22/70 |
| http://206.135.80.78:999 | MX | 442 | 3 | 23/90 |
| http://58.84.16.214:1231 | MY | 6518 | 3 | 43/215 |
| http://27.49.232.48:8095 | PH | 2400 | 3 | 9/57 |
| http://120.28.192.201:8081 | PH | 5150 | 3 | 12/43 |
| http://180.190.76.153:8082 | PH | 1567 | 3 | 14/33 |
| http://85.237.39.139:8080 | RU | 2080 | 3 | 6/14 |
| http://56.228.13.15:56343 | SE | 970 | 3 | 70/182 |
| http://203.146.80.98:8080 | TH | 5907 | 3 | 26/139 |
| http://18.224.94.46:18058 | US | 992 | 3 | 56/130 |
| http://154.59.56.78:999 | VE | 6312 | 3 | 162/240 |
| http://161.22.32.31:8080 | VE | 2474 | 3 | 84/162 |
| http://190.97.247.34:999 | VE | 3694 | 3 | 14/80 |
