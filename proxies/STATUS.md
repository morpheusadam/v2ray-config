# Proxy status

Generated 2026-12-08T06:32:27Z by `harvest.py`.

- **1521** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2924** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23640** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 168/600 (28%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2674 |
| socks5 | 248 |
| socks4 | 2 |

| country | entries |
|---|---|
| ID | 791 |
| CH | 286 |
| PH | 154 |
| CO | 134 |
| MX | 115 |
| VE | 93 |
| TR | 83 |
| TH | 82 |
| BR | 80 |
| US | 77 |
| RU | 74 |
| BD | 64 |
| IN | 63 |
| CN | 55 |
| DO | 48 |
| EC | 48 |
| AR | 34 |
| PK | 33 |
| KE | 30 |
| VN | 29 |
| EG | 27 |
| PE | 26 |
| SY | 26 |
| DE | 25 |
| JP | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 58 | 58 | 14 | 2026-12-08 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 108 | 108 | 3 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 147 | 147 | 42 | 2026-12-08 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 58 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 188 | 188 | 41 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 225 | 225 | 158 | 2026-12-08 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 238 | 238 | 35 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-08 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-08 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-08 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-08 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1066 | 1066 | 209 | 2026-12-08 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1446 | 1446 | 215 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1151 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1724 | 1724 | 180 | 2026-12-08 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1583 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2041 | 2041 | 704 | 2026-12-08 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2127 | 2127 | 1334 | 2026-12-08 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6104 | 6104 | 4914 | 2026-12-08 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11532 | 11532 | 1817 | 2026-12-08 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 966 | 107 | 217/236 |
| http://20.98.234.24:8080 | US | 195 | 40 | 40/40 |
| http://15.229.149.81:3128 | BR | 2611 | 19 | 102/146 |
| http://141.94.22.37:3128 | FR | 569 | 18 | 49/52 |
| http://45.186.6.104:3128 | EC | 655 | 17 | 203/214 |
| http://203.86.122.227:3128 | HK | 1240 | 14 | 14/14 |
| http://190.12.150.244:999 | EC | 5621 | 12 | 177/232 |
| socks5://101.36.104.46:10808 | JP | 2969 | 12 | 194/236 |
| http://20.235.56.94:8080 | IN | 1223 | 11 | 21/22 |
| http://102.244.78.61:8082 | CM | 1225 | 8 | 98/125 |
| http://34.43.46.91:443 | US | 717 | 8 | 217/236 |
| http://217.52.247.88:1976 | EG | 991 | 6 | 11/45 |
| http://217.52.247.88:1981 | EG | 1010 | 6 | 12/46 |
| http://104.129.203.85:9480 | US | 394 | 6 | 6/6 |
| socks5://101.36.104.239:10808 | JP | 3141 | 6 | 191/236 |
| socks5://45.61.188.134:44499 | US | 279 | 6 | 109/203 |
| http://102.244.78.61:8080 | CM | 1208 | 5 | 96/125 |
| http://102.244.78.61:8083 | CM | 1208 | 5 | 98/124 |
| http://102.244.78.61:8084 | CM | 1232 | 5 | 92/124 |
| http://102.244.78.61:8085 | CM | 1272 | 5 | 94/126 |
| http://102.244.78.61:8086 | CM | 1215 | 5 | 90/124 |
| http://102.244.78.61:8087 | CM | 1233 | 5 | 94/126 |
| http://102.244.78.61:8088 | CM | 1247 | 5 | 93/124 |
| http://102.244.78.61:8089 | CM | 1232 | 5 | 93/124 |
| http://102.244.78.61:8090 | CM | 1232 | 5 | 96/128 |
| http://45.245.208.180:8080 | EG | 3153 | 5 | 79/109 |
| http://103.133.26.50:8080 | ID | 1469 | 5 | 99/137 |
| http://103.133.26.72:8080 | ID | 2520 | 5 | 106/162 |
| http://103.133.26.73:3128 | ID | 1542 | 5 | 123/214 |
| http://103.133.26.119:8080 | ID | 1843 | 5 | 90/146 |
| http://158.58.187.50:3128 | IR | 1226 | 5 | 10/13 |
| http://45.136.253.145:3128 | TH | 1180 | 5 | 31/40 |
| http://111.201.97.187:8888 | CN | 3445 | 4 | 11/18 |
| http://114.249.221.157:8888 | CN | 3127 | 4 | 13/24 |
| http://123.121.116.218:8888 | CN | 2801 | 4 | 13/20 |
| http://177.234.217.235:999 | EC | 3961 | 4 | 114/205 |
| http://213.131.85.28:1976 | EG | 1026 | 4 | 30/50 |
| http://103.163.80.181:8085 | ID | 1458 | 4 | 28/32 |
| http://158.58.187.50:8080 | IR | 1172 | 4 | 8/13 |
| http://38.58.174.8:999 | MX | 7406 | 4 | 22/122 |
| http://16.51.5.77:58605 | AU | 3785 | 3 | 57/200 |
| http://27.123.254.114:8082 | BD | 4152 | 3 | 7/9 |
| http://201.28.86.18:61804 | BR | 5495 | 3 | 42/57 |
| http://56.112.93.245:32650 | CA | 4656 | 3 | 41/135 |
| http://114.246.196.98:8888 | CN | 6977 | 3 | 16/38 |
| http://114.249.230.222:8888 | CN | 7236 | 3 | 10/20 |
| http://177.234.217.91:999 | EC | 2203 | 3 | 12/22 |
| http://200.24.153.151:999 | EC | 6768 | 3 | 35/218 |
| http://41.196.16.232:1981 | EG | 1023 | 3 | 3/3 |
| http://45.186.106.145:3128 | GT | 1081 | 3 | 31/69 |
| http://165.154.7.156:8888 | HK | 974 | 3 | 33/95 |
| http://9.154.240.122:8085 | ID | 5592 | 3 | 34/130 |
| http://38.183.146.87:8080 | ID | 5693 | 3 | 3/3 |
| http://103.53.79.178:8080 | ID | 5839 | 3 | 6/17 |
| http://151.158.133.153:8080 | ID | 5915 | 3 | 25/97 |
| http://52.214.92.206:34783 | IE | 1984 | 3 | 32/90 |
| http://46.209.217.108:8088 | IR | 2576 | 3 | 16/50 |
| http://201.77.108.25:999 | MX | 5520 | 3 | 24/94 |
| http://185.140.103.1:8080 | PL | 2644 | 3 | 20/67 |
| http://43.156.237.221:80 | SG | 1370 | 3 | 52/234 |
| http://92.249.110.22:8080 | UA | 6027 | 3 | 10/32 |
| http://34.43.46.91:80 | US | 2056 | 3 | 226/236 |
| http://154.59.56.76:999 | VE | 4929 | 3 | 141/196 |
| http://154.59.56.78:999 | VE | 4444 | 3 | 134/192 |
| socks5://223.25.110.222:1080 | ID | 1684 | 3 | 11/36 |
| socks5://160.251.176.185:1080 | JP | 6379 | 3 | 8/14 |
| socks5://171.25.158.95:1080 | SE | 949 | 3 | 107/151 |
| http://185.196.182.29:8080 | AL | 2537 | 2 | 29/108 |
| http://179.60.219.64:999 | AR | 3384 | 2 | 16/90 |
| http://190.123.83.137:999 | AR | 2348 | 2 | 59/73 |
| http://103.204.82.34:3212 | BD | 7053 | 2 | 35/146 |
| http://3.96.141.200:8084 | CA | 2071 | 2 | 18/62 |
| http://15.223.187.219:55865 | CA | 842 | 2 | 59/150 |
| http://54.39.158.138:3128 | CA | 280 | 2 | 2/2 |
| http://147.161.246.34:10002 | CH | 3985 | 2 | 2/2 |
| http://147.161.246.34:10023 | CH | 3911 | 2 | 2/2 |
| http://147.161.246.34:10042 | CH | 4060 | 2 | 2/2 |
| http://147.161.246.34:10047 | CH | 4023 | 2 | 2/2 |
| http://147.161.246.34:10082 | CH | 4057 | 2 | 2/2 |
| http://147.161.246.34:10084 | CH | 4126 | 2 | 2/2 |
| http://147.161.246.34:10123 | CH | 4205 | 2 | 2/2 |
| http://147.161.246.34:10146 | CH | 3884 | 2 | 2/2 |
| http://147.161.246.34:10165 | CH | 4006 | 2 | 2/2 |
| http://147.161.246.34:10186 | CH | 4051 | 2 | 2/2 |
| http://147.161.246.34:10205 | CH | 4118 | 2 | 2/2 |
| http://147.161.246.34:10230 | CH | 4103 | 2 | 2/2 |
| http://147.161.246.34:10268 | CH | 4137 | 2 | 2/2 |
| http://147.161.246.34:10269 | CH | 4310 | 2 | 2/2 |
| http://147.161.246.34:10293 | CH | 3877 | 2 | 2/2 |
| http://147.161.246.34:10308 | CH | 4296 | 2 | 2/2 |
| http://147.161.246.34:10326 | CH | 4201 | 2 | 2/2 |
| http://147.161.246.34:10346 | CH | 4301 | 2 | 2/2 |
| http://147.161.246.34:10389 | CH | 3919 | 2 | 2/2 |
| http://147.161.246.34:10395 | CH | 4001 | 2 | 2/2 |
| http://147.161.246.34:10418 | CH | 4291 | 2 | 2/2 |
| http://147.161.246.34:10448 | CH | 3693 | 2 | 2/2 |
| http://147.161.246.34:10455 | CH | 4530 | 2 | 2/2 |
| http://147.161.246.34:10465 | CH | 3781 | 2 | 2/2 |
| http://147.161.246.34:10469 | CH | 4372 | 2 | 2/2 |
| http://147.161.246.34:10492 | CH | 4082 | 2 | 2/2 |
