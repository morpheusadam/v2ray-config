# Proxy status

Generated 2026-12-18T23:04:30Z by `harvest.py`.

- **2365** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3179** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25351** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 171/600 (28%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2603 |
| socks5 | 568 |
| socks4 | 8 |

| country | entries |
|---|---|
| ID | 806 |
| ?? | 384 |
| PH | 165 |
| US | 143 |
| CO | 122 |
| MX | 120 |
| TH | 92 |
| BD | 86 |
| VE | 86 |
| BR | 83 |
| RU | 82 |
| IN | 70 |
| TR | 68 |
| PK | 58 |
| EC | 49 |
| VN | 42 |
| UA | 41 |
| PE | 38 |
| AR | 34 |
| DO | 30 |
| KE | 28 |
| JP | 26 |
| CL | 25 |
| CA | 22 |
| KH | 22 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 8 | 8 | 2 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 115 | 115 | 25 | 2026-12-18 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 45 | 2026-12-18 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 71 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 356 | 356 | 76 | 2026-12-18 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 531 | 531 | 373 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 449 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1118 | 1118 | 411 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 1206 | 1206 | 279 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1099 | 2026-12-18 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1721 | 1721 | 54 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1817 | 1817 | 205 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 2032 | 2032 | 478 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2119 | 2119 | 761 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2232 | 2232 | 1374 | 2026-12-18 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7210 | 7210 | 5643 | 2026-12-18 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14394 | 14394 | 2504 | 2026-12-18 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2254 | 41 | 124/168 |
| http://15.229.149.81:1080 | BR | 2273 | 22 | 106/160 |
| http://16.28.101.55:2080 | ZA | 2339 | 22 | 81/198 |
| http://16.51.53.116:23517 | AU | 3059 | 21 | 75/174 |
| http://15.223.187.219:55865 | CA | 1509 | 21 | 80/172 |
| http://51.85.44.162:31819 | IL | 1839 | 21 | 71/110 |
| http://3.26.199.107:1234 | AU | 2063 | 20 | 65/171 |
| http://13.239.253.213:3128 | AU | 2155 | 20 | 79/223 |
| http://51.16.4.39:1461 | IL | 1610 | 20 | 72/242 |
| http://78.14.19.3:3128 | MX | 1141 | 19 | 77/218 |
| http://13.215.184.250:3128 | SG | 5321 | 19 | 72/144 |
| http://16.174.124.173:425 | CA | 1231 | 18 | 72/226 |
| http://35.183.78.223:58093 | CA | 1588 | 18 | 71/156 |
| http://141.94.22.37:3128 | FR | 807 | 18 | 69/74 |
| http://203.86.122.227:3128 | HK | 962 | 18 | 35/36 |
| http://43.207.113.167:7579 | JP | 2095 | 18 | 68/210 |
| http://20.98.234.24:8080 | US | 455 | 18 | 61/62 |
| http://43.198.78.37:9571 | HK | 2867 | 17 | 68/225 |
| http://16.26.208.68:18596 | AU | 3810 | 16 | 90/223 |
| http://18.230.23.72:25761 | BR | 2247 | 16 | 80/218 |
| http://18.157.159.247:13401 | DE | 1283 | 16 | 68/218 |
| http://43.202.114.177:31192 | KR | 3151 | 16 | 67/168 |
| http://78.12.136.220:443 | MX | 1160 | 16 | 60/180 |
| http://78.12.246.160:3128 | MX | 1048 | 16 | 52/174 |
| http://78.12.246.160:9906 | MX | 1059 | 16 | 63/174 |
| http://16.51.5.77:58605 | AU | 2028 | 15 | 76/222 |
| http://108.137.124.195:8998 | ID | 2002 | 14 | 74/217 |
| http://40.192.70.191:11223 | IN | 2226 | 14 | 48/102 |
| http://40.192.70.191:4980 | IN | 2517 | 14 | 38/88 |
| http://78.14.19.3:3125 | MX | 1263 | 14 | 47/118 |
| http://35.183.78.223:6666 | CA | 843 | 13 | 58/154 |
| http://13.209.65.136:18108 | KR | 1895 | 13 | 56/156 |
| http://40.177.104.199:38213 | CA | 1816 | 12 | 59/180 |
| http://40.177.104.199:48086 | CA | 1151 | 12 | 76/225 |
| http://51.85.44.162:8089 | IL | 1788 | 11 | 60/108 |
| http://13.245.183.150:8182 | ZA | 2862 | 11 | 84/226 |
| http://56.112.93.245:8142 | CA | 1656 | 10 | 66/174 |
| http://43.216.197.62:26130 | MY | 2584 | 10 | 84/226 |
| http://47.129.105.10:6147 | SG | 1917 | 10 | 71/175 |
| http://18.144.86.139:23407 | US | 1353 | 10 | 60/222 |
| http://13.208.246.143:46557 | JP | 1837 | 7 | 74/218 |
| http://45.65.138.48:999 | CO | 2284 | 6 | 142/258 |
| http://177.234.217.92:999 | EC | 1679 | 6 | 71/107 |
| http://15.217.214.40:41371 | ES | 2635 | 6 | 72/222 |
| http://15.152.38.117:48871 | JP | 1531 | 6 | 74/222 |
| http://43.207.113.167:4921 | JP | 2240 | 6 | 61/209 |
| http://116.80.93.161:3172 | JP | 2729 | 6 | 6/6 |
| http://187.245.214.245:999 | MX | 2422 | 6 | 14/18 |
| http://3.231.160.150:41552 | US | 1610 | 6 | 23/89 |
| http://44.200.234.67:17046 | US | 3911 | 6 | 62/218 |
| http://16.28.101.55:8480 | ZA | 3112 | 6 | 60/175 |
| socks5://101.36.104.46:10808 | JP | 970 | 6 | 215/258 |
| socks5://160.119.151.50:1080 | UG | 2343 | 6 | 6/6 |
| http://18.230.23.72:26881 | BR | 1983 | 5 | 56/174 |
| http://56.112.92.32:11980 | CA | 2812 | 5 | 45/168 |
| http://56.112.92.32:4904 | CA | 2829 | 5 | 58/168 |
| http://56.112.93.245:32650 | CA | 2948 | 5 | 51/157 |
| http://190.12.150.244:999 | EC | 1688 | 5 | 191/254 |
| http://103.175.238.206:8082 | ID | 1257 | 5 | 54/195 |
| http://116.80.96.95:3172 | JP | 1714 | 5 | 6/9 |
| http://78.12.136.220:54515 | MX | 1980 | 5 | 47/168 |
| http://18.222.231.188:9999 | US | 1026 | 5 | 13/41 |
| http://54.198.140.56:8049 | US | 1345 | 5 | 15/31 |
| http://38.51.221.17:999 | VE | 1946 | 5 | 54/219 |
| socks5://123.58.219.171:10808 | HK | 1444 | 5 | 192/258 |
| socks5://121.169.46.116:1090 | KR | 1147 | 5 | 171/258 |
| http://201.190.178.191:8080 | AR | 5217 | 4 | 58/191 |
| http://3.26.199.107:9904 | AU | 1857 | 4 | 57/168 |
| http://16.26.208.68:1256 | AU | 3240 | 4 | 55/198 |
| http://16.51.53.116:8466 | AU | 2618 | 4 | 54/174 |
| http://18.231.214.206:14559 | BR | 1892 | 4 | 75/236 |
| http://18.231.214.206:443 | BR | 2758 | 4 | 47/174 |
| http://15.223.187.219:35507 | CA | 1145 | 4 | 57/171 |
| http://102.244.78.61:8085 | CM | 6605 | 4 | 111/148 |
| http://102.244.78.61:8087 | CM | 6590 | 4 | 107/148 |
| http://102.244.78.61:8088 | CM | 7212 | 4 | 109/146 |
| http://177.234.217.235:999 | EC | 4121 | 4 | 126/227 |
| http://181.78.195.136:999 | EC | 2647 | 4 | 4/4 |
| http://35.43.85.195:443 | ES | 1111 | 4 | 33/74 |
| http://18.175.170.244:23666 | GB | 1024 | 4 | 61/170 |
| http://18.175.170.244:59238 | GB | 1435 | 4 | 36/168 |
| http://15.232.45.244:3127 | ID | 2701 | 4 | 67/218 |
| http://15.232.45.244:38353 | ID | 2616 | 4 | 55/213 |
| http://160.22.45.114:8080 | ID | 1170 | 4 | 73/117 |
| http://51.16.4.39:47142 | IL | 1624 | 4 | 54/174 |
| http://51.17.99.135:2024 | IL | 1626 | 4 | 70/175 |
| http://51.17.99.135:42052 | IL | 1822 | 4 | 45/160 |
| http://13.209.65.136:34155 | KR | 4088 | 4 | 40/125 |
| http://43.216.197.62:24344 | MY | 2596 | 4 | 41/120 |
| http://131.222.213.80:8080 | TR | 5080 | 4 | 4/4 |
| http://165.154.162.73:8888 | US | 842 | 4 | 159/258 |
| http://154.59.56.72:999 | VE | 4933 | 4 | 155/217 |
| http://154.59.56.73:999 | VE | 2730 | 4 | 156/230 |
| http://154.59.56.76:999 | VE | 2647 | 4 | 151/218 |
| http://154.59.56.78:999 | VE | 1764 | 4 | 146/214 |
| socks5://177.253.209.58:1080 | CO | 927 | 4 | 4/4 |
| socks5://124.41.240.190:1080 | NP | 3034 | 4 | 4/4 |
| socks5://176.122.106.90:1080 | UA | 6654 | 4 | 7/13 |
| http://138.117.13.129:999 | AR | 1951 | 3 | 24/90 |
| http://168.194.34.196:9001 | AR | 5155 | 3 | 105/256 |
