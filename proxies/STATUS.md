# Proxy status

Generated 2026-12-09T00:17:19Z by `harvest.py`.

- **831** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2336** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23924** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 67/600 (11%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2097 |
| socks5 | 237 |
| socks4 | 2 |

| country | entries |
|---|---|
| ID | 673 |
| CH | 209 |
| PH | 107 |
| CO | 105 |
| MX | 86 |
| RU | 76 |
| US | 70 |
| TH | 68 |
| VE | 68 |
| BR | 64 |
| CN | 50 |
| TR | 50 |
| DO | 43 |
| BD | 41 |
| AR | 37 |
| EC | 37 |
| IN | 35 |
| PK | 34 |
| PE | 25 |
| SY | 20 |
| CL | 19 |
| EG | 19 |
| JP | 19 |
| VN | 19 |
| ZA | 19 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 80 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 127 | 127 | 19 | 2026-12-09 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 140 | 140 | 34 | 2026-12-09 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 71 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 161 | 161 | 11 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 182 | 182 | 14 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 250 | 250 | 175 | 2026-12-09 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 271 | 271 | 88 | 2026-12-09 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-09 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 529 | 2026-12-09 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-09 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 791 | 791 | 126 | 2026-12-09 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1389 | 1389 | 131 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1133 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1744 | 1744 | 184 | 2026-12-09 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1580 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1927 | 1927 | 1301 | 2026-12-09 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2006 | 2006 | 670 | 2026-12-09 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6110 | 6110 | 4907 | 2026-12-09 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11809 | 11809 | 2282 | 2026-12-09 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 764 | 108 | 218/237 |
| http://20.98.234.24:8080 | US | 305 | 41 | 41/41 |
| http://15.229.149.81:3128 | BR | 5727 | 20 | 103/147 |
| http://141.94.22.37:3128 | FR | 685 | 19 | 50/53 |
| http://45.186.6.104:3128 | EC | 730 | 18 | 204/215 |
| http://203.86.122.227:3128 | HK | 2306 | 15 | 15/15 |
| http://190.12.150.244:999 | EC | 2536 | 13 | 178/233 |
| socks5://101.36.104.46:10808 | JP | 887 | 13 | 195/237 |
| http://20.235.56.94:8080 | IN | 1151 | 12 | 22/23 |
| http://102.244.78.61:8082 | CM | 1304 | 9 | 99/126 |
| http://34.43.46.91:443 | US | 988 | 9 | 218/237 |
| socks5://101.36.104.239:10808 | JP | 1888 | 7 | 192/237 |
| socks5://45.61.188.134:44499 | US | 412 | 7 | 110/204 |
| http://102.244.78.61:8080 | CM | 1300 | 6 | 97/126 |
| http://102.244.78.61:8083 | CM | 1293 | 6 | 99/125 |
| http://102.244.78.61:8084 | CM | 1339 | 6 | 93/125 |
| http://102.244.78.61:8085 | CM | 1320 | 6 | 95/127 |
| http://102.244.78.61:8086 | CM | 1291 | 6 | 91/125 |
| http://102.244.78.61:8087 | CM | 1315 | 6 | 95/127 |
| http://102.244.78.61:8088 | CM | 1328 | 6 | 94/125 |
| http://102.244.78.61:8089 | CM | 1329 | 6 | 94/125 |
| http://103.133.26.50:8080 | ID | 1280 | 6 | 100/138 |
| http://103.133.26.72:8080 | ID | 1523 | 6 | 107/163 |
| http://103.133.26.73:3128 | ID | 1343 | 6 | 124/215 |
| http://103.133.26.119:8080 | ID | 1635 | 6 | 91/147 |
| http://158.58.187.50:3128 | IR | 1307 | 6 | 11/14 |
| http://45.136.253.145:3128 | TH | 1081 | 6 | 32/41 |
| http://111.201.97.187:8888 | CN | 7942 | 5 | 12/19 |
| http://213.131.85.28:1976 | EG | 1466 | 5 | 31/51 |
| http://103.163.80.181:8085 | ID | 2204 | 5 | 29/33 |
| http://158.58.187.50:8080 | IR | 1289 | 5 | 9/14 |
| http://38.58.174.8:999 | MX | 5451 | 5 | 23/123 |
| http://16.51.5.77:58605 | AU | 4033 | 4 | 58/201 |
| http://41.196.16.232:1981 | EG | 1133 | 4 | 4/4 |
| http://43.156.237.221:80 | SG | 1240 | 4 | 53/235 |
| http://34.43.46.91:80 | US | 1252 | 4 | 227/237 |
| http://154.59.56.76:999 | VE | 2589 | 4 | 142/197 |
| http://154.59.56.78:999 | VE | 3935 | 4 | 135/193 |
| http://3.96.141.200:8084 | CA | 2422 | 3 | 19/63 |
| http://114.246.192.104:8888 | CN | 2605 | 3 | 8/19 |
| http://114.249.208.179:8888 | CN | 7416 | 3 | 12/25 |
| http://38.44.17.142:999 | DO | 3601 | 3 | 20/29 |
| http://38.76.251.238:999 | DO | 4851 | 3 | 5/14 |
| http://38.188.247.12:999 | DO | 6331 | 3 | 27/80 |
| http://31.24.252.97:8080 | IQ | 3964 | 3 | 27/70 |
| http://185.181.8.174:808 | NL | 1714 | 3 | 3/3 |
| http://195.226.213.251:8888 | UA | 4187 | 3 | 100/231 |
| http://170.244.91.65:999 | VE | 3889 | 3 | 22/90 |
| socks5://51.159.222.74:1080 | FR | 817 | 3 | 3/3 |
| socks5://123.58.219.171:10808 | HK | 1915 | 3 | 176/237 |
| socks5://158.101.152.7:7890 | JP | 5232 | 3 | 10/18 |
| socks5://188.0.153.235:1080 | KZ | 4828 | 3 | 12/35 |
| socks5://5.255.117.250:1080 | NL | 780 | 3 | 72/222 |
| socks5://194.186.5.83:1080 | RU | 7768 | 3 | 7/26 |
| socks5://107.174.30.93:1080 | US | 4924 | 3 | 18/46 |
| http://45.172.142.38:999 | AR | 4873 | 2 | 31/185 |
| http://187.102.219.34:999 | AR | 4768 | 2 | 102/188 |
| http://187.102.219.64:999 | AR | 2375 | 2 | 103/176 |
| http://103.136.200.129:8080 | BD | 3404 | 2 | 14/44 |
| http://213.169.33.3:8001 | BG | 4898 | 2 | 27/153 |
| http://186.250.160.255:8090 | BR | 5787 | 2 | 2/2 |
| http://114.246.206.185:8888 | CN | 3459 | 2 | 7/18 |
| http://123.121.105.195:8888 | CN | 2039 | 2 | 13/21 |
| http://8.242.153.163:999 | CO | 7922 | 2 | 20/129 |
| http://45.65.137.218:999 | CO | 2321 | 2 | 112/202 |
| http://158.247.125.5:9443 | CO | 3626 | 2 | 29/32 |
| http://179.1.182.26:999 | CO | 7489 | 2 | 22/150 |
| http://181.78.20.11:999 | CO | 3550 | 2 | 32/175 |
| http://181.78.73.117:8080 | CO | 4809 | 2 | 33/185 |
| http://181.78.234.82:999 | CO | 4790 | 2 | 32/189 |
| http://181.119.84.122:8080 | CO | 7183 | 2 | 8/22 |
| http://186.180.19.122:8080 | CO | 3816 | 2 | 30/150 |
| http://190.14.238.172:999 | CO | 3581 | 2 | 29/147 |
| http://190.60.55.61:8080 | CO | 7432 | 2 | 28/157 |
| http://190.60.61.42:8080 | CO | 772 | 2 | 31/160 |
| http://200.10.29.73:999 | CO | 5775 | 2 | 36/137 |
| http://188.119.98.126:9999 | CZ | 7099 | 2 | 32/214 |
| http://38.50.165.182:999 | DO | 3790 | 2 | 32/110 |
| http://38.156.238.24:999 | DO | 7007 | 2 | 40/202 |
| http://181.232.190.121:999 | DO | 3537 | 2 | 29/150 |
| http://45.224.149.77:999 | EC | 7893 | 2 | 12/58 |
| http://157.100.12.149:999 | EC | 3565 | 2 | 36/120 |
| http://177.234.217.43:999 | EC | 7571 | 2 | 83/210 |
| http://177.234.217.83:999 | EC | 7210 | 2 | 52/84 |
| http://41.33.203.117:1981 | EG | 3959 | 2 | 8/35 |
| http://41.196.16.232:1976 | EG | 1132 | 2 | 2/2 |
| http://197.164.101.11:1976 | EG | 4382 | 2 | 24/37 |
| http://197.164.101.14:1976 | EG | 6637 | 2 | 78/209 |
| http://37.59.138.176:8080 | ES | 4894 | 2 | 42/179 |
| http://198.244.254.77:3128 | GB | 3007 | 2 | 96/121 |
| http://85.117.61.74:8080 | GE | 6901 | 2 | 6/19 |
| http://45.5.119.17:999 | GT | 545 | 2 | 35/145 |
| http://45.164.151.150:999 | GT | 2675 | 2 | 36/177 |
| http://186.33.0.203:999 | GT | 546 | 2 | 3/9 |
| http://36.89.90.97:3128 | ID | 5187 | 2 | 24/99 |
| http://36.93.163.219:8080 | ID | 3242 | 2 | 30/162 |
| http://43.241.247.43:8080 | ID | 1415 | 2 | 44/171 |
| http://45.198.32.207:8080 | ID | 5942 | 2 | 47/226 |
| http://45.198.32.223:8080 | ID | 2032 | 2 | 48/157 |
| http://58.147.186.218:8081 | ID | 3403 | 2 | 40/157 |
