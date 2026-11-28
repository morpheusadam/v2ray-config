# Proxy status

Generated 2026-11-28T20:55:23Z by `harvest.py`.

- **1565** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3336** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25408** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 134/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2945 |
| socks5 | 375 |
| socks4 | 16 |

| country | entries |
|---|---|
| ID | 855 |
| ?? | 184 |
| PH | 176 |
| CO | 147 |
| MX | 131 |
| NL | 126 |
| US | 118 |
| BR | 99 |
| CN | 91 |
| PK | 88 |
| TH | 85 |
| RU | 84 |
| VE | 83 |
| TR | 82 |
| IN | 79 |
| BD | 69 |
| EC | 56 |
| AR | 51 |
| DO | 48 |
| ZA | 33 |
| DE | 32 |
| EG | 31 |
| VN | 29 |
| KE | 27 |
| PE | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 9 | 9 | 3 | 2026-11-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-11-28 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-11-28 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 141 | 141 | 31 | 2026-11-28 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 55 | 2026-11-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 150 | 150 | 29 | 2026-11-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-11-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 207 | 207 | 55 | 2026-11-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-11-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 272 | 272 | 20 | 2026-11-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 399 | 399 | 77 | 2026-11-28 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-11-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 175 | 2026-11-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-11-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-11-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 586 | 586 | 430 | 2026-11-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 446 | 2026-11-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1123 | 2026-11-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1606 | 1606 | 301 | 2026-11-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1576 | 2026-11-28 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1919 | 1919 | 0 | 2026-11-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2247 | 2247 | 185 | 2026-11-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2523 | 2523 | 1658 | 2026-11-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2603 | 2603 | 754 | 2026-11-28 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5831 | 5831 | 4664 | 2026-11-28 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12944 | 12944 | 2012 | 2026-11-28 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1721 | 90 | 200/219 |
| http://130.110.103.245:3128 | SA | 912 | 65 | 201/219 |
| http://45.155.226.177:3128 | HK | 656 | 28 | 33/35 |
| http://4.144.146.21:80 | SG | 1314 | 26 | 102/111 |
| http://34.43.46.91:80 | US | 1720 | 24 | 212/219 |
| http://189.51.168.164:999 | MX | 2353 | 23 | 51/55 |
| http://20.98.234.24:8080 | US | 111 | 23 | 23/23 |
| socks5://69.55.49.177:38182 | US | 379 | 23 | 63/74 |
| http://103.237.102.191:11111 | DE | 567 | 22 | 206/219 |
| http://45.135.95.185:3128 | RU | 971 | 17 | 17/17 |
| http://128.199.113.85:9090 | SG | 1189 | 17 | 37/50 |
| http://103.163.80.181:8085 | ID | 1556 | 15 | 15/15 |
| http://50.238.106.26:3128 | US | 6833 | 15 | 15/15 |
| http://158.247.125.5:9443 | CO | 420 | 14 | 14/14 |
| http://34.43.46.91:443 | US | 2460 | 14 | 203/219 |
| http://216.125.18.67:3128 | US | 1580 | 14 | 14/14 |
| http://185.191.239.248:3128 | CH | 1023 | 12 | 155/218 |
| http://102.244.78.61:8083 | CM | 1210 | 11 | 85/107 |
| http://45.65.138.48:999 | CO | 3354 | 11 | 116/219 |
| http://129.153.97.250:9443 | US | 365 | 11 | 11/11 |
| http://154.59.56.78:999 | VE | 1038 | 11 | 121/175 |
| http://103.81.86.170:8888 | VN | 2334 | 11 | 11/11 |
| http://190.12.150.244:999 | EC | 2537 | 10 | 161/215 |
| http://128.199.116.219:9090 | SG | 1200 | 10 | 108/138 |
| http://45.65.137.218:999 | CO | 1105 | 9 | 96/184 |
| http://173.212.207.102:1214 | FR | 545 | 9 | 9/9 |
| http://123.115.143.194:8888 | CN | 3375 | 8 | 12/18 |
| http://81.10.102.153:8080 | EG | 1025 | 7 | 7/7 |
| http://198.244.254.77:3128 | GB | 7236 | 7 | 83/103 |
| http://103.172.70.27:9090 | ID | 6814 | 7 | 13/33 |
| http://81.27.101.176:443 | PL | 695 | 7 | 7/7 |
| http://81.27.101.176:80 | PL | 705 | 7 | 7/7 |
| http://128.199.121.61:9090 | SG | 1200 | 7 | 109/139 |
| socks5://193.218.118.128:1080 | UA | 5010 | 7 | 55/75 |
| socks5://172.104.210.252:1080 | US | 114 | 7 | 7/7 |
| http://185.238.236.226:58080 | PL | 4561 | 6 | 75/141 |
| socks5://78.142.217.197:1080 | DE | 622 | 6 | 12/15 |
| http://45.185.163.111:999 | EC | 1218 | 5 | 25/39 |
| http://51.17.99.116:37158 | IL | 2508 | 5 | 40/105 |
| http://20.235.56.94:8080 | IN | 1102 | 5 | 5/5 |
| http://185.238.238.21:58080 | PL | 4268 | 5 | 67/183 |
| http://185.238.238.49:58080 | PL | 5543 | 5 | 89/213 |
| http://178.185.231.196:3128 | RU | 1052 | 5 | 5/5 |
| http://167.99.74.174:9090 | SG | 1223 | 5 | 122/179 |
| http://154.59.56.73:999 | VE | 2235 | 5 | 133/191 |
| http://181.233.161.50:999 | VE | 7648 | 5 | 55/197 |
| http://45.187.105.196:8080 | BR | 6032 | 4 | 35/168 |
| http://16.52.81.236:30468 | CA | 1780 | 4 | 31/131 |
| http://16.18.22.211:9090 | CH | 3756 | 4 | 59/179 |
| http://102.244.78.61:8084 | CM | 1223 | 4 | 81/107 |
| http://102.244.78.61:8086 | CM | 1220 | 4 | 79/107 |
| http://102.244.78.61:8088 | CM | 1216 | 4 | 82/107 |
| http://111.192.28.24:8888 | CN | 1586 | 4 | 23/41 |
| http://114.246.201.27:8888 | CN | 2955 | 4 | 12/21 |
| http://123.121.122.125:8888 | CN | 1828 | 4 | 28/42 |
| http://43.155.62.157:443 | HK | 2174 | 4 | 101/122 |
| http://52.128.238.98:18080 | HK | 341 | 4 | 27/34 |
| http://103.227.187.3:6090 | ID | 2690 | 4 | 32/129 |
| http://110.76.147.26:1111 | ID | 5432 | 4 | 41/219 |
| http://43.207.113.167:4921 | JP | 3838 | 4 | 42/170 |
| http://43.202.114.177:7428 | KR | 3342 | 4 | 60/133 |
| http://38.210.201.144:999 | MX | 1940 | 4 | 32/188 |
| http://189.51.168.165:999 | MX | 1050 | 4 | 117/131 |
| http://126.209.112.164:8082 | PH | 4415 | 4 | 6/20 |
| http://185.238.238.141:58080 | PL | 6997 | 4 | 68/217 |
| http://18.142.95.213:8095 | SG | 2968 | 4 | 44/179 |
| http://68.183.226.190:9090 | SG | 1207 | 4 | 17/27 |
| http://78.155.65.204:8080 | SY | 5313 | 4 | 22/126 |
| socks5://149.40.242.118:1080 | PK | 1614 | 4 | 23/87 |
| http://190.123.83.137:999 | AR | 2574 | 3 | 48/56 |
| http://35.183.29.62:19094 | CA | 1655 | 3 | 32/134 |
| http://35.183.78.223:6666 | CA | 4213 | 3 | 32/115 |
| http://114.244.212.147:8888 | CN | 1877 | 3 | 11/18 |
| http://114.246.192.168:8888 | CN | 7026 | 3 | 8/20 |
| http://114.249.231.192:8888 | CN | 1987 | 3 | 9/15 |
| http://63.180.203.233:37086 | DE | 4209 | 3 | 59/179 |
| http://38.159.36.156:999 | DO | 2811 | 3 | 4/5 |
| http://103.112.163.46:8080 | ID | 4959 | 3 | 24/80 |
| http://103.124.136.219:8080 | ID | 7101 | 3 | 37/129 |
| http://103.130.61.61:8081 | ID | 5853 | 3 | 181/219 |
| http://103.160.41.8:8080 | ID | 6579 | 3 | 42/184 |
| http://103.177.93.30:8080 | ID | 4018 | 3 | 19/59 |
| http://103.180.123.103:8090 | ID | 5409 | 3 | 28/179 |
| http://103.217.219.51:1111 | ID | 2453 | 3 | 6/10 |
| http://103.247.13.131:8085 | ID | 6150 | 3 | 14/44 |
| http://121.101.132.38:8090 | ID | 6584 | 3 | 10/17 |
| http://157.66.239.17:8080 | ID | 2651 | 3 | 39/178 |
| http://160.22.134.77:1111 | ID | 5813 | 3 | 27/125 |
| http://175.111.96.157:3128 | ID | 7923 | 3 | 31/119 |
| http://51.16.4.39:47142 | IL | 4997 | 3 | 34/135 |
| http://40.192.70.191:11223 | IN | 3171 | 3 | 21/63 |
| http://43.207.113.167:30731 | JP | 3034 | 3 | 5/19 |
| http://185.82.99.204:92 | LB | 6214 | 3 | 9/31 |
| http://187.190.58.152:8081 | MX | 2965 | 3 | 54/192 |
| http://187.249.120.139:999 | MX | 1710 | 3 | 6/15 |
| http://206.135.47.110:999 | MX | 6617 | 3 | 48/90 |
| http://58.69.250.43:8082 | PH | 5163 | 3 | 16/46 |
| http://124.83.126.61:8085 | PH | 6475 | 3 | 6/19 |
| http://185.238.238.169:58080 | PL | 3283 | 3 | 73/141 |
| http://45.170.131.218:999 | PY | 4925 | 3 | 26/127 |
