# Proxy status

Generated 2026-12-22T19:56:28Z by `harvest.py`.

- **1791** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3122** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24372** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 161/600 (27%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2435 |
| socks5 | 681 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 719 |
| US | 289 |
| MX | 149 |
| PH | 144 |
| CO | 130 |
| BR | 98 |
| ?? | 96 |
| TH | 93 |
| VE | 92 |
| BD | 81 |
| TR | 77 |
| IN | 73 |
| RU | 73 |
| UA | 62 |
| PK | 59 |
| EC | 49 |
| VN | 48 |
| KE | 46 |
| DO | 42 |
| CN | 40 |
| AR | 38 |
| CL | 30 |
| PE | 30 |
| KH | 29 |
| IR | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 3 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 55 | 55 | 12 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 79 | 79 | 29 | 2026-12-22 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-22 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 44 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 242 | 242 | 23 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-22 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 273 | 273 | 93 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 286 | 286 | 48 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 378 | 378 | 251 | 2026-12-22 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-22 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-22 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 455 | 2026-12-22 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1397 | 1397 | 411 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1127 | 2026-12-22 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1747 | 1747 | 0 | 2026-12-22 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1586 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1875 | 1875 | 210 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2042 | 2035 | 687 | 2026-12-22 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2287 | 2280 | 1563 | 2026-12-22 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7539 | 7539 | 5844 | 2026-12-22 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13017 | 13010 | 1860 | 2026-12-22 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1907 | 48 | 131/175 |
| http://51.85.44.162:31819 | IL | 2461 | 28 | 78/117 |
| http://141.94.22.37:3128 | FR | 470 | 25 | 76/81 |
| http://78.12.246.160:3128 | MX | 3885 | 23 | 59/181 |
| http://78.12.246.160:9906 | MX | 3701 | 23 | 70/181 |
| http://51.85.44.162:8089 | IL | 2171 | 18 | 67/115 |
| http://56.112.93.245:32650 | CA | 7706 | 12 | 58/164 |
| http://176.111.37.5:39811 | HK | 1773 | 10 | 245/265 |
| http://181.188.203.40:999 | EC | 6654 | 8 | 78/162 |
| http://18.222.28.236:1256 | US | 2628 | 8 | 62/137 |
| http://41.196.16.233:1976 | EG | 1121 | 7 | 13/15 |
| http://18.217.248.118:8000 | US | 1035 | 7 | 40/104 |
| http://154.59.56.74:999 | VE | 7397 | 7 | 155/228 |
| http://185.219.128.140:8888 | GB | 720 | 6 | 14/26 |
| http://20.235.56.94:8080 | IN | 1134 | 6 | 47/51 |
| http://78.12.136.220:443 | MX | 2466 | 6 | 66/187 |
| socks5://200.115.70.140:1080 | BR | 1951 | 6 | 6/6 |
| http://45.186.6.104:3128 | EC | 725 | 5 | 230/243 |
| http://45.240.232.61:8080 | EG | 6814 | 5 | 110/245 |
| http://213.131.85.28:1981 | EG | 1423 | 5 | 33/78 |
| http://103.133.26.50:8080 | ID | 1501 | 5 | 111/166 |
| http://103.133.26.72:8080 | ID | 1478 | 5 | 129/191 |
| http://103.133.26.73:3128 | ID | 1579 | 5 | 146/243 |
| http://51.16.4.39:1461 | IL | 2977 | 5 | 77/249 |
| http://45.136.253.145:3128 | TH | 1307 | 5 | 54/69 |
| http://154.59.56.76:999 | VE | 3095 | 5 | 157/225 |
| http://13.245.183.150:8182 | ZA | 2842 | 5 | 90/233 |
| socks5://202.4.101.249:9090 | BD | 4135 | 5 | 30/83 |
| http://190.123.83.137:999 | AR | 3742 | 4 | 75/102 |
| http://128.201.29.12:8666 | BR | 2842 | 4 | 11/61 |
| http://38.44.17.142:999 | DO | 2973 | 4 | 36/57 |
| http://43.155.62.157:443 | HK | 4299 | 4 | 132/168 |
| http://103.130.61.60:8081 | ID | 1388 | 4 | 4/4 |
| http://103.130.61.61:8081 | ID | 1579 | 4 | 212/265 |
| http://103.133.26.119:8080 | ID | 1958 | 4 | 111/175 |
| http://103.133.27.239:8080 | ID | 6778 | 4 | 28/129 |
| http://103.162.54.182:8090 | ID | 4014 | 4 | 7/12 |
| http://103.165.41.114:3128 | ID | 3634 | 4 | 21/44 |
| http://103.175.238.206:8082 | ID | 6927 | 4 | 58/202 |
| http://102.211.147.161:8080 | KE | 1259 | 4 | 9/20 |
| http://18.222.231.188:55985 | US | 1028 | 4 | 41/116 |
| http://195.158.8.123:3128 | UZ | 1607 | 4 | 170/263 |
| http://38.172.160.16:999 | VE | 2988 | 4 | 127/216 |
| http://38.172.181.0:999 | VE | 6203 | 4 | 97/172 |
| http://154.59.56.73:999 | VE | 7635 | 4 | 161/237 |
| http://13.245.161.189:51292 | ZA | 2377 | 4 | 74/225 |
| socks5://31.13.239.6:1080 | BG | 3110 | 4 | 9/33 |
| socks5://213.231.6.18:1080 | UA | 5293 | 4 | 11/25 |
| socks5://113.176.118.150:1080 | VN | 4920 | 4 | 51/263 |
| socks5://118.71.186.166:1080 | VN | 1993 | 4 | 4/4 |
| http://45.238.112.228:56789 | BR | 5341 | 3 | 14/106 |
| http://16.18.22.211:36560 | CH | 1739 | 3 | 81/215 |
| http://16.18.22.211:9090 | CH | 1839 | 3 | 84/225 |
| http://114.249.231.77:8888 | CN | 2073 | 3 | 3/3 |
| http://181.119.67.133:999 | CO | 6919 | 3 | 39/194 |
| http://181.174.231.152:999 | CO | 3767 | 3 | 8/33 |
| http://190.60.60.37:8080 | CO | 3590 | 3 | 26/137 |
| http://38.188.247.12:999 | DO | 5981 | 3 | 42/108 |
| http://190.12.150.244:999 | EC | 1732 | 3 | 197/261 |
| http://196.204.80.108:1981 | EG | 5821 | 3 | 7/28 |
| http://217.52.247.69:1981 | EG | 888 | 3 | 3/3 |
| http://193.38.224.169:8081 | ES | 4987 | 3 | 3/3 |
| http://103.153.190.42:8080 | ID | 5112 | 3 | 25/146 |
| http://157.15.211.48:8080 | ID | 6577 | 3 | 39/177 |
| http://40.192.70.191:11223 | IN | 2097 | 3 | 54/109 |
| http://116.80.49.78:6000 | JP | 2947 | 3 | 5/7 |
| http://116.80.49.152:6000 | JP | 2894 | 3 | 5/7 |
| http://160.251.171.151:8080 | JP | 4242 | 3 | 3/3 |
| http://115.147.58.42:5050 | PH | 5078 | 3 | 60/244 |
| http://180.190.25.181:8082 | PH | 4283 | 3 | 5/8 |
| http://56.228.13.15:443 | SE | 1927 | 3 | 73/179 |
| http://118.172.43.253:80 | TH | 6377 | 3 | 11/51 |
| http://201.4.69.21:8080 | TR | 7006 | 3 | 7/24 |
| http://18.144.86.139:23407 | US | 1207 | 3 | 65/229 |
| http://54.198.140.56:4562 | US | 914 | 3 | 56/164 |
| http://69.75.89.110:8080 | US | 6847 | 3 | 3/3 |
| http://129.158.199.197:80 | US | 170 | 3 | 3/3 |
| http://173.205.202.33:8181 | US | 3988 | 3 | 48/148 |
| http://13.245.161.189:8095 | ZA | 2681 | 3 | 44/182 |
| socks5://87.228.195.70:1080 | CY | 4157 | 3 | 4/5 |
| socks5://5.200.77.186:1080 | IR | 2316 | 3 | 6/11 |
| socks5://102.223.123.27:1080 | KM | 3809 | 3 | 12/26 |
| socks5://195.13.182.211:8080 | LV | 4754 | 3 | 35/97 |
| socks5://129.222.104.91:1080 | NE | 1852 | 3 | 6/7 |
| socks5://81.196.198.208:1080 | RO | 4169 | 3 | 12/33 |
| socks5://31.41.227.175:2080 | RU | 5298 | 3 | 6/9 |
| socks5://91.225.170.25:1080 | UA | 7203 | 3 | 6/8 |
| socks5://95.46.6.85:1080 | UA | 5123 | 3 | 4/6 |
| socks5://24.121.176.155:1080 | US | 5943 | 3 | 27/90 |
| socks5://45.61.188.134:44499 | US | 362 | 3 | 124/232 |
| socks5://172.80.117.43:20211 | US | 6620 | 3 | 3/3 |
| socks5://197.211.242.45:1080 | ZW | 3132 | 3 | 9/22 |
| http://138.117.13.2:999 | AR | 3918 | 2 | 24/90 |
| http://190.7.19.110:8080 | AR | 7560 | 2 | 45/229 |
| http://200.110.218.12:999 | AR | 4248 | 2 | 29/173 |
| http://16.51.53.116:23517 | AU | 2884 | 2 | 80/181 |
| http://16.51.53.116:8466 | AU | 2832 | 2 | 59/181 |
| http://103.146.54.25:8080 | BD | 3893 | 2 | 20/91 |
| http://103.150.49.90:8090 | BD | 4366 | 2 | 62/258 |
| http://179.84.72.179:8085 | BR | 4182 | 2 | 2/2 |
