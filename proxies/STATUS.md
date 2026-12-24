# Proxy status

Generated 2026-12-24T22:26:47Z by `harvest.py`.

- **1548** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3820** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25234** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 116/600 (19%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3038 |
| socks5 | 775 |
| socks4 | 7 |

| country | entries |
|---|---|
| ID | 848 |
| ?? | 474 |
| US | 309 |
| PH | 168 |
| CO | 147 |
| MX | 146 |
| BR | 116 |
| TH | 112 |
| TR | 101 |
| BD | 100 |
| IN | 100 |
| VE | 91 |
| RU | 87 |
| EC | 58 |
| UA | 54 |
| PK | 53 |
| KE | 45 |
| PE | 38 |
| AR | 36 |
| DO | 36 |
| VN | 35 |
| CN | 32 |
| CL | 31 |
| ZA | 30 |
| KH | 28 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 2 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 65 | 65 | 4 | 2026-12-24 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-24 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 39 | 2026-12-24 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 76 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 199 | 199 | 15 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-24 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 280 | 280 | 74 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 337 | 337 | 90 | 2026-12-24 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 469 | 469 | 361 | 2026-12-24 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-24 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-24 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1343 | 1343 | 218 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1131 | 2026-12-24 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1755 | 1755 | 220 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1781 | 1781 | 150 | 2026-12-24 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2128 | 2121 | 695 | 2026-12-24 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2231 | 2224 | 1297 | 2026-12-24 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7712 | 7712 | 5987 | 2026-12-24 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13905 | 13898 | 1806 | 2026-12-24 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2117 | 53 | 136/180 |
| http://141.94.22.37:3128 | FR | 610 | 30 | 81/86 |
| http://78.12.246.160:9906 | MX | 2068 | 28 | 75/186 |
| http://176.111.37.5:39811 | HK | 1572 | 15 | 250/270 |
| http://154.59.56.74:999 | VE | 1157 | 12 | 160/233 |
| http://154.59.56.76:999 | VE | 1225 | 10 | 162/230 |
| http://103.130.61.60:8081 | ID | 4638 | 9 | 9/9 |
| http://195.158.8.123:3128 | UZ | 1872 | 9 | 175/268 |
| http://38.188.247.12:999 | DO | 1110 | 8 | 47/113 |
| http://16.174.124.173:425 | CA | 2243 | 7 | 83/238 |
| http://85.137.245.60:8888 | HK | 3198 | 7 | 16/21 |
| http://78.14.19.3:3125 | MX | 1588 | 7 | 56/130 |
| http://78.14.19.3:3128 | MX | 1382 | 7 | 87/230 |
| http://16.26.208.68:18596 | AU | 2547 | 6 | 99/235 |
| http://102.244.78.61:8080 | CM | 1278 | 6 | 119/159 |
| http://102.244.78.61:8082 | CM | 1285 | 6 | 120/159 |
| http://102.244.78.61:8085 | CM | 1300 | 6 | 121/160 |
| http://102.244.78.61:8087 | CM | 1304 | 6 | 117/160 |
| http://102.244.78.61:8090 | CM | 1317 | 6 | 118/162 |
| http://131.221.42.249:4040 | CO | 3098 | 6 | 30/69 |
| http://103.211.103.170:3128 | HK | 483 | 6 | 6/6 |
| http://43.212.249.212:3128 | TW | 2780 | 6 | 6/6 |
| http://153.72.224.64:8080 | US | 3368 | 6 | 6/6 |
| socks5://46.175.184.20:1080 | UA | 2084 | 6 | 9/15 |
| http://13.239.253.213:3128 | AU | 3444 | 5 | 90/235 |
| http://15.223.187.219:55865 | CA | 1206 | 5 | 91/184 |
| http://16.174.124.173:4499 | CA | 1151 | 5 | 59/172 |
| http://102.244.78.61:8081 | CM | 1301 | 5 | 115/156 |
| http://102.244.78.61:8083 | CM | 1333 | 5 | 122/158 |
| http://102.244.78.61:8084 | CM | 1312 | 5 | 113/158 |
| http://102.244.78.61:8086 | CM | 1307 | 5 | 113/158 |
| http://102.244.78.61:8088 | CM | 1311 | 5 | 117/158 |
| http://102.244.78.61:8089 | CM | 1289 | 5 | 116/158 |
| http://47.110.226.74:19991 | CN | 3155 | 5 | 111/268 |
| http://18.157.159.247:13401 | DE | 2143 | 5 | 76/230 |
| http://63.180.203.233:37086 | DE | 700 | 5 | 84/230 |
| http://177.234.217.92:999 | EC | 3277 | 5 | 80/119 |
| http://177.234.217.235:999 | EC | 3388 | 5 | 133/239 |
| http://43.229.254.221:8181 | ID | 6139 | 5 | 34/120 |
| http://103.88.90.30:8080 | ID | 4159 | 5 | 6/7 |
| http://13.208.246.143:30425 | JP | 2373 | 5 | 46/220 |
| http://13.208.246.143:46557 | JP | 3465 | 5 | 82/230 |
| http://43.207.113.167:7579 | JP | 2359 | 5 | 77/222 |
| http://13.209.65.136:18108 | KR | 3387 | 5 | 65/168 |
| http://47.129.105.10:56945 | SG | 2164 | 5 | 66/187 |
| http://47.129.105.10:6147 | SG | 1968 | 5 | 79/187 |
| http://20.98.234.24:8080 | US | 71 | 5 | 72/74 |
| http://38.224.153.28:999 | VE | 6596 | 5 | 24/100 |
| http://13.245.183.150:31346 | ZA | 3230 | 5 | 52/187 |
| http://103.161.16.194:60099 | ?? | 2334 | 5 | 5/5 |
| socks5://124.41.252.82:1080 | NP | 6903 | 5 | 7/15 |
| socks5://57.128.231.218:1005 | PL | 5561 | 5 | 7/16 |
| socks5://57.128.231.218:1006 | PL | 4314 | 5 | 6/14 |
| socks5://57.128.231.218:1007 | PL | 780 | 5 | 6/14 |
| socks5://57.128.231.218:1008 | PL | 4824 | 5 | 6/14 |
| socks5://57.128.231.218:1009 | PL | 901 | 5 | 7/15 |
| socks5://78.154.184.205:1080 | UA | 4086 | 5 | 7/8 |
| http://18.230.23.72:25761 | BR | 1843 | 4 | 90/230 |
| http://43.198.78.37:9571 | HK | 3915 | 4 | 76/237 |
| http://103.178.3.253:8818 | ID | 6391 | 4 | 46/223 |
| http://78.12.246.160:3128 | MX | 2062 | 4 | 63/186 |
| http://89.213.106.98:999 | MX | 7265 | 4 | 34/164 |
| http://18.222.231.188:55985 | US | 884 | 4 | 45/121 |
| http://38.41.0.60:11201 | VE | 980 | 4 | 68/196 |
| http://36.93.10.82:8080 | ?? | 6160 | 4 | 4/4 |
| http://42.96.12.16:55555 | ?? | 1754 | 4 | 4/4 |
| http://52.74.26.202:8080 | ?? | 1151 | 4 | 4/4 |
| http://153.72.224.232:8080 | ?? | 1270 | 4 | 4/4 |
| http://161.248.56.240:3128 | ?? | 1615 | 4 | 4/4 |
| http://172.104.51.172:30000 | ?? | 1155 | 4 | 4/4 |
| socks5://186.233.119.183:1080 | BR | 5162 | 4 | 22/69 |
| socks5://187.84.13.160:1080 | BR | 2156 | 4 | 7/13 |
| socks5://117.250.26.169:1080 | IN | 2576 | 4 | 6/9 |
| socks5://110.34.3.158:1080 | NP | 4003 | 4 | 6/12 |
| socks5://104.222.242.131:20023 | US | 7173 | 4 | 4/4 |
| socks5://104.222.242.136:20081 | US | 6470 | 4 | 5/13 |
| http://190.123.83.137:999 | AR | 2296 | 3 | 79/107 |
| http://159.196.182.72:8080 | AU | 4276 | 3 | 33/177 |
| http://103.79.183.109:8080 | BD | 5082 | 3 | 42/127 |
| http://45.4.195.254:8151 | BR | 6637 | 3 | 9/56 |
| http://177.12.140.107:8080 | BR | 4080 | 3 | 43/178 |
| http://177.130.25.76:8080 | BR | 5440 | 3 | 38/153 |
| http://221.217.55.3:9000 | CN | 3531 | 3 | 9/24 |
| http://24.152.58.125:999 | CO | 4583 | 3 | 42/155 |
| http://38.19.238.36:999 | CO | 554 | 3 | 29/106 |
| http://38.43.126.73:999 | CO | 6449 | 3 | 36/163 |
| http://179.1.241.200:999 | CO | 4045 | 3 | 68/221 |
| http://63.180.203.233:1976 | DE | 1984 | 3 | 55/182 |
| http://170.80.203.28:999 | DO | 1450 | 3 | 4/12 |
| http://190.12.150.244:999 | EC | 1936 | 3 | 201/266 |
| http://45.245.208.180:8080 | EG | 3104 | 3 | 97/143 |
| http://51.94.221.175:1857 | ES | 1286 | 3 | 77/211 |
| http://181.119.177.229:999 | GT | 4612 | 3 | 39/164 |
| http://45.198.10.169:9191 | ID | 6852 | 3 | 35/169 |
| http://49.213.43.6:8080 | ID | 3227 | 3 | 30/100 |
| http://103.8.59.12:8080 | ID | 5198 | 3 | 4/11 |
| http://103.22.99.95:1111 | ID | 3749 | 3 | 9/38 |
| http://103.38.104.199:8080 | ID | 3715 | 3 | 33/103 |
| http://103.130.61.61:8081 | ID | 3918 | 3 | 216/270 |
| http://103.151.23.89:8082 | ID | 1718 | 3 | 55/168 |
