# Proxy status

Generated 2026-12-12T10:17:33Z by `harvest.py`.

- **748** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **1873** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24156** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 120/600 (20%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1539 |
| socks5 | 330 |
| socks4 | 4 |

| country | entries |
|---|---|
| ID | 475 |
| US | 127 |
| MX | 95 |
| PH | 87 |
| CO | 82 |
| RU | 62 |
| BR | 60 |
| VE | 59 |
| IN | 51 |
| CN | 49 |
| TH | 49 |
| BD | 43 |
| TR | 41 |
| CA | 31 |
| EC | 30 |
| EG | 29 |
| DO | 25 |
| PK | 23 |
| AR | 22 |
| PE | 21 |
| UA | 21 |
| ZA | 20 |
| AU | 19 |
| KE | 19 |
| CL | 18 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 3 | 3 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 53 | 53 | 15 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 90 | 90 | 12 | 2026-12-12 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-12 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 45 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 189 | 189 | 37 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 320 | 320 | 206 | 2026-12-12 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-12 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 530 | 2026-12-12 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 585 | 585 | 151 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 622 | 622 | 31 | 2026-12-12 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 456 | 2026-12-12 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 859 | 859 | 369 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1111 | 2026-12-12 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1790 | 1790 | 275 | 2026-12-12 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1585 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2019 | 2019 | 183 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2273 | 2273 | 652 | 2026-12-12 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2288 | 2288 | 1501 | 2026-12-12 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 6469 | 6469 | 5135 | 2026-12-12 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 12655 | 12655 | 2053 | 2026-12-12 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://176.111.37.5:39811 | HK | 2533 | 115 | 225/244 |
| http://15.229.149.81:3128 | BR | 2419 | 27 | 110/154 |
| http://45.186.6.104:3128 | EC | 803 | 25 | 211/222 |
| socks5://101.36.104.46:10808 | JP | 2397 | 20 | 202/244 |
| http://20.235.56.94:8080 | IN | 1249 | 19 | 29/30 |
| socks5://123.58.219.171:10808 | HK | 1887 | 10 | 183/244 |
| http://15.229.149.81:1080 | BR | 1868 | 8 | 92/146 |
| http://91.134.141.4:3128 | FR | 707 | 8 | 31/46 |
| http://16.28.101.55:2080 | ZA | 2111 | 8 | 67/184 |
| http://13.239.253.213:29050 | AU | 2460 | 7 | 45/156 |
| http://16.51.53.116:23517 | AU | 2634 | 7 | 61/160 |
| http://15.223.187.219:55865 | CA | 918 | 7 | 66/158 |
| http://51.85.44.162:31819 | IL | 1387 | 7 | 57/96 |
| http://3.26.199.107:1234 | AU | 2070 | 6 | 51/157 |
| http://13.239.253.213:3128 | AU | 2265 | 6 | 65/209 |
| http://18.231.126.121:15444 | BR | 1845 | 6 | 51/184 |
| http://35.183.29.62:8181 | CA | 846 | 6 | 70/212 |
| http://40.177.104.199:48086 | CA | 1126 | 6 | 63/211 |
| http://108.131.152.118:10000 | IE | 920 | 6 | 57/209 |
| http://51.16.4.39:1461 | IL | 1564 | 6 | 58/228 |
| http://51.16.4.39:47142 | IL | 1460 | 6 | 43/160 |
| http://18.142.95.213:8095 | SG | 2671 | 6 | 53/204 |
| http://18.222.28.236:1256 | US | 1176 | 6 | 45/116 |
| http://18.222.28.236:46232 | US | 934 | 6 | 40/115 |
| http://34.43.46.91:443 | US | 479 | 6 | 224/244 |
| http://16.28.101.55:8480 | ZA | 2147 | 6 | 47/161 |
| socks5://180.93.202.202:1080 | VN | 2182 | 6 | 6/6 |
| http://43.202.114.177:7428 | KR | 2909 | 5 | 73/158 |
| http://78.14.19.3:3128 | MX | 1815 | 5 | 63/204 |
| http://13.215.184.250:3128 | SG | 2091 | 5 | 58/130 |
| http://13.215.184.250:55059 | SG | 2087 | 5 | 35/112 |
| http://18.144.86.139:23407 | US | 1373 | 5 | 49/208 |
| http://13.245.161.189:51292 | ZA | 2875 | 5 | 58/204 |
| http://16.174.124.173:425 | CA | 1181 | 4 | 58/212 |
| http://35.183.78.223:58093 | CA | 988 | 4 | 57/142 |
| http://85.214.10.133:3128 | DE | 661 | 4 | 5/6 |
| http://141.94.22.37:3128 | FR | 1183 | 4 | 55/60 |
| http://203.86.122.227:3128 | HK | 2188 | 4 | 21/22 |
| http://202.58.77.131:7777 | ID | 3116 | 4 | 24/84 |
| http://43.207.113.167:7579 | JP | 2071 | 4 | 54/196 |
| http://187.245.214.245:999 | MX | 3802 | 4 | 4/4 |
| http://20.98.234.24:8080 | US | 259 | 4 | 47/48 |
| socks5://177.253.196.99:1080 | CO | 746 | 4 | 5/6 |
| socks5://62.210.91.185:1080 | FR | 711 | 4 | 4/4 |
| socks5://121.169.46.116:1090 | KR | 1279 | 4 | 161/244 |
| socks5://212.118.41.183:1080 | NL | 5710 | 4 | 4/4 |
| http://3.26.98.202:34927 | AU | 3231 | 3 | 5/7 |
| http://16.174.124.173:4499 | CA | 1245 | 3 | 39/146 |
| http://35.183.29.62:19094 | CA | 1488 | 3 | 43/159 |
| http://177.234.211.31:999 | EC | 3182 | 3 | 25/105 |
| http://18.170.45.5:34702 | GB | 998 | 3 | 35/166 |
| http://43.198.78.37:9571 | HK | 2859 | 3 | 54/211 |
| http://15.232.45.244:3127 | ID | 2901 | 3 | 56/204 |
| http://103.134.85.167:3128 | ID | 1162 | 3 | 5/18 |
| http://103.146.38.119:1111 | ID | 6893 | 3 | 12/36 |
| http://51.17.99.135:2024 | IL | 3582 | 3 | 58/161 |
| http://13.233.172.115:57644 | IN | 4129 | 3 | 21/62 |
| http://15.152.38.117:48871 | JP | 1880 | 3 | 61/208 |
| http://15.152.38.117:5773 | JP | 2184 | 3 | 37/184 |
| http://52.195.147.51:3128 | JP | 2344 | 3 | 69/208 |
| http://13.209.65.136:18108 | KR | 2318 | 3 | 43/142 |
| http://103.66.148.86:9999 | PK | 6866 | 3 | 18/98 |
| http://147.45.72.17:3128 | SE | 4839 | 3 | 3/3 |
| http://195.226.213.254:8888 | UA | 6140 | 3 | 92/242 |
| http://18.222.28.236:10000 | US | 1042 | 3 | 6/24 |
| http://34.43.46.91:80 | US | 985 | 3 | 232/244 |
| http://13.245.161.189:8095 | ZA | 2284 | 3 | 30/161 |
| http://13.245.183.150:31346 | ZA | 2024 | 3 | 33/161 |
| http://13.245.183.150:8182 | ZA | 2967 | 3 | 71/212 |
| socks5://91.107.179.68:10809 | DE | 890 | 3 | 97/177 |
| socks5://102.0.38.252:1080 | KE | 4265 | 3 | 3/3 |
| socks5://5.255.109.35:1080 | NL | 1006 | 3 | 5/6 |
| socks5://180.194.2.118:1080 | PH | 5835 | 3 | 4/5 |
| socks5://85.209.47.37:1080 | UA | 1709 | 3 | 3/3 |
| socks5://69.87.200.101:20040 | US | 2369 | 3 | 4/5 |
| http://109.236.45.95:8989 | AL | 1463 | 2 | 75/240 |
| http://3.26.98.202:40098 | AU | 2581 | 2 | 3/5 |
| http://3.26.199.107:9904 | AU | 1935 | 2 | 44/154 |
| http://16.26.208.68:1256 | AU | 3204 | 2 | 44/184 |
| http://16.26.208.68:18596 | AU | 2342 | 2 | 76/209 |
| http://16.51.5.77:16637 | AU | 2668 | 2 | 54/184 |
| http://16.51.53.116:8466 | AU | 2885 | 2 | 41/160 |
| http://18.230.23.72:25761 | BR | 1802 | 2 | 66/204 |
| http://18.230.23.72:26881 | BR | 1764 | 2 | 43/160 |
| http://18.231.214.206:14559 | BR | 2058 | 2 | 64/222 |
| http://40.177.104.199:38213 | CA | 1334 | 2 | 46/166 |
| http://8.129.19.10:8080 | CN | 1704 | 2 | 2/2 |
| http://111.192.56.237:8888 | CN | 1728 | 2 | 2/2 |
| http://114.244.216.117:8888 | CN | 7513 | 2 | 2/2 |
| http://114.246.170.131:8888 | CN | 2281 | 2 | 2/2 |
| http://131.221.43.211:4040 | CO | 5879 | 2 | 11/43 |
| http://18.157.159.247:13401 | DE | 1081 | 2 | 54/204 |
| http://38.50.165.125:999 | DO | 3555 | 2 | 58/219 |
| http://38.95.88.126:999 | DO | 4404 | 2 | 43/195 |
| http://177.234.217.235:999 | EC | 3550 | 2 | 118/213 |
| http://200.24.153.151:999 | EC | 5115 | 2 | 37/226 |
| http://41.65.103.168:8080 | EG | 4385 | 2 | 33/74 |
| http://45.240.232.61:8080 | EG | 3891 | 2 | 102/224 |
| http://197.164.101.10:1981 | EG | 5298 | 2 | 24/71 |
| http://15.217.214.40:41371 | ES | 1125 | 2 | 60/208 |
