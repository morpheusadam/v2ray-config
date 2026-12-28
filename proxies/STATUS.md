# Proxy status

Generated 2026-12-28T23:37:05Z by `harvest.py`.

- **1359** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3004** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25496** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 132/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2597 |
| socks5 | 400 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 880 |
| PH | 154 |
| CO | 127 |
| MX | 127 |
| TH | 99 |
| US | 96 |
| BR | 93 |
| VE | 85 |
| IN | 84 |
| BD | 82 |
| TR | 68 |
| ?? | 63 |
| RU | 62 |
| UA | 51 |
| EC | 50 |
| CN | 48 |
| PE | 47 |
| KE | 38 |
| PK | 36 |
| AR | 35 |
| ZA | 34 |
| VN | 33 |
| DO | 32 |
| CL | 30 |
| JP | 29 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 1 | 2026-12-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 81 | 81 | 14 | 2026-12-28 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-28 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 122 | 122 | 33 | 2026-12-28 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 56 | 2026-12-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 161 | 161 | 20 | 2026-12-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 338 | 338 | 199 | 2026-12-28 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 466 | 466 | 13 | 2026-12-28 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-28 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-28 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 631 | 631 | 174 | 2026-12-28 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 918 | 918 | 171 | 2026-12-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1129 | 2026-12-28 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1581 | 2026-12-28 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1898 | 1898 | 0 | 2026-12-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2299 | 2299 | 156 | 2026-12-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2586 | 2579 | 630 | 2026-12-28 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2897 | 2890 | 1804 | 2026-12-28 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7842 | 7842 | 6028 | 2026-12-28 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13668 | 13661 | 1849 | 2026-12-28 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 801 | 37 | 88/93 |
| http://176.111.37.5:39811 | HK | 1064 | 22 | 257/277 |
| http://78.14.19.3:3128 | MX | 1239 | 14 | 94/237 |
| http://43.212.249.212:3128 | TW | 2321 | 13 | 13/13 |
| socks5://57.128.231.218:1005 | PL | 5399 | 12 | 14/23 |
| socks5://57.128.231.218:1006 | PL | 6691 | 12 | 13/21 |
| socks5://57.128.231.218:1008 | PL | 3701 | 12 | 13/21 |
| socks5://57.128.231.218:1009 | PL | 5974 | 12 | 14/22 |
| http://52.74.26.202:8080 | SG | 1007 | 11 | 11/11 |
| http://42.96.12.16:55555 | VN | 1592 | 11 | 11/11 |
| http://52.195.147.51:3128 | JP | 2751 | 10 | 96/241 |
| http://43.202.114.177:7428 | KR | 4798 | 10 | 101/191 |
| http://35.43.246.3:28152 | ES | 1344 | 8 | 36/92 |
| http://43.216.197.62:26130 | MY | 2758 | 8 | 100/245 |
| http://190.188.131.87:8080 | AR | 6786 | 7 | 59/191 |
| http://35.183.78.223:58093 | CA | 1789 | 7 | 86/175 |
| http://15.232.45.244:3127 | ID | 2707 | 7 | 82/237 |
| http://43.213.46.8:1080 | TW | 3315 | 7 | 7/7 |
| http://43.213.46.8:3128 | TW | 2111 | 7 | 7/7 |
| http://43.213.79.120:3128 | TW | 2623 | 7 | 7/7 |
| http://3.26.199.107:1234 | AU | 2799 | 6 | 81/190 |
| http://3.26.199.107:9904 | AU | 3387 | 6 | 71/187 |
| http://181.78.95.217:999 | PY | 5436 | 6 | 9/11 |
| http://3.106.248.225:5984 | AU | 2042 | 5 | 5/5 |
| http://177.66.42.70:999 | BR | 4634 | 5 | 13/59 |
| http://131.221.42.249:4040 | CO | 3647 | 5 | 36/76 |
| http://186.180.66.138:8080 | CO | 3169 | 5 | 7/8 |
| http://103.130.61.61:8081 | ID | 2809 | 5 | 221/277 |
| http://116.80.49.185:6000 | JP | 1724 | 5 | 5/5 |
| http://107.189.11.28:8443 | LU | 718 | 5 | 5/5 |
| http://78.12.136.220:54515 | MX | 7408 | 5 | 58/187 |
| http://56.228.13.15:443 | SE | 1467 | 5 | 83/191 |
| http://56.228.13.15:56343 | SE | 1119 | 5 | 64/175 |
| http://89.43.135.182:8085 | SY | 2439 | 5 | 20/95 |
| http://43.212.249.212:80 | TW | 2126 | 5 | 5/5 |
| http://161.22.32.31:8080 | VE | 4516 | 5 | 80/155 |
| http://103.82.20.76:8080 | VN | 1413 | 5 | 79/275 |
| http://13.245.183.150:8182 | ZA | 3770 | 5 | 100/245 |
| http://3.106.248.225:19708 | AU | 3112 | 4 | 4/4 |
| http://13.239.253.213:3128 | AU | 2270 | 4 | 96/242 |
| http://103.187.136.9:3838 | BD | 3196 | 4 | 7/11 |
| http://190.60.60.37:8080 | CO | 5454 | 4 | 33/149 |
| http://191.102.72.74:8080 | CO | 1423 | 4 | 9/11 |
| http://45.224.23.237:999 | EC | 5730 | 4 | 9/12 |
| http://177.234.217.44:999 | EC | 3402 | 4 | 79/177 |
| http://62.193.118.60:1981 | EG | 1077 | 4 | 4/4 |
| http://35.43.246.3:31071 | ES | 1226 | 4 | 26/91 |
| http://51.85.44.162:31819 | IL | 5168 | 4 | 88/129 |
| http://78.12.246.254:44294 | MX | 1113 | 4 | 6/7 |
| http://206.135.47.106:999 | MX | 2662 | 4 | 50/130 |
| http://170.245.132.85:999 | PY | 3717 | 4 | 6/8 |
| http://47.129.105.10:6147 | SG | 3357 | 4 | 85/194 |
| http://43.213.79.120:57985 | TW | 2194 | 4 | 4/4 |
| http://3.231.160.150:7089 | US | 4093 | 4 | 64/241 |
| http://54.198.140.56:4562 | US | 1448 | 4 | 66/176 |
| http://154.59.56.74:999 | VE | 3703 | 4 | 165/240 |
| http://13.239.253.213:29050 | AU | 2622 | 3 | 70/189 |
| http://16.26.208.68:18596 | AU | 4431 | 3 | 104/242 |
| http://16.51.5.77:58605 | AU | 3541 | 3 | 89/241 |
| http://210.8.69.106:808 | AU | 6763 | 3 | 6/8 |
| http://177.234.217.93:999 | EC | 1445 | 3 | 93/136 |
| http://35.43.85.195:443 | ES | 1600 | 3 | 43/93 |
| http://102.164.252.150:8080 | GQ | 6631 | 3 | 97/236 |
| http://38.211.24.58:8080 | ID | 5371 | 3 | 31/108 |
| http://103.120.40.114:8080 | ID | 2447 | 3 | 13/22 |
| http://103.122.64.156:8080 | ID | 6871 | 3 | 52/219 |
| http://103.125.212.29:8080 | ID | 3795 | 3 | 13/51 |
| http://103.163.103.213:8080 | ID | 3751 | 3 | 4/14 |
| http://103.166.11.26:2021 | ID | 6091 | 3 | 17/100 |
| http://103.175.236.180:8382 | ID | 2389 | 3 | 71/263 |
| http://103.176.96.113:8082 | ID | 3191 | 3 | 38/118 |
| http://103.177.153.42:8080 | ID | 4996 | 3 | 44/260 |
| http://111.95.160.233:8080 | ID | 6345 | 3 | 6/20 |
| http://51.16.4.39:1461 | IL | 3624 | 3 | 86/261 |
| http://13.208.246.143:46557 | JP | 3682 | 3 | 87/237 |
| http://43.207.113.167:4921 | JP | 1615 | 3 | 72/228 |
| http://43.207.113.167:7579 | JP | 1549 | 3 | 82/229 |
| http://116.80.48.76:6000 | JP | 1728 | 3 | 4/5 |
| http://78.12.246.254:30083 | MX | 1030 | 3 | 5/7 |
| http://187.62.106.161:999 | MX | 1747 | 3 | 19/107 |
| http://206.135.47.109:999 | MX | 5850 | 3 | 42/98 |
| http://77.238.247.132:3128 | NL | 6485 | 3 | 25/69 |
| http://45.5.57.58:999 | PE | 2226 | 3 | 4/10 |
| http://180.191.137.49:8080 | PH | 4314 | 3 | 50/219 |
| http://180.191.229.218:8080 | PH | 6639 | 3 | 14/75 |
| http://47.129.105.10:56945 | SG | 3169 | 3 | 71/194 |
| http://195.5.168.195:8080 | SY | 7951 | 3 | 21/90 |
| http://125.26.23.50:3128 | TH | 3655 | 3 | 3/3 |
| http://43.213.27.38:12379 | TW | 1944 | 3 | 4/5 |
| http://43.213.27.38:3128 | TW | 1853 | 3 | 4/6 |
| http://43.213.58.211:1111 | TW | 2065 | 3 | 3/3 |
| http://43.213.58.211:18538 | TW | 2638 | 3 | 3/3 |
| http://195.226.213.251:8888 | UA | 3434 | 3 | 116/271 |
| http://18.217.248.118:8000 | US | 889 | 3 | 49/116 |
| http://23.177.184.175:3128 | US | 1915 | 3 | 44/129 |
| http://44.200.234.67:17046 | US | 846 | 3 | 73/237 |
| http://154.26.238.196:80 | US | 1237 | 3 | 4/5 |
| http://195.158.8.123:3128 | UZ | 2595 | 3 | 181/275 |
| http://38.76.138.129:999 | VE | 1214 | 3 | 63/275 |
| http://38.172.160.16:999 | VE | 2414 | 3 | 134/228 |
