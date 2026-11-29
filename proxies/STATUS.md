# Proxy status

Generated 2026-11-29T00:49:07Z by `harvest.py`.

- **1370** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3240** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25091** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 113/600 (19%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2815 |
| socks5 | 405 |
| socks4 | 20 |

| country | entries |
|---|---|
| ID | 800 |
| ?? | 245 |
| PH | 153 |
| CO | 136 |
| NL | 134 |
| US | 125 |
| MX | 121 |
| BR | 96 |
| CN | 89 |
| PK | 82 |
| VE | 82 |
| IN | 81 |
| RU | 75 |
| TH | 74 |
| BD | 73 |
| TR | 71 |
| AR | 49 |
| EC | 49 |
| DO | 46 |
| DE | 37 |
| EG | 31 |
| KE | 30 |
| VN | 28 |
| PE | 27 |
| ZA | 27 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 2 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 79 | 2026-11-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 36 | 2026-11-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 70 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 223 | 223 | 48 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 236 | 236 | 22 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 300 | 300 | 49 | 2026-11-29 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 175 | 2026-11-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 526 | 526 | 124 | 2026-11-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 526 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 604 | 604 | 396 | 2026-11-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 446 | 2026-11-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1179 | 1179 | 182 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1123 | 2026-11-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1579 | 2026-11-29 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1829 | 1829 | 145 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2247 | 2247 | 178 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2523 | 2523 | 1636 | 2026-11-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2603 | 2603 | 753 | 2026-11-29 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5834 | 5834 | 4656 | 2026-11-29 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12321 | 12321 | 1855 | 2026-11-29 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 911 | 91 | 201/220 |
| http://130.110.103.245:3128 | SA | 1297 | 66 | 202/220 |
| http://45.155.226.177:3128 | HK | 557 | 29 | 34/36 |
| http://4.144.146.21:80 | SG | 1035 | 27 | 103/112 |
| http://34.43.46.91:80 | US | 305 | 25 | 213/220 |
| http://189.51.168.164:999 | MX | 1114 | 24 | 52/56 |
| http://20.98.234.24:8080 | US | 240 | 24 | 24/24 |
| socks5://69.55.49.177:38182 | US | 545 | 24 | 64/75 |
| http://103.237.102.191:11111 | DE | 671 | 23 | 207/220 |
| http://45.135.95.185:3128 | RU | 2429 | 18 | 18/18 |
| http://103.163.80.181:8085 | ID | 1386 | 16 | 16/16 |
| http://50.238.106.26:3128 | US | 251 | 16 | 16/16 |
| http://158.247.125.5:9443 | CO | 7760 | 15 | 15/15 |
| http://34.43.46.91:443 | US | 328 | 15 | 204/220 |
| http://216.125.18.67:3128 | US | 544 | 15 | 15/15 |
| http://185.191.239.248:3128 | CH | 892 | 13 | 156/219 |
| http://102.244.78.61:8083 | CM | 1349 | 12 | 86/108 |
| http://45.65.138.48:999 | CO | 914 | 12 | 117/220 |
| http://129.153.97.250:9443 | US | 345 | 12 | 12/12 |
| http://103.81.86.170:8888 | VN | 5912 | 12 | 12/12 |
| http://190.12.150.244:999 | EC | 1062 | 11 | 162/216 |
| http://128.199.116.219:9090 | SG | 1041 | 11 | 109/139 |
| http://45.65.137.218:999 | CO | 747 | 10 | 97/185 |
| http://123.115.143.194:8888 | CN | 1747 | 9 | 13/19 |
| http://198.244.254.77:3128 | GB | 3059 | 8 | 84/104 |
| http://103.172.70.27:9090 | ID | 4257 | 8 | 14/34 |
| http://128.199.121.61:9090 | SG | 1024 | 8 | 110/140 |
| socks5://193.218.118.128:1080 | UA | 5819 | 8 | 56/76 |
| socks5://172.104.210.252:1080 | US | 297 | 8 | 8/8 |
| http://185.238.236.226:58080 | PL | 944 | 7 | 76/142 |
| http://45.185.163.111:999 | EC | 5591 | 6 | 26/40 |
| http://51.17.99.116:37158 | IL | 2806 | 6 | 41/106 |
| http://20.235.56.94:8080 | IN | 1219 | 6 | 6/6 |
| http://185.238.238.49:58080 | PL | 2822 | 6 | 90/214 |
| http://178.185.231.196:3128 | RU | 1050 | 6 | 6/6 |
| http://167.99.74.174:9090 | SG | 1039 | 6 | 123/180 |
| http://154.59.56.73:999 | VE | 2725 | 6 | 134/192 |
| http://181.233.161.50:999 | VE | 6460 | 6 | 56/198 |
| http://45.187.105.196:8080 | BR | 6778 | 5 | 36/169 |
| http://16.52.81.236:30468 | CA | 1506 | 5 | 32/132 |
| http://102.244.78.61:8084 | CM | 1332 | 5 | 82/108 |
| http://102.244.78.61:8086 | CM | 1319 | 5 | 80/108 |
| http://102.244.78.61:8088 | CM | 1314 | 5 | 83/108 |
| http://114.246.201.27:8888 | CN | 1619 | 5 | 13/22 |
| http://123.121.122.125:8888 | CN | 1606 | 5 | 29/43 |
| http://43.155.62.157:443 | HK | 6938 | 5 | 102/123 |
| http://52.128.238.98:18080 | HK | 452 | 5 | 28/35 |
| http://110.76.147.26:1111 | ID | 4551 | 5 | 42/220 |
| http://43.202.114.177:7428 | KR | 2611 | 5 | 61/134 |
| http://189.51.168.165:999 | MX | 5124 | 5 | 118/132 |
| http://68.183.226.190:9090 | SG | 1033 | 5 | 18/28 |
| socks5://149.40.242.118:1080 | PK | 7459 | 5 | 24/88 |
| http://35.183.78.223:6666 | CA | 4757 | 4 | 33/116 |
| http://114.246.192.168:8888 | CN | 5216 | 4 | 9/21 |
| http://103.130.61.61:8081 | ID | 1532 | 4 | 182/220 |
| http://103.180.123.103:8090 | ID | 7279 | 4 | 29/180 |
| http://103.217.219.51:1111 | ID | 2255 | 4 | 7/11 |
| http://121.101.132.38:8090 | ID | 4120 | 4 | 11/18 |
| http://160.22.134.77:1111 | ID | 3392 | 4 | 28/126 |
| http://206.135.47.110:999 | MX | 3353 | 4 | 49/91 |
| http://58.69.250.43:8082 | PH | 4787 | 4 | 17/47 |
| http://45.170.131.218:999 | PY | 3633 | 4 | 27/128 |
| http://193.124.33.31:2052 | RU | 941 | 4 | 12/14 |
| http://62.122.207.173:8080 | ?? | 5693 | 4 | 4/4 |
| http://123.121.116.218:8888 | ?? | 1668 | 4 | 4/4 |
| http://123.121.134.152:8888 | ?? | 6249 | 4 | 4/4 |
| http://163.223.118.99:8087 | ?? | 3107 | 4 | 4/4 |
| http://190.43.92.34:999 | ?? | 6749 | 4 | 4/4 |
| socks5://101.36.104.239:10808 | JP | 1251 | 4 | 179/220 |
| socks5://37.18.73.60:5566 | RU | 1437 | 4 | 61/117 |
| socks5://195.9.192.50:1080 | ?? | 3542 | 4 | 4/4 |
| http://201.190.178.191:8080 | AR | 4329 | 3 | 48/153 |
| http://3.26.199.107:1234 | AU | 5749 | 3 | 41/133 |
| http://16.26.208.68:1256 | AU | 3604 | 3 | 38/160 |
| http://15.229.149.81:1080 | BR | 3779 | 3 | 69/122 |
| http://15.229.149.81:3128 | BR | 3738 | 3 | 86/130 |
| http://201.20.79.182:8088 | BR | 7618 | 3 | 4/6 |
| http://201.28.86.18:61804 | BR | 3348 | 3 | 29/41 |
| http://40.177.104.199:38213 | CA | 2621 | 3 | 39/142 |
| http://102.244.78.61:8080 | CM | 1342 | 3 | 87/109 |
| http://102.244.78.61:8082 | CM | 1334 | 3 | 85/109 |
| http://102.244.78.61:8085 | CM | 1341 | 3 | 83/110 |
| http://102.244.78.61:8087 | CM | 1307 | 3 | 81/110 |
| http://102.244.78.61:8089 | CM | 1314 | 3 | 83/108 |
| http://102.244.78.61:8090 | CM | 1365 | 3 | 85/112 |
| http://111.196.30.74:8888 | CN | 1635 | 3 | 32/69 |
| http://114.244.208.65:8888 | CN | 4963 | 3 | 7/8 |
| http://114.246.197.252:8888 | CN | 1851 | 3 | 46/139 |
| http://114.249.208.142:8888 | CN | 2982 | 3 | 7/12 |
| http://114.249.226.144:8888 | CN | 6879 | 3 | 10/16 |
| http://114.249.233.219:8888 | CN | 2943 | 3 | 8/13 |
| http://114.253.67.30:8888 | CN | 2719 | 3 | 12/19 |
| http://221.202.27.194:10807 | CN | 3684 | 3 | 5/6 |
| http://181.79.95.65:999 | CO | 3642 | 3 | 28/67 |
| http://181.129.158.133:999 | CO | 1514 | 3 | 9/30 |
| http://186.96.111.214:999 | CO | 6483 | 3 | 108/209 |
| http://38.188.247.12:999 | DO | 2334 | 3 | 15/63 |
| http://177.234.217.44:999 | EC | 3736 | 3 | 52/120 |
| http://181.78.195.137:999 | EC | 3747 | 3 | 88/220 |
| http://196.204.26.243:1976 | EG | 6480 | 3 | 49/148 |
