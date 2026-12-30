# Proxy status

Generated 2026-12-30T23:12:00Z by `harvest.py`.

- **1108** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3106** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25774** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 104/600 (17%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2650 |
| socks5 | 422 |
| socks4 | 34 |

| country | entries |
|---|---|
| ID | 830 |
| PH | 170 |
| CO | 160 |
| MX | 142 |
| TH | 106 |
| IN | 101 |
| BR | 100 |
| TR | 99 |
| VE | 87 |
| US | 86 |
| BD | 84 |
| RU | 74 |
| ?? | 72 |
| EC | 63 |
| PK | 54 |
| PE | 49 |
| UA | 48 |
| DO | 45 |
| VN | 45 |
| KE | 41 |
| CL | 37 |
| AR | 33 |
| ZA | 33 |
| IR | 29 |
| SY | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 1 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 40 | 40 | 6 | 2026-12-30 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 107 | 107 | 28 | 2026-12-30 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 68 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 226 | 226 | 24 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-30 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 517 | 517 | 316 | 2026-12-30 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-30 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 649 | 649 | 5 | 2026-12-30 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 883 | 883 | 166 | 2026-12-30 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1155 | 1155 | 422 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1107 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1624 | 1624 | 153 | 2026-12-30 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-30 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1903 | 1903 | 448 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1997 | 1990 | 718 | 2026-12-30 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2004 | 1997 | 1341 | 2026-12-30 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7971 | 7971 | 6193 | 2026-12-30 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13350 | 13343 | 1724 | 2026-12-30 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 1101 | 42 | 93/98 |
| http://43.212.249.212:3128 | TW | 2285 | 18 | 18/18 |
| socks5://57.128.231.218:1006 | PL | 4016 | 17 | 18/26 |
| socks5://57.128.231.218:1009 | PL | 4081 | 17 | 19/27 |
| http://52.74.26.202:8080 | SG | 1087 | 16 | 16/16 |
| http://42.96.12.16:55555 | VN | 1617 | 16 | 16/16 |
| http://43.202.114.177:7428 | KR | 4332 | 15 | 106/196 |
| http://43.216.197.62:26130 | MY | 5064 | 13 | 105/250 |
| http://131.221.42.249:4040 | CO | 1768 | 10 | 41/81 |
| http://56.228.13.15:443 | SE | 1236 | 10 | 88/196 |
| http://43.212.249.212:80 | TW | 2076 | 10 | 10/10 |
| http://78.12.246.254:44294 | MX | 6620 | 9 | 11/12 |
| http://154.59.56.74:999 | VE | 5400 | 9 | 170/245 |
| socks5://57.128.231.218:1007 | PL | 2659 | 8 | 16/26 |
| http://13.209.65.136:18108 | KR | 2533 | 7 | 76/180 |
| http://102.244.78.61:8081 | CM | 1312 | 6 | 126/168 |
| http://102.244.78.61:8082 | CM | 1340 | 6 | 130/171 |
| http://102.244.78.61:8089 | CM | 1335 | 6 | 126/170 |
| http://102.244.78.61:8090 | CM | 1376 | 6 | 128/174 |
| http://190.12.150.244:999 | EC | 4440 | 6 | 211/278 |
| http://85.137.245.60:8888 | HK | 6223 | 6 | 27/33 |
| http://116.80.49.179:6000 | JP | 2827 | 6 | 13/16 |
| http://43.156.237.221:80 | SG | 2001 | 6 | 75/280 |
| http://15.229.149.81:3128 | BR | 2011 | 5 | 147/192 |
| http://217.52.247.73:1981 | EG | 1018 | 5 | 9/23 |
| http://103.165.41.114:3128 | ID | 1961 | 5 | 31/61 |
| http://40.192.70.191:4980 | IN | 2041 | 5 | 52/112 |
| http://16.26.208.68:18596 | AU | 4325 | 4 | 108/247 |
| http://131.100.50.158:3128 | CO | 4639 | 4 | 49/164 |
| http://177.234.217.45:999 | EC | 3826 | 4 | 81/213 |
| http://41.33.44.155:1976 | EG | 3090 | 4 | 7/10 |
| http://158.220.93.104:3128 | GB | 745 | 4 | 4/4 |
| http://38.211.24.66:8080 | ID | 6142 | 4 | 20/57 |
| http://103.129.92.138:8082 | ID | 6692 | 4 | 34/115 |
| http://115.147.39.121:8181 | PH | 4478 | 4 | 9/21 |
| http://180.191.14.210:8081 | PH | 6111 | 4 | 4/4 |
| http://201.4.68.252:8080 | TR | 6258 | 4 | 19/68 |
| http://44.200.234.67:17046 | US | 1920 | 4 | 77/242 |
| http://103.161.16.194:60099 | VN | 1708 | 4 | 15/17 |
| socks5://57.128.231.218:1005 | PL | 3930 | 4 | 18/28 |
| socks5://185.94.216.79:1080 | UA | 1698 | 4 | 4/4 |
| http://103.176.174.100:8080 | BD | 3393 | 3 | 9/15 |
| http://103.229.255.237:8080 | BD | 6681 | 3 | 4/12 |
| http://179.48.25.1:8097 | BR | 4766 | 3 | 7/23 |
| http://181.48.39.89:8080 | CO | 6578 | 3 | 25/141 |
| http://45.186.6.104:3128 | EC | 610 | 3 | 241/260 |
| http://41.196.16.228:1976 | EG | 2041 | 3 | 7/9 |
| http://103.44.19.220:3127 | ID | 3632 | 3 | 47/237 |
| http://103.66.46.18:8080 | ID | 5243 | 3 | 35/224 |
| http://103.133.26.50:8080 | ID | 1665 | 3 | 124/183 |
| http://103.133.26.72:8080 | ID | 1609 | 3 | 141/208 |
| http://103.133.26.73:3128 | ID | 1486 | 3 | 159/260 |
| http://103.133.26.119:8080 | ID | 1743 | 3 | 123/192 |
| http://103.153.134.27:80 | ID | 2690 | 3 | 65/247 |
| http://103.176.96.228:8082 | ID | 2469 | 3 | 36/120 |
| http://103.188.168.225:8080 | ID | 2637 | 3 | 56/197 |
| http://103.203.234.103:8080 | ID | 7397 | 3 | 53/281 |
| http://112.78.176.214:8080 | ID | 3286 | 3 | 7/25 |
| http://202.136.82.116:8099 | ID | 4284 | 3 | 31/185 |
| http://52.66.75.162:3128 | IN | 1220 | 3 | 4/5 |
| http://194.150.68.101:6010 | IR | 7181 | 3 | 8/15 |
| http://15.152.38.117:48871 | JP | 7838 | 3 | 89/246 |
| http://49.254.204.133:34782 | KR | 1132 | 3 | 4/6 |
| http://49.254.204.134:34782 | KR | 1771 | 3 | 4/6 |
| http://206.135.62.8:999 | MX | 3559 | 3 | 34/146 |
| http://43.216.197.62:24344 | MY | 3582 | 3 | 58/144 |
| http://49.147.64.68:8082 | PH | 6401 | 3 | 3/3 |
| http://161.49.210.196:10101 | PH | 3491 | 3 | 28/112 |
| http://185.146.138.159:8080 | SY | 6184 | 3 | 25/119 |
| http://45.136.253.145:3128 | TH | 1182 | 3 | 67/86 |
| http://61.216.156.222:60808 | TW | 1237 | 3 | 28/145 |
| http://38.172.181.0:999 | VE | 5436 | 3 | 110/189 |
| http://190.94.245.234:8080 | VE | 1719 | 3 | 4/5 |
| socks5://103.248.47.230:1080 | AU | 5242 | 3 | 6/15 |
| socks5://177.68.149.141:1080 | BR | 3068 | 3 | 14/50 |
| socks5://103.131.60.183:1080 | IN | 3530 | 3 | 4/7 |
| socks5://101.36.104.46:10808 | JP | 1144 | 3 | 230/282 |
| socks5://101.36.104.239:10808 | JP | 2040 | 3 | 223/282 |
| socks5://103.239.52.100:1080 | KH | 1639 | 3 | 63/257 |
| socks5://183.106.215.208:1080 | KR | 1074 | 3 | 62/168 |
| socks5://129.222.104.137:1080 | NE | 4049 | 3 | 12/29 |
| socks5://110.93.218.62:1080 | PK | 4860 | 3 | 38/159 |
| socks5://57.128.231.218:1008 | PL | 1654 | 3 | 17/26 |
| socks5://213.27.29.153:51000 | RU | 6644 | 3 | 18/71 |
| socks5://37.53.66.116:1080 | UA | 1110 | 3 | 11/28 |
| socks5://113.160.188.21:1080 | VN | 5012 | 3 | 59/281 |
| http://217.24.245.58:8079 | AL | 1061 | 2 | 29/188 |
| http://201.190.178.191:8080 | AR | 3882 | 2 | 68/215 |
| http://103.146.54.25:8080 | BD | 4505 | 2 | 27/108 |
| http://138.0.143.119:8080 | BR | 4269 | 2 | 8/25 |
| http://138.122.250.25:8080 | BR | 3399 | 2 | 27/121 |
| http://168.195.168.182:8080 | BR | 2034 | 2 | 75/277 |
| http://201.149.100.32:8085 | BR | 2359 | 2 | 2/2 |
| http://35.183.29.62:8181 | CA | 6888 | 2 | 97/250 |
| http://149.56.110.145:3128 | CA | 5886 | 2 | 5/16 |
| http://101.251.204.174:8080 | CN | 1925 | 2 | 134/268 |
| http://222.128.168.101:8888 | CN | 1691 | 2 | 2/2 |
| http://181.143.42.138:8080 | CO | 4597 | 2 | 42/235 |
| http://91.92.33.33:3128 | DE | 5688 | 2 | 5/18 |
| http://38.44.17.142:999 | DO | 2869 | 2 | 48/74 |
