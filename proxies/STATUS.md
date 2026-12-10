# Proxy status

Generated 2026-12-10T08:34:31Z by `harvest.py`.

- **844** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1986** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **23644** endpoints on record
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
| http | 1686 |
| socks5 | 299 |
| socks4 | 1 |

| country | entries |
|---|---|
| ID | 480 |
| US | 127 |
| CO | 97 |
| MX | 92 |
| PH | 80 |
| RU | 68 |
| TH | 66 |
| BR | 65 |
| VE | 61 |
| IN | 57 |
| TR | 51 |
| CN | 45 |
| CA | 37 |
| DO | 34 |
| EC | 31 |
| AU | 29 |
| BD | 29 |
| AR | 28 |
| JP | 24 |
| SG | 23 |
| VN | 23 |
| ZA | 23 |
| PK | 22 |
| UA | 22 |
| EG | 20 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 5 | 5 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 60 | 60 | 18 | 2026-12-10 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 103 | 103 | 8 | 2026-12-10 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 58 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 167 | 167 | 13 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 186 | 186 | 48 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-10 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 261 | 261 | 66 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 389 | 389 | 296 | 2026-12-10 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-10 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 531 | 2026-12-10 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 560 | 560 | 117 | 2026-12-10 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-10 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1416 | 1416 | 176 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1134 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1656 | 1656 | 192 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 1796 | 1796 | 1264 | 2026-12-10 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-10 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1969 | 1969 | 690 | 2026-12-10 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6298 | 6298 | 5030 | 2026-12-10 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 11673 | 11673 | 1996 | 2026-12-10 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 1684 | 111 | 221/240 |
| http://15.229.149.81:3128 | BR | 2047 | 23 | 106/150 |
| http://45.186.6.104:3128 | EC | 668 | 21 | 207/218 |
| http://190.12.150.244:999 | EC | 5034 | 16 | 181/236 |
| socks5://101.36.104.46:10808 | JP | 2482 | 16 | 198/240 |
| http://20.235.56.94:8080 | IN | 1238 | 15 | 25/26 |
| socks5://101.36.104.239:10808 | JP | 6441 | 10 | 195/240 |
| http://213.131.85.28:1976 | EG | 1119 | 8 | 34/54 |
| http://103.163.80.181:8085 | ID | 3808 | 8 | 32/36 |
| http://38.188.247.12:999 | DO | 7275 | 6 | 30/83 |
| socks5://123.58.219.171:10808 | HK | 1316 | 6 | 179/240 |
| socks5://5.255.117.250:1080 | NL | 5794 | 6 | 75/225 |
| http://187.102.219.64:999 | AR | 3817 | 5 | 106/179 |
| http://45.65.137.218:999 | CO | 2994 | 5 | 115/205 |
| http://195.158.8.123:3128 | UZ | 4464 | 5 | 156/238 |
| http://38.172.181.0:999 | VE | 3679 | 5 | 83/147 |
| socks5://5.255.117.127:1080 | NL | 3960 | 5 | 11/16 |
| http://15.229.149.81:1080 | BR | 1522 | 4 | 88/142 |
| http://91.134.141.4:3128 | FR | 1094 | 4 | 27/42 |
| http://16.28.101.55:2080 | ZA | 2142 | 4 | 63/180 |
| socks5://5.255.113.177:1080 | NL | 1674 | 4 | 14/18 |
| http://13.239.253.213:16186 | AU | 2201 | 3 | 5/24 |
| http://13.239.253.213:29050 | AU | 2612 | 3 | 41/152 |
| http://16.51.53.116:23517 | AU | 3449 | 3 | 57/156 |
| http://15.223.187.219:35507 | CA | 1445 | 3 | 42/153 |
| http://15.223.187.219:55865 | CA | 1396 | 3 | 62/154 |
| http://16.18.22.211:36560 | CH | 1030 | 3 | 66/190 |
| http://46.232.249.209:40001 | DE | 4440 | 3 | 35/80 |
| http://38.41.184.73:999 | DO | 4564 | 3 | 29/113 |
| http://177.234.217.92:999 | EC | 2861 | 3 | 60/89 |
| http://197.164.101.14:1981 | EG | 1204 | 3 | 69/210 |
| http://39.109.76.241:8080 | HK | 7988 | 3 | 21/96 |
| http://108.131.152.118:2996 | IE | 1194 | 3 | 34/200 |
| http://51.16.4.39:4954 | IL | 1478 | 3 | 7/45 |
| http://51.85.44.162:31819 | IL | 1815 | 3 | 53/92 |
| http://51.85.44.162:966 | IL | 1514 | 3 | 4/14 |
| http://15.152.38.117:5348 | JP | 2036 | 3 | 5/10 |
| http://78.12.136.220:443 | MX | 1509 | 3 | 44/162 |
| http://47.129.105.10:56945 | SG | 1956 | 3 | 44/157 |
| http://47.129.105.10:6147 | SG | 2087 | 3 | 55/157 |
| http://47.129.130.0:25944 | SG | 4630 | 3 | 6/20 |
| http://13.245.183.150:8182 | ZA | 5554 | 3 | 68/208 |
| http://16.28.101.55:59847 | ZA | 1869 | 3 | 7/36 |
| socks5://223.25.109.163:8199 | ID | 7137 | 3 | 7/31 |
| socks5://129.222.104.140:1080 | NE | 4805 | 3 | 3/3 |
| socks5://95.31.115.101:9150 | RU | 2191 | 3 | 41/60 |
| socks5://46.8.98.68:1080 | US | 148 | 3 | 3/3 |
| socks5://69.87.200.101:20014 | US | 1454 | 3 | 3/3 |
| socks5://104.222.245.104:20014 | US | 3513 | 3 | 4/8 |
| http://190.123.83.137:999 | AR | 7726 | 2 | 61/77 |
| http://3.26.199.107:1234 | AU | 2335 | 2 | 47/153 |
| http://3.26.199.107:42984 | AU | 2980 | 2 | 6/36 |
| http://3.26.199.107:9904 | AU | 2510 | 2 | 41/150 |
| http://13.239.253.213:3128 | AU | 3311 | 2 | 61/205 |
| http://16.26.208.68:10228 | AU | 3115 | 2 | 3/14 |
| http://16.51.5.77:58605 | AU | 3582 | 2 | 60/204 |
| http://16.51.53.116:15508 | AU | 2674 | 2 | 6/22 |
| http://16.51.53.116:28259 | AU | 2659 | 2 | 4/19 |
| http://16.51.53.116:8466 | AU | 3005 | 2 | 38/156 |
| http://16.176.232.186:1222 | AU | 3688 | 2 | 53/156 |
| http://45.115.114.41:2379 | BD | 7131 | 2 | 59/206 |
| http://103.7.248.24:8080 | BD | 5926 | 2 | 5/13 |
| http://49.0.190.114:3128 | BO | 798 | 2 | 2/2 |
| http://18.230.23.72:25761 | BR | 1671 | 2 | 64/200 |
| http://18.230.23.72:26881 | BR | 1836 | 2 | 41/156 |
| http://18.231.126.121:15444 | BR | 1760 | 2 | 47/180 |
| http://18.231.126.121:54311 | BR | 3798 | 2 | 4/24 |
| http://18.231.214.206:48128 | BR | 2251 | 2 | 5/36 |
| http://45.70.52.248:8080 | BR | 2221 | 2 | 41/180 |
| http://3.96.141.200:58080 | CA | 820 | 2 | 3/22 |
| http://15.223.187.219:15039 | CA | 671 | 2 | 8/15 |
| http://35.183.29.62:33008 | CA | 1148 | 2 | 7/36 |
| http://35.183.29.62:8181 | CA | 887 | 2 | 66/208 |
| http://40.177.104.199:15885 | CA | 2060 | 2 | 3/20 |
| http://40.177.104.199:38213 | CA | 1057 | 2 | 44/162 |
| http://40.177.104.199:48086 | CA | 1017 | 2 | 59/207 |
| http://40.177.104.199:7779 | CA | 1408 | 2 | 3/18 |
| http://56.112.92.32:18568 | CA | 4587 | 2 | 7/18 |
| http://16.18.22.211:33705 | CH | 1210 | 2 | 3/15 |
| http://16.18.22.211:9090 | CH | 1095 | 2 | 66/200 |
| http://16.18.22.211:999 | CH | 1012 | 2 | 4/17 |
| http://111.192.50.201:8888 | CN | 6334 | 2 | 4/25 |
| http://111.192.58.181:8888 | CN | 7804 | 2 | 4/16 |
| http://111.196.30.74:8888 | CN | 2103 | 2 | 43/89 |
| http://111.201.97.187:8888 | CN | 6878 | 2 | 14/22 |
| http://114.249.235.2:8888 | CN | 1526 | 2 | 13/35 |
| http://45.167.124.30:999 | CO | 5981 | 2 | 27/116 |
| http://186.194.160.121:999 | CO | 1294 | 2 | 19/117 |
| http://18.157.159.247:17933 | DE | 1006 | 2 | 3/13 |
| http://18.157.159.247:56529 | DE | 1604 | 2 | 4/26 |
| http://63.180.203.233:1214 | DE | 1238 | 2 | 4/20 |
| http://38.57.65.195:999 | DO | 7056 | 2 | 34/125 |
| http://154.88.189.130:999 | DO | 3882 | 2 | 4/25 |
| http://41.33.60.42:8081 | EG | 6168 | 2 | 79/238 |
| http://197.164.101.11:1976 | EG | 1153 | 2 | 26/40 |
| http://15.217.214.40:41371 | ES | 1223 | 2 | 58/204 |
| http://15.217.214.40:56263 | ES | 995 | 2 | 49/200 |
| http://51.94.221.175:44704 | ES | 1107 | 2 | 3/21 |
| http://18.170.45.5:46968 | GB | 3670 | 2 | 5/18 |
| http://45.164.151.150:999 | GT | 834 | 2 | 38/180 |
