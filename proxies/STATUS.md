# Proxy status

Generated 2026-12-02T11:34:06Z by `harvest.py`.

- **978** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3238** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24611** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 93/600 (16%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2789 |
| socks5 | 423 |
| socks4 | 26 |

| country | entries |
|---|---|
| ID | 840 |
| ?? | 294 |
| CO | 150 |
| PH | 150 |
| MX | 119 |
| NL | 93 |
| TH | 93 |
| US | 92 |
| CN | 90 |
| BR | 84 |
| RU | 83 |
| IN | 80 |
| PK | 80 |
| VE | 76 |
| TR | 72 |
| BD | 69 |
| EC | 49 |
| VN | 44 |
| DE | 42 |
| AR | 41 |
| DO | 36 |
| ZA | 36 |
| EG | 34 |
| SG | 29 |
| PE | 24 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 3 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-02 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 36 | 2026-12-02 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 82 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 171 | 171 | 32 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 220 | 220 | 48 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 104 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 266 | 266 | 96 | 2026-12-02 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-02 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 440 | 440 | 128 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 460 | 460 | 312 | 2026-12-02 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-02 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-02 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 853 | 853 | 175 | 2026-12-02 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1224 | 1224 | 79 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1114 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1770 | 1770 | 204 | 2026-12-02 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2071 | 2071 | 696 | 2026-12-02 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2125 | 2125 | 1185 | 2026-12-02 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 5935 | 5935 | 4803 | 2026-12-02 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13265 | 13265 | 2495 | 2026-12-02 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2363 | 96 | 206/225 |
| http://130.110.103.245:3128 | SA | 1336 | 71 | 207/225 |
| http://45.155.226.177:3128 | HK | 2042 | 34 | 39/41 |
| http://20.98.234.24:8080 | US | 464 | 29 | 29/29 |
| http://103.237.102.191:11111 | DE | 1312 | 28 | 212/225 |
| http://45.135.95.185:3128 | RU | 1642 | 23 | 23/23 |
| http://129.153.97.250:9443 | US | 1393 | 17 | 17/17 |
| http://45.65.137.218:999 | CO | 1824 | 15 | 102/190 |
| http://172.104.210.252:1080 | US | 388 | 13 | 13/13 |
| http://43.155.62.157:443 | HK | 3218 | 10 | 107/128 |
| http://103.130.61.61:8081 | ID | 7820 | 9 | 187/225 |
| http://15.229.149.81:1080 | BR | 2193 | 8 | 74/127 |
| http://15.229.149.81:3128 | BR | 5423 | 8 | 91/135 |
| http://201.28.86.18:61804 | BR | 3789 | 8 | 34/46 |
| http://102.244.78.61:8087 | CM | 1528 | 8 | 86/115 |
| http://154.59.56.72:999 | VE | 3280 | 8 | 137/184 |
| socks5://45.194.33.12:30001 | HK | 1080 | 8 | 47/101 |
| socks5://45.194.33.12:30002 | HK | 4635 | 8 | 45/69 |
| http://91.134.141.4:3128 | FR | 830 | 7 | 20/27 |
| http://141.94.22.37:3128 | FR | 837 | 7 | 38/41 |
| http://38.47.185.111:443 | ID | 6657 | 7 | 7/7 |
| http://38.7.23.105:999 | MX | 6918 | 7 | 15/30 |
| http://45.186.6.104:3128 | EC | 942 | 6 | 192/203 |
| http://177.234.217.93:999 | EC | 2772 | 6 | 61/84 |
| http://45.240.232.62:8080 | EG | 5459 | 6 | 91/211 |
| socks5://123.58.219.171:10808 | HK | 1922 | 6 | 166/225 |
| http://157.100.63.247:999 | EC | 2485 | 5 | 14/22 |
| http://104.168.132.240:3128 | US | 1456 | 5 | 5/5 |
| socks5://184.107.141.142:1080 | CA | 2992 | 5 | 5/5 |
| socks5://64.62.182.172:1080 | US | 3208 | 5 | 8/16 |
| http://18.230.23.72:25761 | BR | 2378 | 4 | 59/185 |
| http://45.161.128.36:8080 | BR | 4468 | 4 | 9/24 |
| http://114.244.208.65:8888 | CN | 3560 | 4 | 11/13 |
| http://114.246.207.179:8888 | CN | 1744 | 4 | 16/27 |
| http://123.115.236.45:8888 | CN | 4601 | 4 | 7/8 |
| http://177.234.217.91:999 | EC | 1928 | 4 | 7/11 |
| http://41.65.103.168:8080 | EG | 4657 | 4 | 27/55 |
| http://45.245.208.180:8080 | EG | 1470 | 4 | 70/98 |
| http://197.164.101.11:1981 | EG | 6735 | 4 | 21/42 |
| http://213.171.212.110:8080 | GB | 3895 | 4 | 6/9 |
| http://103.125.174.83:8080 | ID | 7686 | 4 | 24/86 |
| http://103.147.135.32:8082 | ID | 1782 | 4 | 15/25 |
| http://51.17.99.116:40013 | IL | 2388 | 4 | 44/113 |
| http://45.194.41.231:8080 | IN | 1363 | 4 | 42/172 |
| http://128.199.121.61:9090 | SG | 947 | 4 | 114/145 |
| http://34.43.46.91:443 | US | 4697 | 4 | 208/225 |
| http://34.43.46.91:80 | US | 4702 | 4 | 217/225 |
| socks5://130.255.95.177:4080 | IQ | 2942 | 4 | 30/115 |
| socks5://103.17.215.9:20021 | KH | 2336 | 4 | 4/4 |
| socks5://59.11.209.162:1080 | KR | 1140 | 4 | 15/17 |
| socks5://104.222.245.104:20000 | US | 347 | 4 | 4/4 |
| http://181.209.108.218:999 | AR | 5749 | 3 | 21/54 |
| http://16.26.208.68:18596 | AU | 3621 | 3 | 66/190 |
| http://213.169.33.12:8001 | BG | 6368 | 3 | 12/57 |
| http://191.160.36.7:8080 | BR | 4797 | 3 | 6/25 |
| http://200.126.94.179:999 | CL | 4764 | 3 | 16/50 |
| http://102.244.78.61:8080 | CM | 1573 | 3 | 90/114 |
| http://102.244.78.61:8082 | CM | 1604 | 3 | 89/114 |
| http://102.244.78.61:8083 | CM | 1546 | 3 | 90/113 |
| http://102.244.78.61:8084 | CM | 1548 | 3 | 85/113 |
| http://102.244.78.61:8088 | CM | 1554 | 3 | 86/113 |
| http://102.244.78.61:8089 | CM | 1561 | 3 | 86/113 |
| http://47.110.226.74:19991 | CN | 7884 | 3 | 96/223 |
| http://111.196.30.74:8888 | CN | 3139 | 3 | 36/74 |
| http://114.246.196.28:8888 | CN | 5083 | 3 | 7/21 |
| http://114.246.206.101:8888 | CN | 6571 | 3 | 8/19 |
| http://123.121.105.195:8888 | CN | 1502 | 3 | 5/9 |
| http://131.221.42.249:4040 | CO | 4136 | 3 | 12/24 |
| http://190.7.138.78:8080 | CO | 1898 | 3 | 65/154 |
| http://201.184.130.6:3128 | CO | 3985 | 3 | 9/45 |
| http://38.156.23.41:999 | DO | 6232 | 3 | 5/22 |
| http://84.36.141.180:1976 | EG | 6537 | 3 | 69/211 |
| http://15.217.214.40:56263 | ES | 2510 | 3 | 45/185 |
| http://45.5.117.77:999 | GT | 6133 | 3 | 18/48 |
| http://18.166.56.240:51400 | HK | 2774 | 3 | 20/59 |
| http://203.86.122.227:3128 | HK | 1959 | 3 | 3/3 |
| http://103.144.54.71:8082 | ID | 3546 | 3 | 61/161 |
| http://103.165.212.26:8080 | ID | 6862 | 3 | 35/182 |
| http://103.171.245.124:8090 | ID | 6075 | 3 | 16/62 |
| http://103.204.46.2:8090 | ID | 6209 | 3 | 17/101 |
| http://103.231.236.133:8182 | ID | 5906 | 3 | 42/171 |
| http://163.223.118.83:8087 | ID | 3997 | 3 | 15/47 |
| http://51.85.44.162:31819 | IL | 2333 | 3 | 47/77 |
| http://40.192.70.191:11223 | IN | 2545 | 3 | 24/69 |
| http://103.244.243.155:3128 | IN | 6522 | 3 | 3/3 |
| http://43.128.144.133:18080 | KR | 2264 | 3 | 3/3 |
| http://59.15.44.65:3128 | KR | 2827 | 3 | 3/3 |
| http://189.203.181.34:8080 | MX | 5245 | 3 | 40/201 |
| http://206.135.47.109:999 | MX | 4600 | 3 | 21/46 |
| http://203.177.217.222:8082 | PH | 2921 | 3 | 80/170 |
| http://95.165.97.185:8080 | RU | 7018 | 3 | 36/213 |
| http://193.124.33.31:2052 | RU | 1932 | 3 | 15/19 |
| http://146.190.80.158:9090 | SG | 1020 | 3 | 107/151 |
| http://167.99.74.174:9090 | SG | 960 | 3 | 127/185 |
| http://167.172.76.176:9090 | SG | 998 | 3 | 136/186 |
| http://1.20.101.19:443 | TH | 6874 | 3 | 27/92 |
| http://45.55.139.13:5533 | US | 678 | 3 | 3/3 |
| http://154.59.56.76:999 | VE | 4316 | 3 | 133/185 |
| socks5://183.60.148.6:20000 | CN | 6633 | 3 | 3/3 |
| socks5://79.137.207.45:1080 | DE | 995 | 3 | 3/3 |
