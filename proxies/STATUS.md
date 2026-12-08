# Proxy status

Generated 2026-12-08T02:57:37Z by `harvest.py`.

- **768** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3015** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23943** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 98/600 (16%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2757 |
| socks5 | 253 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 828 |
| CH | 179 |
| PH | 168 |
| CO | 131 |
| MX | 131 |
| ?? | 108 |
| VE | 96 |
| TH | 93 |
| US | 82 |
| BR | 74 |
| BD | 71 |
| RU | 70 |
| TR | 69 |
| IN | 67 |
| CN | 66 |
| EC | 53 |
| DO | 45 |
| PK | 45 |
| AR | 40 |
| VN | 34 |
| CL | 30 |
| DE | 28 |
| KE | 27 |
| EG | 26 |
| LY | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 92 | 92 | 6 | 2026-12-08 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-08 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 129 | 129 | 30 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 129 | 129 | 16 | 2026-12-08 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 64 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 163 | 163 | 50 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 166 | 166 | 38 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 266 | 266 | 198 | 2026-12-08 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 851 | 851 | 275 | 2026-12-08 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1439 | 1439 | 107 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1138 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1724 | 1724 | 190 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1582 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2041 | 2041 | 704 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2127 | 2127 | 1335 | 2026-12-08 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6091 | 6091 | 4875 | 2026-12-08 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12405 | 12405 | 2394 | 2026-12-08 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1040 | 106 | 216/235 |
| http://20.98.234.24:8080 | US | 368 | 39 | 39/39 |
| http://15.229.149.81:1080 | BR | 2461 | 18 | 84/137 |
| http://15.229.149.81:3128 | BR | 4234 | 18 | 101/145 |
| http://141.94.22.37:3128 | FR | 891 | 17 | 48/51 |
| http://45.186.6.104:3128 | EC | 720 | 16 | 202/213 |
| http://203.86.122.227:3128 | HK | 1070 | 13 | 13/13 |
| http://190.12.150.244:999 | EC | 5724 | 11 | 176/231 |
| socks5://101.36.104.46:10808 | JP | 922 | 11 | 193/235 |
| http://20.235.56.94:8080 | IN | 1643 | 10 | 20/21 |
| http://102.244.78.61:8082 | CM | 1313 | 7 | 97/124 |
| http://123.113.149.18:8888 | CN | 2079 | 7 | 17/25 |
| http://34.43.46.91:443 | US | 2668 | 7 | 216/235 |
| http://217.52.247.88:1976 | EG | 6856 | 5 | 10/44 |
| http://217.52.247.88:1981 | EG | 1450 | 5 | 11/45 |
| http://151.158.133.157:8080 | ID | 7610 | 5 | 25/99 |
| http://160.22.45.114:8080 | ID | 6028 | 5 | 62/94 |
| http://104.129.203.85:9480 | US | 195 | 5 | 5/5 |
| socks5://101.36.104.239:10808 | JP | 960 | 5 | 190/235 |
| socks5://45.61.188.134:44499 | US | 528 | 5 | 108/202 |
| http://102.244.78.61:8080 | CM | 1312 | 4 | 95/124 |
| http://102.244.78.61:8081 | CM | 1357 | 4 | 93/121 |
| http://102.244.78.61:8083 | CM | 1315 | 4 | 97/123 |
| http://102.244.78.61:8084 | CM | 1326 | 4 | 91/123 |
| http://102.244.78.61:8085 | CM | 1326 | 4 | 93/125 |
| http://102.244.78.61:8086 | CM | 1319 | 4 | 89/123 |
| http://102.244.78.61:8087 | CM | 1318 | 4 | 93/125 |
| http://102.244.78.61:8088 | CM | 1307 | 4 | 92/123 |
| http://102.244.78.61:8089 | CM | 1308 | 4 | 92/123 |
| http://102.244.78.61:8090 | CM | 1486 | 4 | 95/127 |
| http://45.245.208.180:8080 | EG | 4720 | 4 | 78/108 |
| http://103.133.26.50:8080 | ID | 1320 | 4 | 98/136 |
| http://103.133.26.72:8080 | ID | 2060 | 4 | 105/161 |
| http://103.133.26.73:3128 | ID | 1302 | 4 | 122/213 |
| http://103.133.26.119:8080 | ID | 1662 | 4 | 89/145 |
| http://158.58.187.50:3128 | IR | 1377 | 4 | 9/12 |
| http://45.136.253.145:3128 | TH | 1092 | 4 | 30/39 |
| socks5://5.255.113.177:1080 | NL | 910 | 4 | 10/13 |
| socks5://83.237.11.138:1080 | RU | 5527 | 4 | 14/58 |
| http://90.146.196.18:8080 | AT | 5766 | 3 | 37/181 |
| http://103.251.232.5:8090 | BD | 6052 | 3 | 6/22 |
| http://111.201.97.187:8888 | CN | 4745 | 3 | 10/17 |
| http://114.249.221.157:8888 | CN | 1803 | 3 | 12/23 |
| http://123.121.116.218:8888 | CN | 7444 | 3 | 12/19 |
| http://222.128.176.152:8888 | CN | 7811 | 3 | 17/37 |
| http://177.234.217.235:999 | EC | 6976 | 3 | 113/204 |
| http://213.131.85.28:1976 | EG | 1650 | 3 | 29/49 |
| http://103.81.65.74:8585 | ID | 5802 | 3 | 24/105 |
| http://103.163.80.181:8085 | ID | 1266 | 3 | 27/31 |
| http://103.217.224.29:8089 | ID | 5017 | 3 | 38/147 |
| http://40.192.70.191:11223 | IN | 2031 | 3 | 29/79 |
| http://158.58.187.50:8080 | IR | 1382 | 3 | 7/12 |
| http://116.80.49.179:6000 | JP | 1648 | 3 | 3/3 |
| http://38.58.174.8:999 | MX | 489 | 3 | 21/121 |
| http://38.225.36.92:999 | PE | 7936 | 3 | 4/8 |
| http://122.53.48.41:8080 | PH | 7726 | 3 | 42/157 |
| http://1.10.248.249:80 | TH | 4232 | 3 | 22/80 |
| http://154.12.243.89:3128 | US | 274 | 3 | 3/3 |
| http://38.183.184.249:999 | VE | 7527 | 3 | 10/48 |
| socks5://103.197.241.209:1080 | KH | 1455 | 3 | 17/64 |
| socks5://81.196.21.238:1080 | ?? | 6535 | 3 | 3/3 |
| http://185.196.182.22:8080 | AL | 4109 | 2 | 57/214 |
| http://16.51.5.77:58605 | AU | 2617 | 2 | 56/199 |
| http://27.123.254.114:8082 | BD | 7307 | 2 | 6/8 |
| http://18.231.126.121:15444 | BR | 5261 | 2 | 45/175 |
| http://201.28.86.18:61804 | BR | 3909 | 2 | 41/56 |
| http://201.87.244.226:5050 | BR | 5524 | 2 | 7/21 |
| http://35.183.78.223:6666 | CA | 979 | 2 | 40/131 |
| http://56.112.93.245:32650 | CA | 4585 | 2 | 40/134 |
| http://45.180.26.1:999 | CL | 4995 | 2 | 37/142 |
| http://114.246.196.98:8888 | CN | 2816 | 2 | 15/37 |
| http://114.249.211.7:8888 | CN | 1779 | 2 | 12/32 |
| http://114.249.230.222:8888 | CN | 2430 | 2 | 9/19 |
| http://123.121.113.161:8888 | CN | 4191 | 2 | 32/60 |
| http://45.235.41.162:8080 | CO | 6194 | 2 | 9/66 |
| http://177.234.217.91:999 | EC | 7321 | 2 | 11/21 |
| http://200.24.153.151:999 | EC | 7415 | 2 | 34/217 |
| http://18.170.45.5:46968 | GB | 2386 | 2 | 3/13 |
| http://45.143.108.118:8080 | GE | 6097 | 2 | 4/7 |
| http://45.186.106.145:3128 | GT | 6307 | 2 | 30/68 |
| http://165.154.7.156:8888 | HK | 6123 | 2 | 32/94 |
| http://9.154.240.122:8085 | ID | 6606 | 2 | 33/129 |
| http://49.0.2.166:8080 | ID | 2293 | 2 | 32/118 |
| http://103.53.79.178:8080 | ID | 4019 | 2 | 5/16 |
| http://103.98.118.14:8080 | ID | 5303 | 2 | 10/35 |
| http://103.112.44.197:8085 | ID | 5562 | 2 | 12/35 |
| http://103.176.96.92:8082 | ID | 2527 | 2 | 14/32 |
| http://103.176.96.179:8090 | ID | 7825 | 2 | 15/39 |
| http://103.188.173.99:8080 | ID | 1244 | 2 | 13/63 |
| http://103.203.234.105:3127 | ID | 6507 | 2 | 19/64 |
| http://103.239.41.185:8080 | ID | 4770 | 2 | 10/57 |
| http://151.158.133.151:8080 | ID | 7021 | 2 | 23/80 |
| http://151.158.133.153:8080 | ID | 4769 | 2 | 24/96 |
| http://154.19.38.195:1111 | ID | 4879 | 2 | 44/189 |
| http://157.15.139.55:8090 | ID | 7318 | 2 | 13/34 |
| http://163.128.137.235:8080 | ID | 6973 | 2 | 6/12 |
| http://203.210.85.215:3128 | ID | 5869 | 2 | 21/67 |
| http://52.214.92.206:34783 | IE | 2137 | 2 | 31/89 |
| http://51.17.99.135:2024 | IL | 4946 | 2 | 54/152 |
| http://46.209.217.108:8088 | IR | 6400 | 2 | 15/49 |
