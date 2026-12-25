# Proxy status

Generated 2026-12-25T22:36:30Z by `harvest.py`.

- **1583** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3712** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25483** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 158/600 (26%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 3111 |
| socks5 | 595 |
| socks4 | 6 |

| country | entries |
|---|---|
| ID | 940 |
| ?? | 575 |
| PH | 164 |
| CO | 158 |
| US | 148 |
| MX | 146 |
| BR | 111 |
| TH | 100 |
| IN | 96 |
| BD | 95 |
| VE | 90 |
| TR | 87 |
| PK | 63 |
| RU | 58 |
| UA | 51 |
| EC | 50 |
| KE | 49 |
| PE | 44 |
| DO | 43 |
| VN | 37 |
| CL | 31 |
| AR | 30 |
| ZA | 28 |
| KH | 26 |
| IR | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 9 | 9 | 2 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 75 | 75 | 1 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 80 | 80 | 9 | 2026-12-25 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2026-12-25 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 150 | 150 | 40 | 2026-12-25 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 60 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 184 | 184 | 33 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 371 | 371 | 51 | 2026-12-25 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-25 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 612 | 612 | 376 | 2026-12-25 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 445 | 2026-12-25 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1202 | 1202 | 80 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1128 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 1719 | 1719 | 175 | 2026-12-25 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1587 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 1926 | 1919 | 686 | 2026-12-25 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 2020 | 2020 | 302 | 2026-12-25 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2374 | 2367 | 1385 | 2026-12-25 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7772 | 7772 | 5940 | 2026-12-25 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 15301 | 15294 | 1898 | 2026-12-25 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 2930 | 55 | 138/182 |
| http://141.94.22.37:3128 | FR | 636 | 32 | 83/88 |
| http://78.12.246.160:9906 | MX | 5341 | 30 | 77/188 |
| http://176.111.37.5:39811 | HK | 996 | 17 | 252/272 |
| http://103.130.61.60:8081 | ID | 6036 | 11 | 11/11 |
| http://195.158.8.123:3128 | UZ | 2523 | 11 | 177/270 |
| http://38.188.247.12:999 | DO | 3415 | 10 | 49/115 |
| http://16.174.124.173:425 | CA | 1258 | 9 | 85/240 |
| http://85.137.245.60:8888 | HK | 2642 | 9 | 18/23 |
| http://78.14.19.3:3125 | MX | 2818 | 9 | 58/132 |
| http://78.14.19.3:3128 | MX | 1749 | 9 | 89/232 |
| http://43.212.249.212:3128 | TW | 2477 | 8 | 8/8 |
| http://13.239.253.213:3128 | AU | 3445 | 7 | 92/237 |
| http://16.174.124.173:4499 | CA | 2153 | 7 | 61/174 |
| http://102.244.78.61:8081 | CM | 1387 | 7 | 117/158 |
| http://18.157.159.247:13401 | DE | 1003 | 7 | 78/232 |
| http://63.180.203.233:37086 | DE | 868 | 7 | 86/232 |
| http://13.209.65.136:18108 | KR | 1931 | 7 | 67/170 |
| http://47.129.105.10:56945 | SG | 1794 | 7 | 68/189 |
| http://47.129.105.10:6147 | SG | 1797 | 7 | 81/189 |
| http://20.98.234.24:8080 | US | 213 | 7 | 74/76 |
| http://103.161.16.194:60099 | ?? | 2050 | 7 | 7/7 |
| socks5://57.128.231.218:1005 | PL | 6276 | 7 | 9/18 |
| socks5://57.128.231.218:1006 | PL | 4863 | 7 | 8/16 |
| socks5://57.128.231.218:1008 | PL | 2124 | 7 | 8/16 |
| socks5://57.128.231.218:1009 | PL | 6906 | 7 | 9/17 |
| socks5://78.154.184.205:1080 | UA | 1714 | 7 | 9/10 |
| http://18.230.23.72:25761 | BR | 1962 | 6 | 92/232 |
| http://43.198.78.37:9571 | HK | 2883 | 6 | 78/239 |
| http://78.12.246.160:3128 | MX | 5290 | 6 | 65/188 |
| http://42.96.12.16:55555 | ?? | 1615 | 6 | 6/6 |
| http://52.74.26.202:8080 | ?? | 1004 | 6 | 6/6 |
| http://161.248.56.240:3128 | ?? | 7477 | 6 | 6/6 |
| http://172.104.51.172:30000 | ?? | 1005 | 6 | 6/6 |
| socks5://110.34.3.158:1080 | NP | 2194 | 6 | 8/14 |
| http://63.180.203.233:1976 | DE | 957 | 5 | 57/184 |
| http://45.245.208.180:8080 | EG | 1174 | 5 | 99/145 |
| http://51.94.221.175:1857 | ES | 2547 | 5 | 79/213 |
| http://160.19.18.165:8181 | ID | 4088 | 5 | 64/172 |
| http://52.195.147.51:3128 | JP | 2031 | 5 | 91/236 |
| http://43.202.114.177:31192 | KR | 2287 | 5 | 77/182 |
| http://43.202.114.177:7428 | KR | 3006 | 5 | 96/186 |
| http://18.222.28.236:1256 | US | 1113 | 5 | 68/144 |
| http://38.172.181.0:999 | VE | 2935 | 5 | 103/179 |
| http://154.59.56.72:999 | VE | 2768 | 5 | 166/231 |
| http://187.245.214.246:999 | ?? | 1739 | 5 | 6/8 |
| http://194.224.186.253:8000 | ?? | 953 | 5 | 5/5 |
| http://45.65.137.218:999 | CO | 3935 | 4 | 134/237 |
| http://177.234.217.82:999 | EC | 7045 | 4 | 64/169 |
| http://217.52.247.69:1976 | EG | 1165 | 4 | 6/9 |
| http://45.186.106.145:3128 | GT | 3432 | 4 | 40/105 |
| http://103.146.38.53:1080 | ID | 5678 | 4 | 36/182 |
| http://103.188.173.66:8080 | ID | 5839 | 4 | 42/129 |
| http://103.255.132.92:8080 | ID | 3891 | 4 | 15/45 |
| http://108.137.124.195:8998 | ID | 5935 | 4 | 84/231 |
| http://180.191.98.117:8080 | PH | 3025 | 4 | 5/8 |
| http://43.156.237.221:80 | SG | 1450 | 4 | 67/270 |
| http://34.229.190.39:32187 | US | 992 | 4 | 16/67 |
| http://165.85.253.72:8081 | US | 871 | 4 | 6/8 |
| http://13.245.161.189:51292 | ZA | 4470 | 4 | 80/232 |
| http://20.46.182.95:8080 | ?? | 679 | 4 | 4/4 |
| http://36.88.29.58:8080 | ?? | 7240 | 4 | 4/4 |
| http://116.80.49.179:6000 | ?? | 2762 | 4 | 5/6 |
| http://187.245.214.242:999 | ?? | 3951 | 4 | 4/4 |
| http://200.125.170.222:999 | ?? | 7103 | 4 | 5/7 |
| socks5://185.47.162.118:1080 | HU | 2863 | 4 | 9/18 |
| socks5://95.56.242.36:1080 | KZ | 3698 | 4 | 13/47 |
| socks5://187.251.233.237:1080 | MX | 361 | 4 | 10/16 |
| socks5://91.237.241.106:1080 | UA | 5105 | 4 | 12/22 |
| socks5://194.176.97.161:1080 | UA | 2804 | 4 | 8/14 |
| http://201.190.178.191:8080 | AR | 2544 | 3 | 65/205 |
| http://16.51.5.77:58605 | AU | 3984 | 3 | 85/236 |
| http://103.161.151.157:8080 | BD | 5714 | 3 | 10/22 |
| http://103.179.181.253:8080 | BD | 5108 | 3 | 9/18 |
| http://138.252.181.109:3128 | BD | 4815 | 3 | 7/11 |
| http://15.229.149.81:1080 | BR | 2155 | 3 | 117/174 |
| http://18.230.23.72:26881 | BR | 1936 | 3 | 66/188 |
| http://179.125.61.201:8080 | BR | 3814 | 3 | 24/103 |
| http://111.196.25.0:8888 | CN | 4636 | 3 | 6/8 |
| http://114.244.209.11:8888 | CN | 2283 | 3 | 5/8 |
| http://38.19.43.105:999 | CO | 5745 | 3 | 23/120 |
| http://45.65.138.48:999 | CO | 4614 | 3 | 149/272 |
| http://45.175.139.26:999 | CO | 4817 | 3 | 9/30 |
| http://181.119.84.122:8080 | CO | 5035 | 3 | 22/57 |
| http://38.44.17.142:999 | DO | 4133 | 3 | 42/64 |
| http://38.156.14.66:999 | DO | 3944 | 3 | 20/67 |
| http://38.156.89.76:999 | DO | 4262 | 3 | 35/138 |
| http://45.186.6.104:3128 | EC | 655 | 3 | 234/250 |
| http://181.78.195.136:999 | EC | 6554 | 3 | 12/18 |
| http://181.78.195.137:999 | EC | 6010 | 3 | 106/272 |
| http://197.164.101.11:1976 | EG | 1943 | 3 | 39/72 |
| http://197.164.101.14:1976 | EG | 7693 | 3 | 90/244 |
| http://35.43.246.3:28152 | ES | 1251 | 3 | 31/87 |
| http://51.94.221.175:44704 | ES | 3522 | 3 | 16/53 |
| http://37.187.109.70:10111 | FR | 5298 | 3 | 96/272 |
| http://27.112.66.122:8181 | ID | 4543 | 3 | 30/107 |
| http://36.50.92.164:8080 | ID | 2177 | 3 | 27/112 |
| http://103.133.26.50:8080 | ID | 1342 | 3 | 117/173 |
| http://103.133.26.72:8080 | ID | 2413 | 3 | 134/198 |
| http://103.133.26.73:3128 | ID | 1395 | 3 | 152/250 |
