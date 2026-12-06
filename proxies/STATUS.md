# Proxy status

Generated 2026-12-06T01:14:06Z by `harvest.py`.

- **1048** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3244** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23710** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 80/600 (13%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2923 |
| socks5 | 313 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 997 |
| ?? | 217 |
| PH | 168 |
| CO | 145 |
| MX | 137 |
| TH | 93 |
| US | 93 |
| BR | 90 |
| VE | 88 |
| CN | 81 |
| RU | 76 |
| TR | 74 |
| IN | 67 |
| BD | 65 |
| EC | 59 |
| VN | 56 |
| DO | 49 |
| PK | 43 |
| AR | 42 |
| NL | 33 |
| PE | 33 |
| EG | 30 |
| CL | 26 |
| JP | 26 |
| DE | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 1 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 146 | 146 | 21 | 2026-12-06 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 46 | 2026-12-06 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 74 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 160 | 160 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 196 | 196 | 12 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 281 | 281 | 191 | 2026-12-06 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 298 | 298 | 98 | 2026-12-06 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-06 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-06 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-06 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 964 | 964 | 162 | 2026-12-06 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1431 | 1431 | 145 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1145 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1721 | 1721 | 158 | 2026-12-06 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1582 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2011 | 2011 | 701 | 2026-12-06 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2055 | 2055 | 1289 | 2026-12-06 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6039 | 6039 | 4827 | 2026-12-06 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11710 | 11710 | 1738 | 2026-12-06 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1284 | 103 | 213/232 |
| http://45.155.226.177:3128 | HK | 1541 | 41 | 46/48 |
| http://20.98.234.24:8080 | US | 235 | 36 | 36/36 |
| http://45.135.95.185:3128 | RU | 4754 | 30 | 30/30 |
| http://43.155.62.157:443 | HK | 2186 | 17 | 114/135 |
| http://15.229.149.81:1080 | BR | 3082 | 15 | 81/134 |
| http://15.229.149.81:3128 | BR | 3177 | 15 | 98/142 |
| http://141.94.22.37:3128 | FR | 606 | 14 | 45/48 |
| http://45.186.6.104:3128 | EC | 780 | 13 | 199/210 |
| socks5://123.58.219.171:10808 | HK | 1434 | 13 | 173/232 |
| http://203.86.122.227:3128 | HK | 2300 | 10 | 10/10 |
| http://77.238.247.132:3128 | NL | 1308 | 9 | 15/24 |
| http://4.144.146.21:80 | SG | 1095 | 9 | 114/124 |
| http://158.247.125.5:9443 | CO | 4593 | 8 | 26/27 |
| http://190.12.150.244:999 | EC | 2596 | 8 | 173/228 |
| socks5://101.36.104.46:10808 | JP | 2919 | 8 | 190/232 |
| http://177.234.217.92:999 | EC | 1410 | 7 | 56/81 |
| http://213.131.85.27:1981 | EG | 1072 | 7 | 7/7 |
| http://144.79.136.157:8181 | ID | 3694 | 7 | 7/7 |
| http://20.235.56.94:8080 | IN | 1223 | 7 | 17/18 |
| http://163.227.146.38:8080 | ID | 3657 | 6 | 70/232 |
| http://137.31.54.52:80 | US | 408 | 6 | 7/12 |
| http://137.31.54.52:9443 | US | 356 | 6 | 7/12 |
| http://137.31.54.52:9480 | US | 391 | 6 | 7/12 |
| http://185.40.7.196:80 | ?? | 7767 | 5 | 5/5 |
| socks5://103.88.234.239:40011 | ?? | 2985 | 5 | 5/5 |
| http://102.244.78.61:8082 | CM | 1319 | 4 | 94/121 |
| http://123.113.149.18:8888 | CN | 4070 | 4 | 14/22 |
| http://123.121.105.195:8888 | CN | 2627 | 4 | 11/16 |
| http://45.65.137.218:999 | CO | 1902 | 4 | 108/197 |
| http://177.234.217.84:999 | EC | 5662 | 4 | 47/79 |
| http://200.24.153.151:999 | EC | 6221 | 4 | 32/214 |
| http://38.183.146.163:8080 | ID | 6173 | 4 | 45/205 |
| http://103.179.218.5:8080 | ID | 7946 | 4 | 21/70 |
| http://139.255.33.242:8080 | ID | 2225 | 4 | 9/67 |
| http://160.22.45.22:8097 | ID | 3799 | 4 | 12/32 |
| http://163.227.252.3:8080 | ID | 4003 | 4 | 21/63 |
| http://122.3.132.132:8082 | PH | 3629 | 4 | 30/168 |
| http://193.124.33.31:2052 | RU | 2256 | 4 | 20/26 |
| http://164.52.11.194:18080 | TW | 4769 | 4 | 60/185 |
| http://34.43.46.91:443 | US | 2779 | 4 | 213/232 |
| http://70.61.188.34:3128 | US | 497 | 4 | 7/13 |
| http://173.205.202.241:8181 | US | 1168 | 4 | 38/133 |
| http://103.81.86.170:8888 | VN | 4972 | 4 | 16/24 |
| http://104.168.132.246:3128 | ?? | 2772 | 4 | 4/4 |
| http://206.189.77.238:3128 | ?? | 428 | 4 | 4/4 |
| socks5://91.107.179.68:10809 | DE | 982 | 4 | 89/165 |
| socks5://203.89.25.35:1080 | ID | 1663 | 4 | 13/31 |
| socks5://103.248.228.166:5555 | SG | 1312 | 4 | 16/35 |
| socks5://84.205.229.213:8080 | ?? | 2799 | 4 | 4/4 |
| http://190.123.83.137:999 | AR | 3500 | 3 | 56/69 |
| http://103.148.83.110:8889 | BD | 4185 | 3 | 58/230 |
| http://187.103.105.20:8085 | BR | 7306 | 3 | 17/49 |
| http://201.28.86.18:61804 | BR | 7355 | 3 | 39/53 |
| http://35.183.78.223:58093 | CA | 2113 | 3 | 50/130 |
| http://190.102.233.100:999 | CL | 7610 | 3 | 35/209 |
| http://179.1.213.233:999 | CO | 4769 | 3 | 17/64 |
| http://177.234.217.43:999 | EC | 6957 | 3 | 80/205 |
| http://213.131.85.27:1976 | EG | 1025 | 3 | 7/8 |
| http://36.89.90.97:3128 | ID | 2675 | 3 | 22/94 |
| http://103.38.104.199:8080 | ID | 3766 | 3 | 24/65 |
| http://103.54.171.46:8080 | ID | 6075 | 3 | 35/113 |
| http://103.56.80.59:8080 | ID | 7872 | 3 | 5/14 |
| http://103.113.3.25:8080 | ID | 6260 | 3 | 4/13 |
| http://103.168.169.168:8080 | ID | 4663 | 3 | 6/27 |
| http://103.175.238.206:8082 | ID | 5708 | 3 | 43/169 |
| http://103.229.14.82:8080 | ID | 6673 | 3 | 15/72 |
| http://103.255.109.166:8082 | ID | 2453 | 3 | 18/32 |
| http://160.22.198.19:8082 | ID | 6891 | 3 | 35/87 |
| http://210.79.146.82:8085 | ID | 4679 | 3 | 26/135 |
| http://103.41.97.225:83 | IN | 4386 | 3 | 29/145 |
| http://103.147.250.250:83 | IN | 5735 | 3 | 13/70 |
| http://103.244.243.155:3128 | IN | 4688 | 3 | 7/10 |
| http://111.125.242.34:1111 | IN | 7939 | 3 | 12/71 |
| http://180.34.95.17:8080 | JP | 1787 | 3 | 6/9 |
| http://102.215.79.121:8080 | KE | 5766 | 3 | 10/43 |
| http://49.156.44.114:8080 | KH | 1511 | 3 | 7/14 |
| http://38.56.251.27:999 | MX | 4666 | 3 | 22/63 |
| http://45.174.175.27:999 | MX | 5773 | 3 | 57/194 |
| http://89.45.209.141:8080 | MX | 7869 | 3 | 23/70 |
| http://131.196.246.4:999 | MX | 5985 | 3 | 45/174 |
| http://206.135.47.108:999 | MX | 7314 | 3 | 50/100 |
| http://180.190.80.43:5050 | PH | 5014 | 3 | 8/32 |
| http://180.191.125.45:8081 | PH | 5214 | 3 | 5/9 |
| http://103.217.179.216:8080 | PK | 3542 | 3 | 37/204 |
| http://103.253.18.6:8080 | PK | 2713 | 3 | 29/142 |
| http://182.176.164.41:8080 | PK | 5227 | 3 | 30/143 |
| http://185.238.238.169:58080 | PL | 2718 | 3 | 78/154 |
| http://23.173.160.140:8080 | PR | 7210 | 3 | 6/9 |
| http://82.41.42.113:8080 | SG | 6876 | 3 | 12/65 |
| http://201.4.68.250:8080 | TR | 5228 | 3 | 9/35 |
| http://93.171.218.52:8080 | UA | 5833 | 3 | 26/94 |
| http://34.43.46.91:80 | US | 2775 | 3 | 223/232 |
| http://104.168.133.113:3128 | US | 6548 | 3 | 8/12 |
| http://38.76.138.129:999 | VE | 3678 | 3 | 51/230 |
| http://154.59.56.72:999 | VE | 4476 | 3 | 142/191 |
| http://161.22.33.80:999 | VE | 5428 | 3 | 30/118 |
| http://190.97.249.30:999 | VE | 2367 | 3 | 20/60 |
| http://191.97.19.82:999 | VE | 5225 | 3 | 13/44 |
| http://118.69.182.184:8082 | VN | 6275 | 3 | 19/60 |
