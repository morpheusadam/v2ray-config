# Proxy status

Generated 2026-12-05T02:03:43Z by `harvest.py`.

- **1666** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3381** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23989** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 143/600 (24%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2926 |
| socks5 | 439 |
| socks4 | 16 |

| country | entries |
|---|---|
| ID | 921 |
| ?? | 359 |
| PH | 164 |
| NL | 158 |
| CO | 136 |
| MX | 130 |
| BR | 94 |
| TH | 93 |
| US | 90 |
| VE | 85 |
| CN | 77 |
| IN | 71 |
| TR | 69 |
| RU | 68 |
| BD | 67 |
| VN | 55 |
| EC | 47 |
| PK | 46 |
| AR | 39 |
| DO | 33 |
| DE | 32 |
| EG | 32 |
| CL | 26 |
| PE | 25 |
| ZA | 23 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 134 | 134 | 20 | 2026-12-05 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 43 | 2026-12-05 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 68 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 168 | 168 | 19 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 297 | 297 | 86 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 374 | 374 | 259 | 2026-12-05 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 376 | 376 | 204 | 2026-12-05 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-05 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-05 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-05 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1380 | 1380 | 98 | 2026-12-05 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1383 | 1383 | 204 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1138 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1754 | 1754 | 243 | 2026-12-05 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2005 | 2005 | 741 | 2026-12-05 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2045 | 2045 | 1293 | 2026-12-05 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5984 | 5984 | 4821 | 2026-12-05 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12392 | 12392 | 1820 | 2026-12-05 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1012 | 101 | 211/230 |
| http://45.155.226.177:3128 | HK | 671 | 39 | 44/46 |
| http://20.98.234.24:8080 | US | 295 | 34 | 34/34 |
| http://45.135.95.185:3128 | RU | 1865 | 28 | 28/28 |
| http://172.104.210.252:1080 | US | 360 | 18 | 18/18 |
| http://43.155.62.157:443 | HK | 2344 | 15 | 112/133 |
| http://103.130.61.61:8081 | ID | 1394 | 14 | 192/230 |
| http://15.229.149.81:1080 | BR | 2412 | 13 | 79/132 |
| http://15.229.149.81:3128 | BR | 3227 | 13 | 96/140 |
| http://141.94.22.37:3128 | FR | 755 | 12 | 43/46 |
| http://45.186.6.104:3128 | EC | 704 | 11 | 197/208 |
| socks5://123.58.219.171:10808 | HK | 1049 | 11 | 171/230 |
| http://131.221.42.249:4040 | CO | 7332 | 8 | 17/29 |
| http://203.86.122.227:3128 | HK | 1092 | 8 | 8/8 |
| http://43.128.144.133:18080 | KR | 1663 | 8 | 8/8 |
| http://77.238.247.132:3128 | NL | 856 | 7 | 13/22 |
| http://4.144.146.21:80 | SG | 934 | 7 | 112/122 |
| http://45.65.138.48:999 | CO | 4383 | 6 | 126/230 |
| http://158.247.125.5:9443 | CO | 725 | 6 | 24/25 |
| http://190.12.150.244:999 | EC | 1344 | 6 | 171/226 |
| socks5://101.36.104.46:10808 | JP | 1401 | 6 | 188/230 |
| http://138.122.251.1:8080 | BR | 2409 | 5 | 22/70 |
| http://114.244.212.147:8888 | CN | 1746 | 5 | 19/29 |
| http://177.234.217.92:999 | EC | 6403 | 5 | 54/79 |
| http://198.244.254.77:3128 | GB | 2843 | 5 | 92/114 |
| http://103.97.141.137:8082 | ID | 2220 | 5 | 15/25 |
| http://103.133.26.50:8080 | ID | 1335 | 5 | 94/131 |
| http://103.133.26.72:8080 | ID | 2349 | 5 | 101/156 |
| http://103.133.26.73:3128 | ID | 1294 | 5 | 118/208 |
| http://103.133.26.119:8080 | ID | 1593 | 5 | 85/140 |
| http://103.163.80.181:8085 | ID | 1261 | 5 | 24/26 |
| http://103.176.96.140:8082 | ID | 2933 | 5 | 9/43 |
| http://160.22.45.78:8097 | ID | 4687 | 5 | 13/30 |
| http://20.235.56.94:8080 | IN | 1143 | 5 | 15/16 |
| http://45.136.253.145:3128 | TH | 1071 | 5 | 26/34 |
| http://154.3.76.16:999 | VE | 6291 | 5 | 24/38 |
| http://161.22.32.31:8080 | VE | 6135 | 5 | 59/108 |
| http://144.79.136.157:8181 | ?? | 6563 | 5 | 5/5 |
| http://213.131.85.27:1981 | ?? | 1172 | 5 | 5/5 |
| http://114.244.221.178:8888 | CN | 2591 | 4 | 83/153 |
| http://181.78.172.141:999 | CO | 6144 | 4 | 6/8 |
| http://45.185.163.111:999 | EC | 3991 | 4 | 32/50 |
| http://177.234.217.235:999 | EC | 2007 | 4 | 110/199 |
| http://43.99.60.244:8089 | HK | 845 | 4 | 96/180 |
| http://36.50.92.164:8080 | ID | 3431 | 4 | 17/70 |
| http://103.153.134.62:1111 | ID | 5494 | 4 | 9/30 |
| http://103.169.129.8:8082 | ID | 4979 | 4 | 11/21 |
| http://163.227.146.38:8080 | ID | 1346 | 4 | 68/230 |
| http://52.214.92.206:5014 | IE | 4490 | 4 | 33/105 |
| http://38.49.138.202:999 | MX | 7096 | 4 | 20/60 |
| http://124.83.126.61:8085 | PH | 1122 | 4 | 11/30 |
| http://152.32.77.213:8095 | PH | 1806 | 4 | 12/18 |
| http://185.238.236.226:58080 | PL | 4221 | 4 | 83/152 |
| http://185.238.238.141:58080 | PL | 5884 | 4 | 74/228 |
| http://180.180.151.239:8080 | TH | 5120 | 4 | 17/39 |
| http://183.89.202.45:8081 | TH | 3602 | 4 | 24/55 |
| http://129.153.97.250:9443 | US | 160 | 4 | 21/22 |
| http://38.172.160.16:999 | VE | 4017 | 4 | 107/181 |
| http://154.59.56.76:999 | VE | 5596 | 4 | 137/190 |
| http://103.31.235.226:8080 | ?? | 5371 | 4 | 4/4 |
| http://115.78.135.4:3334 | ?? | 7823 | 4 | 5/6 |
| http://137.31.54.52:80 | ?? | 226 | 4 | 5/10 |
| http://137.31.54.52:9443 | ?? | 220 | 4 | 5/10 |
| http://137.31.54.52:9480 | ?? | 203 | 4 | 5/10 |
| http://163.47.25.26:3128 | ?? | 6812 | 4 | 4/4 |
| http://171.5.140.115:8080 | ?? | 3869 | 4 | 4/4 |
| http://223.204.49.161:8080 | ?? | 5400 | 4 | 4/4 |
| socks5://5.255.113.177:1080 | NL | 2946 | 4 | 6/8 |
| socks5://104.222.242.132:20000 | US | 136 | 4 | 7/9 |
| http://103.134.56.148:8080 | BD | 1426 | 3 | 51/172 |
| http://190.93.182.102:3128 | BR | 6813 | 3 | 18/67 |
| http://15.223.187.219:55865 | CA | 2544 | 3 | 56/144 |
| http://102.244.78.61:8090 | CM | 1340 | 3 | 91/122 |
| http://111.201.97.187:8888 | CN | 6603 | 3 | 6/12 |
| http://114.246.205.35:8888 | CN | 1891 | 3 | 10/25 |
| http://114.249.221.157:8888 | CN | 2765 | 3 | 9/18 |
| http://123.115.236.45:8888 | CN | 2695 | 3 | 10/13 |
| http://222.128.176.152:8888 | CN | 4177 | 3 | 14/32 |
| http://209.14.115.9:999 | CO | 2025 | 3 | 15/67 |
| http://34.105.252.3:3128 | GB | 805 | 3 | 63/112 |
| http://43.198.78.37:6969 | HK | 3177 | 3 | 4/26 |
| http://36.67.165.163:8080 | ID | 4365 | 3 | 13/70 |
| http://43.247.33.182:8080 | ID | 5410 | 3 | 12/61 |
| http://103.151.23.89:8082 | ID | 5083 | 3 | 45/128 |
| http://103.153.149.59:8034 | ID | 2973 | 3 | 30/143 |
| http://103.159.96.158:3127 | ID | 6096 | 3 | 52/214 |
| http://103.166.159.93:8080 | ID | 5668 | 3 | 9/48 |
| http://103.170.96.192:8181 | ID | 5392 | 3 | 14/61 |
| http://103.172.70.195:1111 | ID | 2471 | 3 | 16/62 |
| http://103.176.96.32:8082 | ID | 5806 | 3 | 58/223 |
| http://103.176.96.92:8082 | ID | 4942 | 3 | 11/27 |
| http://103.179.252.16:3128 | ID | 6422 | 3 | 11/49 |
| http://160.191.130.131:8080 | ID | 7603 | 3 | 20/70 |
| http://203.175.103.193:8080 | ID | 5066 | 3 | 29/83 |
| http://38.59.138.49:8080 | MX | 880 | 3 | 13/48 |
| http://38.194.246.34:999 | MX | 6971 | 3 | 124/221 |
| http://45.174.241.173:999 | MX | 3691 | 3 | 22/46 |
| http://124.83.118.108:8082 | PH | 1214 | 3 | 11/23 |
| http://13.215.184.250:3128 | SG | 5060 | 3 | 51/116 |
| http://1.4.141.10:80 | TH | 7893 | 3 | 18/65 |
