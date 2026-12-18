# Proxy status

Generated 2026-12-18T18:12:44Z by `harvest.py`.

- **1030** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2413** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25040** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 126/600 (21%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 1855 |
| socks5 | 527 |
| socks4 | 31 |

| country | entries |
|---|---|
| ID | 558 |
| ?? | 270 |
| US | 158 |
| CO | 109 |
| PH | 98 |
| MX | 95 |
| BD | 68 |
| RU | 60 |
| BR | 57 |
| VE | 55 |
| TR | 54 |
| TH | 52 |
| IN | 44 |
| PK | 43 |
| EC | 37 |
| UA | 37 |
| VN | 30 |
| AR | 27 |
| CA | 27 |
| DO | 27 |
| JP | 24 |
| PE | 24 |
| HK | 22 |
| AU | 21 |
| ZA | 21 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 2 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 69 | 69 | 12 | 2026-12-18 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-18 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 105 | 105 | 28 | 2026-12-18 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 81 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 314 | 314 | 67 | 2026-12-18 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 427 | 427 | 283 | 2026-12-18 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-18 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 451 | 2026-12-18 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 842 | 842 | 201 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 948 | 948 | 163 | 2026-12-18 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 1065 | 1065 | 445 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1098 | 2026-12-18 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1719 | 1719 | 0 | 2026-12-18 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1592 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1876 | 1876 | 260 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2083 | 2083 | 746 | 2026-12-18 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2121 | 2121 | 1364 | 2026-12-18 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7210 | 7210 | 5653 | 2026-12-18 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14394 | 14394 | 2754 | 2026-12-18 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1927 | 40 | 123/167 |
| http://15.229.149.81:1080 | BR | 2344 | 21 | 105/159 |
| http://16.28.101.55:2080 | ZA | 2128 | 21 | 80/197 |
| http://16.51.53.116:23517 | AU | 6242 | 20 | 74/173 |
| http://15.223.187.219:55865 | CA | 990 | 20 | 79/171 |
| http://51.85.44.162:31819 | IL | 1631 | 20 | 70/109 |
| http://3.26.199.107:1234 | AU | 2085 | 19 | 64/170 |
| http://13.239.253.213:3128 | AU | 2607 | 19 | 78/222 |
| http://51.16.4.39:1461 | IL | 2562 | 19 | 71/241 |
| http://78.14.19.3:3128 | MX | 1576 | 18 | 76/217 |
| http://13.215.184.250:3128 | SG | 2617 | 18 | 71/143 |
| http://16.174.124.173:425 | CA | 1510 | 17 | 71/225 |
| http://35.183.78.223:58093 | CA | 1570 | 17 | 70/155 |
| http://141.94.22.37:3128 | FR | 834 | 17 | 68/73 |
| http://203.86.122.227:3128 | HK | 4129 | 17 | 34/35 |
| http://43.207.113.167:7579 | JP | 3774 | 17 | 67/209 |
| http://20.98.234.24:8080 | US | 454 | 17 | 60/61 |
| http://43.198.78.37:9571 | HK | 2182 | 16 | 67/224 |
| http://16.26.208.68:18596 | AU | 2924 | 15 | 89/222 |
| http://18.230.23.72:25761 | BR | 1864 | 15 | 79/217 |
| http://18.157.159.247:13401 | DE | 2985 | 15 | 67/217 |
| http://43.202.114.177:31192 | KR | 1889 | 15 | 66/167 |
| http://78.12.136.220:443 | MX | 1190 | 15 | 59/179 |
| http://78.12.246.160:3128 | MX | 2241 | 15 | 51/173 |
| http://78.12.246.160:9906 | MX | 1880 | 15 | 62/173 |
| http://16.51.5.77:58605 | AU | 2313 | 14 | 75/221 |
| http://108.137.124.195:8998 | ID | 2379 | 13 | 73/216 |
| http://40.192.70.191:11223 | IN | 2749 | 13 | 47/101 |
| http://40.192.70.191:4980 | IN | 2020 | 13 | 37/87 |
| http://78.14.19.3:3125 | MX | 1173 | 13 | 46/117 |
| http://35.183.78.223:6666 | CA | 1433 | 12 | 57/153 |
| http://13.209.65.136:18108 | KR | 3421 | 12 | 55/155 |
| http://40.177.104.199:38213 | CA | 1339 | 11 | 58/179 |
| http://40.177.104.199:48086 | CA | 1380 | 11 | 75/224 |
| http://51.85.44.162:8089 | IL | 1525 | 10 | 59/107 |
| http://13.245.183.150:8182 | ZA | 7855 | 10 | 83/225 |
| http://18.231.126.121:15444 | BR | 2106 | 9 | 63/197 |
| http://35.183.29.62:8181 | CA | 2156 | 9 | 81/225 |
| http://56.112.93.245:8142 | CA | 1067 | 9 | 65/173 |
| http://43.216.197.62:26130 | MY | 1966 | 9 | 83/225 |
| http://47.129.105.10:6147 | SG | 2225 | 9 | 70/174 |
| http://18.144.86.139:23407 | US | 1035 | 9 | 59/221 |
| http://217.52.247.87:1976 | EG | 1344 | 7 | 7/7 |
| http://43.198.78.37:48065 | HK | 3721 | 7 | 46/213 |
| http://13.208.246.143:46557 | JP | 4916 | 6 | 73/217 |
| http://45.65.138.48:999 | CO | 3172 | 5 | 141/257 |
| http://177.234.217.92:999 | EC | 1431 | 5 | 70/106 |
| http://41.196.16.233:1976 | EG | 1518 | 5 | 6/7 |
| http://15.217.107.97:45779 | ES | 1382 | 5 | 55/167 |
| http://15.217.214.40:41371 | ES | 4214 | 5 | 71/221 |
| http://103.179.253.43:8181 | ID | 5873 | 5 | 39/172 |
| http://15.152.38.117:48871 | JP | 1752 | 5 | 73/221 |
| http://43.207.113.167:4921 | JP | 4430 | 5 | 60/208 |
| http://116.80.93.161:3172 | JP | 4824 | 5 | 5/5 |
| http://187.245.214.245:999 | MX | 6690 | 5 | 13/17 |
| http://3.231.160.150:41552 | US | 2703 | 5 | 22/88 |
| http://44.200.234.67:17046 | US | 944 | 5 | 61/217 |
| http://16.28.101.55:8480 | ZA | 2789 | 5 | 59/174 |
| socks5://101.36.104.46:10808 | JP | 944 | 5 | 214/257 |
| socks5://160.119.151.50:1080 | UG | 3421 | 5 | 5/5 |
| http://18.230.23.72:26881 | BR | 1856 | 4 | 55/173 |
| http://56.112.92.32:11980 | CA | 2926 | 4 | 44/167 |
| http://56.112.92.32:4904 | CA | 982 | 4 | 57/167 |
| http://56.112.93.245:32650 | CA | 1079 | 4 | 50/156 |
| http://190.12.150.244:999 | EC | 2977 | 4 | 190/253 |
| http://103.175.238.206:8082 | ID | 6458 | 4 | 53/194 |
| http://116.80.96.95:3172 | JP | 3777 | 4 | 5/8 |
| http://78.12.136.220:54515 | MX | 1059 | 4 | 46/167 |
| http://103.253.18.6:8080 | PK | 7282 | 4 | 36/167 |
| http://18.222.231.188:9999 | US | 1226 | 4 | 12/40 |
| http://54.198.140.56:8049 | US | 961 | 4 | 14/30 |
| http://38.51.221.17:999 | VE | 4391 | 4 | 53/218 |
| http://38.224.153.28:999 | VE | 7948 | 4 | 17/87 |
| socks5://123.58.219.171:10808 | HK | 1193 | 4 | 191/257 |
| socks5://121.169.46.116:1090 | KR | 4823 | 4 | 170/257 |
| socks5://213.6.193.82:1080 | PS | 5033 | 4 | 4/4 |
| socks5://195.91.129.101:1337 | RU | 2501 | 4 | 7/15 |
| http://181.209.110.27:999 | AR | 3948 | 3 | 36/166 |
| http://201.190.178.191:8080 | AR | 3569 | 3 | 57/190 |
| http://3.26.199.107:9904 | AU | 1882 | 3 | 56/167 |
| http://16.26.208.68:1256 | AU | 2432 | 3 | 54/197 |
| http://16.51.53.116:8466 | AU | 5815 | 3 | 53/173 |
| http://18.231.214.206:14559 | BR | 2275 | 3 | 74/235 |
| http://18.231.214.206:443 | BR | 3536 | 3 | 46/173 |
| http://15.223.187.219:35507 | CA | 1201 | 3 | 56/170 |
| http://102.244.78.61:8085 | CM | 1546 | 3 | 110/147 |
| http://102.244.78.61:8086 | CM | 1584 | 3 | 105/145 |
| http://102.244.78.61:8087 | CM | 1547 | 3 | 106/147 |
| http://102.244.78.61:8088 | CM | 1523 | 3 | 108/145 |
| http://177.234.217.235:999 | EC | 3047 | 3 | 125/226 |
| http://181.78.195.136:999 | EC | 6908 | 3 | 3/3 |
| http://35.43.85.195:443 | ES | 1496 | 3 | 32/73 |
| http://18.175.170.244:23666 | GB | 1182 | 3 | 60/169 |
| http://18.175.170.244:59238 | GB | 1207 | 3 | 35/167 |
| http://85.137.245.60:8888 | HK | 4622 | 3 | 6/8 |
| http://15.232.45.244:3127 | ID | 2548 | 3 | 66/217 |
| http://15.232.45.244:38353 | ID | 2638 | 3 | 54/212 |
| http://43.245.249.22:7878 | ID | 1449 | 3 | 30/133 |
| http://103.161.1.114:1111 | ID | 7460 | 3 | 32/110 |
| http://160.22.45.114:8080 | ID | 3041 | 3 | 72/116 |
