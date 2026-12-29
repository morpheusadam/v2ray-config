# Proxy status

Generated 2026-12-29T01:35:41Z by `harvest.py`.

- **1177** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2814** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25483** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 99/600 (16%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2420 |
| socks5 | 388 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 823 |
| PH | 139 |
| MX | 128 |
| CO | 123 |
| US | 101 |
| TH | 100 |
| IN | 87 |
| VE | 86 |
| BR | 83 |
| BD | 81 |
| TR | 67 |
| RU | 55 |
| EC | 47 |
| KE | 45 |
| UA | 44 |
| CN | 40 |
| PK | 37 |
| VN | 37 |
| ZA | 37 |
| PE | 36 |
| DO | 33 |
| AR | 32 |
| CL | 32 |
| JP | 28 |
| EG | 27 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 1 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 89 | 89 | 7 | 2026-12-29 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 126 | 126 | 37 | 2026-12-29 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 54 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 204 | 204 | 24 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 241 | 241 | 4 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 360 | 360 | 204 | 2026-12-29 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 383 | 383 | 98 | 2026-12-29 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-29 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-29 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 453 | 2026-12-29 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1043 | 1043 | 194 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1136 | 2026-12-29 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2026-12-29 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1908 | 1908 | 120 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2299 | 2299 | 151 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2586 | 2579 | 630 | 2026-12-29 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2897 | 2890 | 1810 | 2026-12-29 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7842 | 7842 | 6066 | 2026-12-29 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13668 | 13661 | 1794 | 2026-12-29 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 1394 | 38 | 89/94 |
| http://176.111.37.5:39811 | HK | 710 | 23 | 258/278 |
| http://78.14.19.3:3128 | MX | 1565 | 15 | 95/238 |
| http://43.212.249.212:3128 | TW | 1846 | 14 | 14/14 |
| socks5://57.128.231.218:1006 | PL | 5231 | 13 | 14/22 |
| socks5://57.128.231.218:1008 | PL | 2875 | 13 | 14/22 |
| socks5://57.128.231.218:1009 | PL | 2646 | 13 | 15/23 |
| http://52.74.26.202:8080 | SG | 1198 | 12 | 12/12 |
| http://42.96.12.16:55555 | VN | 1716 | 12 | 12/12 |
| http://52.195.147.51:3128 | JP | 2914 | 11 | 97/242 |
| http://43.202.114.177:7428 | KR | 3352 | 11 | 102/192 |
| http://35.43.246.3:28152 | ES | 1078 | 9 | 37/93 |
| http://43.216.197.62:26130 | MY | 3046 | 9 | 101/246 |
| http://190.188.131.87:8080 | AR | 3968 | 8 | 60/192 |
| http://15.232.45.244:3127 | ID | 2597 | 8 | 83/238 |
| http://43.213.46.8:3128 | TW | 1879 | 8 | 8/8 |
| http://43.213.79.120:3128 | TW | 2173 | 8 | 8/8 |
| http://3.26.199.107:1234 | AU | 2963 | 7 | 82/191 |
| http://181.78.95.217:999 | PY | 1028 | 7 | 10/12 |
| http://131.221.42.249:4040 | CO | 1855 | 6 | 37/77 |
| http://103.130.61.61:8081 | ID | 2864 | 6 | 222/278 |
| http://116.80.49.185:6000 | JP | 5940 | 6 | 6/6 |
| http://107.189.11.28:8443 | LU | 602 | 6 | 6/6 |
| http://78.12.136.220:54515 | MX | 4292 | 6 | 59/188 |
| http://56.228.13.15:443 | SE | 984 | 6 | 84/192 |
| http://56.228.13.15:56343 | SE | 1086 | 6 | 65/176 |
| http://43.212.249.212:80 | TW | 2574 | 6 | 6/6 |
| http://103.82.20.76:8080 | VN | 1846 | 6 | 80/276 |
| http://13.245.183.150:8182 | ZA | 2666 | 6 | 101/246 |
| http://13.239.253.213:3128 | AU | 3599 | 5 | 97/243 |
| http://103.187.136.9:3838 | BD | 4595 | 5 | 8/12 |
| http://35.43.246.3:31071 | ES | 1051 | 5 | 27/92 |
| http://51.85.44.162:31819 | IL | 2513 | 5 | 89/130 |
| http://78.12.246.254:44294 | MX | 1316 | 5 | 7/8 |
| http://206.135.47.106:999 | MX | 5813 | 5 | 51/131 |
| http://170.245.132.85:999 | PY | 3204 | 5 | 7/9 |
| http://47.129.105.10:6147 | SG | 3574 | 5 | 86/195 |
| http://54.198.140.56:4562 | US | 718 | 5 | 67/177 |
| http://154.59.56.74:999 | VE | 7169 | 5 | 166/241 |
| http://13.239.253.213:29050 | AU | 4018 | 4 | 71/190 |
| http://16.51.5.77:58605 | AU | 3597 | 4 | 90/242 |
| http://35.43.85.195:443 | ES | 3181 | 4 | 44/94 |
| http://102.164.252.150:8080 | GQ | 3367 | 4 | 98/237 |
| http://51.16.4.39:1461 | IL | 7467 | 4 | 87/262 |
| http://13.208.246.143:46557 | JP | 5049 | 4 | 88/238 |
| http://43.207.113.167:4921 | JP | 1860 | 4 | 73/229 |
| http://43.207.113.167:7579 | JP | 2005 | 4 | 83/230 |
| http://116.80.48.76:6000 | JP | 2884 | 4 | 5/6 |
| http://78.12.246.254:30083 | MX | 1549 | 4 | 6/8 |
| http://206.135.47.109:999 | MX | 2839 | 4 | 43/99 |
| http://180.191.137.49:8080 | PH | 4979 | 4 | 51/220 |
| http://47.129.105.10:56945 | SG | 4231 | 4 | 72/195 |
| http://43.213.27.38:12379 | TW | 4130 | 4 | 5/6 |
| http://43.213.27.38:3128 | TW | 5823 | 4 | 5/7 |
| http://43.213.58.211:1111 | TW | 2460 | 4 | 4/4 |
| http://43.213.58.211:18538 | TW | 2547 | 4 | 4/4 |
| http://23.177.184.175:3128 | US | 6626 | 4 | 45/130 |
| http://195.158.8.123:3128 | UZ | 4487 | 4 | 182/276 |
| http://38.172.160.16:999 | VE | 2313 | 4 | 135/229 |
| socks5://57.128.231.218:1007 | PL | 6789 | 4 | 12/22 |
| http://45.232.0.2:8080 | AR | 1098 | 3 | 10/17 |
| http://190.123.83.137:999 | AR | 1805 | 3 | 85/115 |
| http://16.26.208.68:1256 | AU | 2369 | 3 | 66/218 |
| http://16.51.53.116:23517 | AU | 2692 | 3 | 90/194 |
| http://103.251.232.40:8090 | BD | 2067 | 3 | 5/14 |
| http://15.223.187.219:55865 | CA | 981 | 3 | 96/192 |
| http://16.174.124.173:4499 | CA | 7434 | 3 | 65/180 |
| http://114.246.206.34:8888 | CN | 2589 | 3 | 8/13 |
| http://200.10.30.5:8083 | CO | 4892 | 3 | 90/267 |
| http://38.50.165.122:999 | DO | 2558 | 3 | 67/266 |
| http://177.234.217.42:999 | EC | 7349 | 3 | 63/175 |
| http://62.193.118.60:1976 | EG | 1531 | 3 | 4/5 |
| http://15.232.45.244:38353 | ID | 2818 | 3 | 65/233 |
| http://103.84.231.155:8080 | ID | 2562 | 3 | 6/10 |
| http://103.124.138.149:8080 | ID | 6653 | 3 | 43/224 |
| http://103.130.61.60:8081 | ID | 1351 | 3 | 16/17 |
| http://103.147.134.97:8082 | ID | 4072 | 3 | 7/9 |
| http://103.158.210.7:8090 | ID | 3376 | 3 | 48/276 |
| http://103.178.171.113:8181 | ID | 1540 | 3 | 47/202 |
| http://162.4.154.22:8080 | ID | 4750 | 3 | 4/8 |
| http://163.223.117.211:7777 | ID | 6173 | 3 | 19/92 |
| http://81.90.144.171:9000 | IR | 3460 | 3 | 5/12 |
| http://52.195.147.51:5001 | JP | 2849 | 3 | 78/238 |
| http://140.238.32.108:3128 | JP | 1452 | 3 | 157/277 |
| http://13.209.65.136:18108 | KR | 3894 | 3 | 72/176 |
| http://41.254.48.190:1976 | LY | 3376 | 3 | 8/55 |
| http://206.135.47.107:999 | MX | 3962 | 3 | 72/148 |
| http://180.191.233.68:9090 | PH | 2658 | 3 | 41/254 |
| http://1.20.101.24:80 | TH | 2560 | 3 | 34/147 |
| http://182.52.113.101:80 | TH | 2560 | 3 | 28/118 |
| http://18.222.231.188:55985 | US | 3395 | 3 | 51/129 |
| http://34.229.190.39:32187 | US | 1018 | 3 | 19/73 |
| http://98.94.14.234:36508 | US | 1499 | 3 | 75/238 |
| http://165.154.162.73:8888 | US | 746 | 3 | 168/278 |
| http://222.252.97.26:8008 | VN | 3699 | 3 | 33/235 |
| http://13.245.161.189:51292 | ZA | 6391 | 3 | 85/238 |
| http://13.245.161.189:8095 | ZA | 3273 | 3 | 51/195 |
| socks5://170.82.230.106:1080 | BR | 3338 | 3 | 8/18 |
| socks5://223.25.109.146:8199 | ID | 5032 | 3 | 59/269 |
| socks5://36.37.224.122:1080 | KH | 2879 | 3 | 15/24 |
