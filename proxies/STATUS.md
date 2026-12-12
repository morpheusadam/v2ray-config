# Proxy status

Generated 2026-12-12T06:31:50Z by `harvest.py`.

- **878** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1982** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23969** endpoints on record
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
| http | 1631 |
| socks5 | 341 |
| socks4 | 10 |

| country | entries |
|---|---|
| ID | 492 |
| US | 116 |
| ?? | 106 |
| MX | 93 |
| CO | 85 |
| PH | 71 |
| RU | 64 |
| VE | 62 |
| BR | 61 |
| TH | 53 |
| IN | 43 |
| BD | 41 |
| CA | 35 |
| CN | 35 |
| EC | 33 |
| TR | 33 |
| DO | 28 |
| AU | 25 |
| PK | 25 |
| AR | 23 |
| ZA | 20 |
| EG | 19 |
| KE | 19 |
| SG | 19 |
| UA | 19 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 47 | 47 | 11 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 55 | 55 | 7 | 2026-12-12 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-12 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 55 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 203 | 203 | 56 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 310 | 310 | 216 | 2026-12-12 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 609 | 609 | 122 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 712 | 712 | 39 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 884 | 884 | 361 | 2026-12-12 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1582 | 1582 | 181 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1112 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2019 | 2019 | 189 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2273 | 2273 | 653 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2288 | 2288 | 1495 | 2026-12-12 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6469 | 6469 | 5121 | 2026-12-12 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12655 | 12655 | 2112 | 2026-12-12 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2056 | 114 | 224/243 |
| http://15.229.149.81:3128 | BR | 2379 | 26 | 109/153 |
| http://45.186.6.104:3128 | EC | 940 | 24 | 210/221 |
| socks5://101.36.104.46:10808 | JP | 2494 | 19 | 201/243 |
| http://20.235.56.94:8080 | IN | 1848 | 18 | 28/29 |
| socks5://123.58.219.171:10808 | HK | 2158 | 9 | 182/243 |
| http://45.65.137.218:999 | CO | 3085 | 8 | 118/208 |
| http://15.229.149.81:1080 | BR | 2161 | 7 | 91/145 |
| http://91.134.141.4:3128 | FR | 1638 | 7 | 30/45 |
| http://16.28.101.55:2080 | ZA | 2731 | 7 | 66/183 |
| http://13.239.253.213:29050 | AU | 2427 | 6 | 44/155 |
| http://16.51.53.116:23517 | AU | 2506 | 6 | 60/159 |
| http://15.223.187.219:35507 | CA | 1074 | 6 | 45/156 |
| http://15.223.187.219:55865 | CA | 1638 | 6 | 65/157 |
| http://51.85.44.162:31819 | IL | 1933 | 6 | 56/95 |
| http://3.26.199.107:1234 | AU | 1866 | 5 | 50/156 |
| http://13.239.253.213:3128 | AU | 2746 | 5 | 64/208 |
| http://18.231.126.121:15444 | BR | 2605 | 5 | 50/183 |
| http://35.183.29.62:8181 | CA | 965 | 5 | 69/211 |
| http://40.177.104.199:48086 | CA | 983 | 5 | 62/210 |
| http://108.131.152.118:10000 | IE | 1308 | 5 | 56/208 |
| http://51.16.4.39:1461 | IL | 1556 | 5 | 57/227 |
| http://51.16.4.39:47142 | IL | 1466 | 5 | 42/159 |
| http://40.192.70.191:11223 | IN | 2211 | 5 | 34/87 |
| http://18.142.95.213:8095 | SG | 3525 | 5 | 52/203 |
| http://18.222.28.236:1256 | US | 1102 | 5 | 44/115 |
| http://18.222.28.236:46232 | US | 1167 | 5 | 39/114 |
| http://34.43.46.91:443 | US | 3125 | 5 | 223/243 |
| http://16.28.101.55:8480 | ZA | 2163 | 5 | 46/160 |
| socks5://180.93.202.202:1080 | VN | 1881 | 5 | 5/5 |
| http://43.202.114.177:7428 | KR | 4420 | 4 | 72/157 |
| http://78.14.19.3:3125 | MX | 1558 | 4 | 33/103 |
| http://78.14.19.3:3128 | MX | 2051 | 4 | 62/203 |
| http://13.215.184.250:3128 | SG | 2291 | 4 | 57/129 |
| http://13.215.184.250:55059 | SG | 2009 | 4 | 34/111 |
| http://18.144.86.139:23407 | US | 1501 | 4 | 48/207 |
| http://13.245.161.189:51292 | ZA | 3183 | 4 | 57/203 |
| socks5://148.230.249.114:1080 | MX | 2667 | 4 | 4/4 |
| http://16.174.124.173:425 | CA | 948 | 3 | 57/211 |
| http://35.183.78.223:58093 | CA | 1455 | 3 | 56/141 |
| http://102.244.78.61:8083 | CM | 1527 | 3 | 103/131 |
| http://102.244.78.61:8084 | CM | 1500 | 3 | 97/131 |
| http://102.244.78.61:8088 | CM | 1516 | 3 | 99/131 |
| http://158.247.125.5:9443 | CO | 702 | 3 | 33/38 |
| http://85.214.10.133:3128 | DE | 1620 | 3 | 4/5 |
| http://217.52.247.83:1981 | EG | 1298 | 3 | 3/3 |
| http://141.94.22.37:3128 | FR | 2139 | 3 | 54/59 |
| http://203.86.122.227:3128 | HK | 2267 | 3 | 20/21 |
| http://103.126.86.124:1080 | ID | 5765 | 3 | 10/61 |
| http://103.172.71.165:9191 | ID | 2374 | 3 | 20/60 |
| http://202.58.77.131:7777 | ID | 7529 | 3 | 23/83 |
| http://43.207.113.167:7579 | JP | 3056 | 3 | 53/195 |
| http://187.245.214.245:999 | MX | 2029 | 3 | 3/3 |
| http://20.98.234.24:8080 | US | 453 | 3 | 46/47 |
| socks5://177.253.196.99:1080 | CO | 6013 | 3 | 4/5 |
| socks5://62.210.91.185:1080 | FR | 970 | 3 | 3/3 |
| socks5://47.247.130.34:1080 | IN | 4157 | 3 | 3/3 |
| socks5://220.158.232.118:1080 | KH | 6308 | 3 | 70/242 |
| socks5://121.169.46.116:1090 | KR | 3403 | 3 | 160/243 |
| socks5://212.118.41.183:1080 | NL | 796 | 3 | 3/3 |
| socks5://31.128.187.20:1080 | UA | 3504 | 3 | 3/3 |
| socks5://69.87.200.101:20055 | US | 4311 | 3 | 3/3 |
| socks5://69.87.200.101:20163 | US | 4364 | 3 | 3/3 |
| socks5://104.222.242.132:20036 | US | 5279 | 3 | 3/3 |
| http://3.26.98.202:34927 | AU | 1971 | 2 | 4/6 |
| http://16.174.124.173:4499 | CA | 1077 | 2 | 38/145 |
| http://35.183.29.62:19094 | CA | 1745 | 2 | 42/158 |
| http://102.244.78.61:8081 | CM | 1546 | 2 | 97/129 |
| http://102.244.78.61:8086 | CM | 1525 | 2 | 95/131 |
| http://102.244.78.61:8089 | CM | 1533 | 2 | 98/131 |
| http://45.167.124.252:999 | CO | 5961 | 2 | 18/101 |
| http://161.18.226.135:8080 | CO | 3620 | 2 | 46/239 |
| http://181.57.171.254:8095 | CO | 6237 | 2 | 45/225 |
| http://209.14.118.67:999 | CO | 5566 | 2 | 9/44 |
| http://46.232.249.209:40001 | DE | 5420 | 2 | 37/83 |
| http://177.234.211.31:999 | EC | 7838 | 2 | 24/104 |
| http://177.234.217.46:999 | EC | 6595 | 2 | 68/190 |
| http://45.240.232.62:8080 | EG | 2580 | 2 | 99/229 |
| http://197.164.101.14:1981 | EG | 2785 | 2 | 71/213 |
| http://18.170.45.5:34702 | GB | 2069 | 2 | 34/165 |
| http://43.155.62.157:443 | HK | 3742 | 2 | 120/146 |
| http://43.198.78.37:9571 | HK | 1967 | 2 | 53/210 |
| http://15.232.45.244:3127 | ID | 3499 | 2 | 55/203 |
| http://15.232.45.244:38353 | ID | 2853 | 2 | 45/198 |
| http://49.213.59.105:8082 | ID | 5130 | 2 | 67/202 |
| http://103.46.186.17:8090 | ID | 2822 | 2 | 51/235 |
| http://103.98.117.126:8080 | ID | 2399 | 2 | 20/96 |
| http://103.133.24.37:8080 | ID | 6346 | 2 | 17/77 |
| http://103.134.85.167:3128 | ID | 1352 | 2 | 4/17 |
| http://103.144.54.73:8082 | ID | 5616 | 2 | 76/188 |
| http://103.146.38.119:1111 | ID | 5007 | 2 | 11/35 |
| http://103.147.135.32:8082 | ID | 7870 | 2 | 22/43 |
| http://103.160.184.230:8080 | ID | 6031 | 2 | 22/109 |
| http://157.20.239.161:9090 | ID | 4820 | 2 | 24/127 |
| http://160.22.45.114:8080 | ID | 6708 | 2 | 66/102 |
| http://165.99.192.27:1111 | ID | 4334 | 2 | 28/81 |
| http://210.79.140.130:8181 | ID | 5411 | 2 | 15/116 |
| http://51.17.99.135:2024 | IL | 1818 | 2 | 57/160 |
| http://13.233.172.115:57644 | IN | 3069 | 2 | 20/61 |
| http://15.152.38.117:48871 | JP | 1688 | 2 | 60/207 |
