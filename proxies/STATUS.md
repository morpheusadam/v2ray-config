# Proxy status

Generated 2026-12-22T01:51:21Z by `harvest.py`.

- **1067** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3019** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24306** endpoints on record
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
| http | 2313 |
| socks5 | 699 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 775 |
| US | 256 |
| MX | 144 |
| PH | 134 |
| CO | 124 |
| TH | 104 |
| BR | 86 |
| VE | 86 |
| IN | 78 |
| RU | 78 |
| TR | 76 |
| BD | 75 |
| UA | 59 |
| PK | 58 |
| EC | 49 |
| VN | 48 |
| KE | 44 |
| DO | 42 |
| AR | 36 |
| PE | 33 |
| ZA | 29 |
| CL | 27 |
| KH | 27 |
| IR | 26 |
| CA | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 4 | 4 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 52 | 52 | 5 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 64 | 64 | 20 | 2026-12-22 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 132 | 132 | 8 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 54 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 303 | 303 | 89 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 315 | 315 | 52 | 2026-12-22 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 545 | 545 | 394 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 617 | 617 | 189 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 446 | 2026-12-22 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1493 | 1493 | 150 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1117 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1773 | 1773 | 162 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1588 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1995 | 1995 | 629 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2088 | 2088 | 1535 | 2026-12-22 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7524 | 7524 | 5811 | 2026-12-22 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12943 | 12943 | 1821 | 2026-12-22 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1989 | 47 | 130/174 |
| http://15.223.187.219:55865 | CA | 840 | 27 | 86/178 |
| http://51.85.44.162:31819 | IL | 2025 | 27 | 77/116 |
| http://3.26.199.107:1234 | AU | 2318 | 26 | 71/177 |
| http://13.239.253.213:3128 | AU | 2853 | 26 | 85/229 |
| http://141.94.22.37:3128 | FR | 484 | 24 | 75/80 |
| http://203.86.122.227:3128 | HK | 2959 | 24 | 41/42 |
| http://20.98.234.24:8080 | US | 85 | 24 | 67/68 |
| http://18.230.23.72:25761 | BR | 2706 | 22 | 86/224 |
| http://78.12.246.160:3128 | MX | 2909 | 22 | 58/180 |
| http://78.12.246.160:9906 | MX | 3595 | 22 | 69/180 |
| http://51.85.44.162:8089 | IL | 1887 | 17 | 66/114 |
| http://56.112.93.245:32650 | CA | 4856 | 11 | 57/163 |
| http://15.232.45.244:3127 | ID | 3101 | 10 | 73/224 |
| http://176.111.37.5:39811 | HK | 1972 | 9 | 244/264 |
| http://49.156.44.115:8080 | KH | 2509 | 8 | 11/22 |
| http://181.188.203.40:999 | EC | 7651 | 7 | 77/161 |
| http://18.222.28.236:1256 | US | 1395 | 7 | 61/136 |
| http://41.196.16.233:1976 | EG | 1002 | 6 | 12/14 |
| http://18.217.248.118:8000 | US | 722 | 6 | 39/103 |
| http://154.59.56.74:999 | VE | 7568 | 6 | 154/227 |
| http://35.183.78.223:58093 | CA | 1647 | 5 | 76/162 |
| http://47.110.226.74:19991 | CN | 5729 | 5 | 106/262 |
| http://185.219.128.140:8888 | GB | 581 | 5 | 13/25 |
| http://108.137.124.195:8998 | ID | 3725 | 5 | 79/223 |
| http://20.235.56.94:8080 | IN | 1266 | 5 | 46/50 |
| http://78.12.136.220:443 | MX | 4074 | 5 | 65/186 |
| socks5://200.115.70.140:1080 | BR | 4353 | 5 | 5/5 |
| socks5://212.112.115.242:1080 | KG | 5740 | 5 | 12/30 |
| http://3.96.141.200:8084 | CA | 5907 | 4 | 36/90 |
| http://45.186.6.104:3128 | EC | 568 | 4 | 229/242 |
| http://45.240.232.61:8080 | EG | 2160 | 4 | 109/244 |
| http://213.131.85.28:1981 | EG | 935 | 4 | 32/77 |
| http://103.133.26.50:8080 | ID | 1539 | 4 | 110/165 |
| http://103.133.26.72:8080 | ID | 1481 | 4 | 128/190 |
| http://103.133.26.73:3128 | ID | 1591 | 4 | 145/242 |
| http://165.99.100.31:8080 | ID | 2540 | 4 | 29/104 |
| http://51.16.4.39:1461 | IL | 1381 | 4 | 76/248 |
| http://187.172.122.19:999 | MX | 3713 | 4 | 4/4 |
| http://192.203.0.142:999 | PR | 7758 | 4 | 50/192 |
| http://1.20.101.30:80 | TH | 3852 | 4 | 36/127 |
| http://45.136.253.145:3128 | TH | 1307 | 4 | 53/68 |
| http://160.19.41.43:80 | US | 2880 | 4 | 38/137 |
| http://154.59.56.76:999 | VE | 4843 | 4 | 156/224 |
| http://13.245.183.150:8182 | ZA | 2329 | 4 | 89/232 |
| socks5://202.4.101.249:9090 | BD | 4238 | 4 | 29/82 |
| socks5://194.44.116.31:8090 | UA | 1301 | 4 | 9/21 |
| http://190.123.83.137:999 | AR | 1649 | 3 | 74/101 |
| http://45.115.114.41:2379 | BD | 3159 | 3 | 70/230 |
| http://103.28.120.82:8080 | BD | 6802 | 3 | 3/3 |
| http://103.106.236.19:3128 | BD | 7479 | 3 | 4/15 |
| http://45.236.66.163:8520 | BR | 2748 | 3 | 22/92 |
| http://128.201.29.12:8666 | BR | 3395 | 3 | 10/60 |
| http://190.102.233.100:999 | CL | 4215 | 3 | 41/241 |
| http://181.129.147.163:8080 | CO | 6342 | 3 | 34/128 |
| http://200.118.71.12:8080 | CO | 4477 | 3 | 41/184 |
| http://38.44.17.142:999 | DO | 1898 | 3 | 35/56 |
| http://38.50.165.125:999 | DO | 5500 | 3 | 63/239 |
| http://177.234.217.92:999 | EC | 6984 | 3 | 75/113 |
| http://41.65.103.168:8080 | EG | 6123 | 3 | 39/94 |
| http://213.131.85.28:1976 | EG | 920 | 3 | 44/78 |
| http://34.105.252.3:3128 | GB | 583 | 3 | 82/146 |
| http://85.117.56.29:8080 | GE | 7003 | 3 | 27/147 |
| http://43.155.62.157:443 | HK | 3729 | 3 | 131/167 |
| http://103.130.61.60:8081 | ID | 4175 | 3 | 3/3 |
| http://103.130.61.61:8081 | ID | 6157 | 3 | 211/264 |
| http://103.133.26.119:8080 | ID | 1972 | 3 | 110/174 |
| http://103.133.27.239:8080 | ID | 7030 | 3 | 27/128 |
| http://103.162.54.182:8090 | ID | 4153 | 3 | 6/11 |
| http://103.165.41.114:3128 | ID | 2377 | 3 | 20/43 |
| http://103.175.238.206:8082 | ID | 7374 | 3 | 57/201 |
| http://103.176.96.92:8082 | ID | 6426 | 3 | 22/61 |
| http://117.18.21.115:3125 | ID | 6085 | 3 | 25/105 |
| http://150.107.141.242:8080 | ID | 7049 | 3 | 35/126 |
| http://157.15.186.71:8080 | ID | 4736 | 3 | 40/159 |
| http://13.203.208.22:34396 | IN | 3195 | 3 | 14/22 |
| http://102.211.147.161:8080 | KE | 6985 | 3 | 8/19 |
| http://38.210.179.50:999 | MX | 5102 | 3 | 52/216 |
| http://45.178.73.106:999 | MX | 6831 | 3 | 8/49 |
| http://200.62.244.92:999 | PE | 4816 | 3 | 6/10 |
| http://200.121.48.105:999 | PE | 5870 | 3 | 24/100 |
| http://103.147.87.84:8080 | PK | 6579 | 3 | 8/18 |
| http://110.39.156.195:8080 | PK | 4497 | 3 | 20/110 |
| http://18.142.95.213:8095 | SG | 2032 | 3 | 66/224 |
| http://89.43.133.200:8080 | SY | 4916 | 3 | 8/36 |
| http://18.222.231.188:55985 | US | 1825 | 3 | 40/115 |
| http://18.224.94.46:18058 | US | 952 | 3 | 42/110 |
| http://195.158.8.123:3128 | UZ | 3597 | 3 | 169/262 |
| http://38.63.98.16:999 | VE | 3690 | 3 | 48/153 |
| http://38.172.160.16:999 | VE | 1600 | 3 | 126/215 |
| http://38.172.181.0:999 | VE | 3627 | 3 | 96/171 |
| http://154.59.56.73:999 | VE | 6145 | 3 | 160/236 |
| http://13.245.161.189:51292 | ZA | 3325 | 3 | 73/224 |
| socks4://43.108.34.208:1080 | KR | 5883 | 3 | 12/49 |
| socks5://118.179.205.174:2080 | BD | 7319 | 3 | 17/54 |
| socks5://31.13.239.6:1080 | BG | 2034 | 3 | 8/32 |
| socks5://101.36.104.239:10808 | JP | 2126 | 3 | 214/264 |
| socks5://41.72.197.222:1080 | KE | 5560 | 3 | 4/5 |
| socks5://154.208.58.97:1081 | PK | 7319 | 3 | 7/16 |
| socks5://37.46.230.55:1080 | UA | 5135 | 3 | 6/10 |
