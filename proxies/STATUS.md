# Proxy status

Generated 2026-12-19T22:31:13Z by `harvest.py`.

- **1493** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3499** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24553** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 139/600 (23%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2901 |
| socks5 | 594 |
| socks4 | 4 |

| country | entries |
|---|---|
| ID | 983 |
| ?? | 254 |
| PH | 187 |
| US | 155 |
| CO | 150 |
| MX | 136 |
| TH | 108 |
| BD | 100 |
| BR | 95 |
| TR | 89 |
| VE | 88 |
| RU | 84 |
| IN | 81 |
| PK | 58 |
| VN | 54 |
| EC | 52 |
| PE | 49 |
| UA | 48 |
| DO | 43 |
| KE | 38 |
| AR | 33 |
| ZA | 29 |
| CL | 28 |
| JP | 27 |
| KH | 26 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 75 | 75 | 8 | 2026-12-19 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 83 | 2026-12-19 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 112 | 112 | 29 | 2026-12-19 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 65 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 237 | 237 | 63 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-19 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 269 | 269 | 20 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 307 | 307 | 177 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 353 | 353 | 74 | 2026-12-19 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-19 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-19 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-19 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1415 | 1415 | 319 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1146 | 2026-12-19 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1592 | 2026-12-19 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1830 | 1830 | 122 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2114 | 2114 | 191 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2262 | 2262 | 1529 | 2026-12-19 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2542 | 2542 | 900 | 2026-12-19 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7390 | 7390 | 5733 | 2026-12-19 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14156 | 14156 | 1953 | 2026-12-19 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2200 | 43 | 126/170 |
| http://15.229.149.81:1080 | BR | 2231 | 24 | 108/162 |
| http://16.28.101.55:2080 | ZA | 2349 | 24 | 83/200 |
| http://15.223.187.219:55865 | CA | 1059 | 23 | 82/174 |
| http://51.85.44.162:31819 | IL | 2154 | 23 | 73/112 |
| http://3.26.199.107:1234 | AU | 1962 | 22 | 67/173 |
| http://13.239.253.213:3128 | AU | 1964 | 22 | 81/225 |
| http://78.14.19.3:3128 | MX | 4159 | 21 | 79/220 |
| http://13.215.184.250:3128 | SG | 6498 | 21 | 74/146 |
| http://16.174.124.173:425 | CA | 2689 | 20 | 74/228 |
| http://141.94.22.37:3128 | FR | 818 | 20 | 71/76 |
| http://203.86.122.227:3128 | HK | 1032 | 20 | 37/38 |
| http://20.98.234.24:8080 | US | 451 | 20 | 63/64 |
| http://18.230.23.72:25761 | BR | 1981 | 18 | 82/220 |
| http://78.12.246.160:3128 | MX | 2315 | 18 | 54/176 |
| http://78.12.246.160:9906 | MX | 2195 | 18 | 65/176 |
| http://40.192.70.191:11223 | IN | 2315 | 16 | 50/104 |
| http://13.209.65.136:18108 | KR | 1946 | 15 | 58/158 |
| http://40.177.104.199:38213 | CA | 3293 | 14 | 61/182 |
| http://40.177.104.199:48086 | CA | 7460 | 14 | 78/227 |
| http://51.85.44.162:8089 | IL | 1827 | 13 | 62/110 |
| http://56.112.93.245:8142 | CA | 1603 | 12 | 68/176 |
| http://43.216.197.62:26130 | MY | 1925 | 12 | 86/228 |
| http://47.129.105.10:6147 | SG | 2957 | 12 | 73/177 |
| http://18.144.86.139:23407 | US | 4145 | 12 | 62/224 |
| http://187.245.214.245:999 | MX | 1400 | 8 | 16/20 |
| http://3.231.160.150:41552 | US | 4151 | 8 | 25/91 |
| http://16.28.101.55:8480 | ZA | 3163 | 8 | 62/177 |
| socks5://160.119.151.50:1080 | UG | 3136 | 8 | 8/8 |
| http://18.230.23.72:26881 | BR | 2768 | 7 | 58/176 |
| http://56.112.93.245:32650 | CA | 5218 | 7 | 53/159 |
| http://190.12.150.244:999 | EC | 3729 | 7 | 193/256 |
| http://18.222.231.188:9999 | US | 855 | 7 | 15/43 |
| socks5://121.169.46.116:1090 | KR | 5624 | 7 | 173/260 |
| http://3.26.199.107:9904 | AU | 2011 | 6 | 59/170 |
| http://18.231.214.206:443 | BR | 7659 | 6 | 49/176 |
| http://102.244.78.61:8085 | CM | 1510 | 6 | 113/150 |
| http://102.244.78.61:8087 | CM | 1524 | 6 | 109/150 |
| http://102.244.78.61:8088 | CM | 1536 | 6 | 111/148 |
| http://15.232.45.244:3127 | ID | 5801 | 6 | 69/220 |
| http://160.22.45.114:8080 | ID | 3693 | 6 | 75/119 |
| http://13.209.65.136:34155 | KR | 1684 | 6 | 42/127 |
| http://43.216.197.62:24344 | MY | 2039 | 6 | 43/122 |
| http://165.154.162.73:8888 | US | 1280 | 6 | 161/260 |
| http://154.59.56.72:999 | VE | 4015 | 6 | 157/219 |
| socks5://177.253.209.58:1080 | CO | 874 | 6 | 6/6 |
| socks5://176.122.106.90:1080 | UA | 3345 | 6 | 9/15 |
| http://138.117.13.129:999 | AR | 7034 | 5 | 26/92 |
| http://168.194.34.196:9001 | AR | 4777 | 5 | 107/258 |
| http://185.191.239.248:3128 | CH | 1145 | 5 | 173/259 |
| http://102.244.78.61:8083 | CM | 1543 | 5 | 115/148 |
| http://102.244.78.61:8089 | CM | 1510 | 5 | 109/148 |
| http://102.244.78.61:8090 | CM | 1558 | 5 | 110/152 |
| http://181.119.177.229:999 | GT | 4185 | 5 | 35/154 |
| http://176.111.37.5:39811 | HK | 1031 | 5 | 240/260 |
| http://190.61.37.142:999 | HN | 6502 | 5 | 28/98 |
| http://43.156.237.221:80 | SG | 2027 | 5 | 61/258 |
| socks5://45.137.98.74:1080 | DE | 2221 | 5 | 13/18 |
| socks5://101.36.104.239:10808 | JP | 1155 | 5 | 211/260 |
| socks5://138.2.216.186:1080 | US | 3161 | 5 | 65/254 |
| http://13.239.253.213:29050 | AU | 2265 | 4 | 60/172 |
| http://216.28.154.10:999 | CO | 7215 | 4 | 18/63 |
| http://157.100.63.247:999 | EC | 7330 | 4 | 25/57 |
| http://177.234.217.45:999 | EC | 5878 | 4 | 69/191 |
| http://38.58.116.17:3125 | ID | 2766 | 4 | 4/4 |
| http://108.137.124.195:8123 | ID | 3834 | 4 | 51/177 |
| http://13.203.226.116:4519 | IN | 2283 | 4 | 14/18 |
| http://52.195.147.51:3128 | JP | 1609 | 4 | 83/224 |
| http://49.156.44.115:8080 | KH | 5741 | 4 | 7/18 |
| http://187.251.130.143:8081 | MX | 5437 | 4 | 39/87 |
| http://203.177.217.222:8082 | PH | 2791 | 4 | 90/205 |
| http://185.238.238.21:58080 | PL | 4336 | 4 | 80/224 |
| http://5.58.7.214:8080 | UA | 6625 | 4 | 13/45 |
| socks5://189.90.114.12:1080 | BR | 6622 | 4 | 4/4 |
| socks5://103.191.218.119:69 | ID | 3608 | 4 | 66/246 |
| socks5://27.110.158.162:1080 | PH | 2324 | 4 | 4/4 |
| http://213.169.33.8:8001 | BG | 4726 | 3 | 35/154 |
| http://143.0.203.173:8080 | BR | 3944 | 3 | 55/250 |
| http://45.4.0.12:999 | CL | 6008 | 3 | 13/94 |
| http://45.232.211.130:999 | CL | 2454 | 3 | 15/59 |
| http://102.244.78.61:8080 | CM | 1522 | 3 | 111/149 |
| http://102.244.78.61:8081 | CM | 1531 | 3 | 108/146 |
| http://102.244.78.61:8082 | CM | 1528 | 3 | 112/149 |
| http://102.244.78.61:8084 | CM | 1515 | 3 | 107/148 |
| http://38.51.243.189:999 | CO | 4478 | 3 | 40/191 |
| http://38.191.42.201:999 | CO | 6615 | 3 | 18/102 |
| http://152.231.27.124:999 | CO | 4709 | 3 | 45/243 |
| http://177.93.44.218:999 | CO | 5793 | 3 | 4/14 |
| http://177.93.49.170:999 | CO | 5021 | 3 | 12/68 |
| http://179.1.196.134:999 | CO | 6772 | 3 | 57/237 |
| http://190.85.43.6:8080 | CO | 5878 | 3 | 3/3 |
| http://200.26.184.32:999 | DO | 3307 | 3 | 25/91 |
| http://177.234.217.85:999 | EC | 2391 | 3 | 57/115 |
| http://177.234.217.93:999 | EC | 1657 | 3 | 81/119 |
| http://181.188.203.40:999 | EC | 2473 | 3 | 73/157 |
| http://51.94.221.175:1857 | ES | 7041 | 3 | 70/201 |
| http://37.187.109.70:10111 | FR | 5843 | 3 | 88/260 |
| http://43.155.62.157:443 | HK | 3580 | 3 | 128/163 |
| http://36.64.193.226:8080 | ID | 5158 | 3 | 41/255 |
| http://45.198.32.207:8080 | ID | 7586 | 3 | 53/249 |
