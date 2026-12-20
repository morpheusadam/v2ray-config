# Proxy status

Generated 2026-12-20T17:45:06Z by `harvest.py`.

- **1209** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **2795** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **24468** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 127/600 (21%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2243 |
| socks5 | 549 |
| socks4 | 3 |

| country | entries |
|---|---|
| ID | 771 |
| US | 181 |
| CO | 149 |
| PH | 139 |
| MX | 124 |
| TH | 92 |
| BD | 84 |
| BR | 74 |
| TR | 73 |
| VE | 73 |
| RU | 70 |
| IN | 62 |
| UA | 53 |
| KE | 47 |
| PK | 45 |
| EC | 42 |
| PE | 40 |
| DO | 38 |
| VN | 37 |
| ZA | 29 |
| AR | 26 |
| CA | 25 |
| CL | 23 |
| JP | 22 |
| KH | 22 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 6 | 6 | 3 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 32 | 32 | 3 | 2026-12-20 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 71 | 71 | 21 | 2026-12-20 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 82 | 2026-12-20 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 64 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 294 | 294 | 37 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 323 | 323 | 16 | 2026-12-20 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 413 | 413 | 269 | 2026-12-20 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 475 | 475 | 150 | 2026-12-20 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 528 | 2026-12-20 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 452 | 2026-12-20 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1121 | 1121 | 270 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1132 | 2026-12-20 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1596 | 2026-12-20 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1866 | 1866 | 0 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2437 | 2437 | 286 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2629 | 2629 | 801 | 2026-12-20 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2697 | 2697 | 1750 | 2026-12-20 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 7464 | 7464 | 5720 | 2026-12-20 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 13281 | 13281 | 2055 | 2026-12-20 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://15.229.149.81:3128 | BR | 1860 | 44 | 127/171 |
| http://15.229.149.81:1080 | BR | 1661 | 25 | 109/163 |
| http://15.223.187.219:55865 | CA | 1434 | 24 | 83/175 |
| http://51.85.44.162:31819 | IL | 3962 | 24 | 74/113 |
| http://3.26.199.107:1234 | AU | 2223 | 23 | 68/174 |
| http://13.239.253.213:3128 | AU | 2774 | 23 | 82/226 |
| http://13.215.184.250:3128 | SG | 6519 | 22 | 75/147 |
| http://16.174.124.173:425 | CA | 1199 | 21 | 75/229 |
| http://141.94.22.37:3128 | FR | 490 | 21 | 72/77 |
| http://203.86.122.227:3128 | HK | 1298 | 21 | 38/39 |
| http://20.98.234.24:8080 | US | 78 | 21 | 64/65 |
| http://18.230.23.72:25761 | BR | 1620 | 19 | 83/221 |
| http://78.12.246.160:3128 | MX | 1841 | 19 | 55/177 |
| http://78.12.246.160:9906 | MX | 1470 | 19 | 66/177 |
| http://40.192.70.191:11223 | IN | 2371 | 17 | 51/105 |
| http://13.209.65.136:18108 | KR | 3004 | 16 | 59/159 |
| http://40.177.104.199:38213 | CA | 1191 | 15 | 62/183 |
| http://40.177.104.199:48086 | CA | 2650 | 15 | 79/228 |
| http://51.85.44.162:8089 | IL | 3649 | 14 | 63/111 |
| http://56.112.93.245:8142 | CA | 1824 | 13 | 69/177 |
| http://47.129.105.10:6147 | SG | 1965 | 13 | 74/178 |
| http://187.245.214.245:999 | MX | 971 | 9 | 17/21 |
| http://3.231.160.150:41552 | US | 1136 | 9 | 26/92 |
| http://18.230.23.72:26881 | BR | 2167 | 8 | 59/177 |
| http://56.112.93.245:32650 | CA | 2643 | 8 | 54/160 |
| http://190.12.150.244:999 | EC | 3092 | 8 | 194/257 |
| http://3.26.199.107:9904 | AU | 2229 | 7 | 60/171 |
| http://102.244.78.61:8085 | CM | 1285 | 7 | 114/151 |
| http://102.244.78.61:8087 | CM | 1292 | 7 | 110/151 |
| http://15.232.45.244:3127 | ID | 3162 | 7 | 70/221 |
| http://160.22.45.114:8080 | ID | 3540 | 7 | 76/120 |
| http://13.209.65.136:34155 | KR | 2863 | 7 | 43/128 |
| http://43.216.197.62:24344 | MY | 2862 | 7 | 44/123 |
| http://165.154.162.73:8888 | US | 2464 | 7 | 162/261 |
| http://154.59.56.72:999 | VE | 1680 | 7 | 158/220 |
| http://102.244.78.61:8083 | CM | 1333 | 6 | 116/149 |
| http://102.244.78.61:8089 | CM | 1339 | 6 | 110/149 |
| http://102.244.78.61:8090 | CM | 1347 | 6 | 111/153 |
| http://181.119.177.229:999 | GT | 1549 | 6 | 36/155 |
| http://176.111.37.5:39811 | HK | 2558 | 6 | 241/261 |
| socks5://45.137.98.74:1080 | DE | 3784 | 6 | 14/19 |
| http://13.239.253.213:29050 | AU | 3361 | 5 | 61/173 |
| http://157.100.63.247:999 | EC | 4847 | 5 | 26/58 |
| http://177.234.217.45:999 | EC | 4111 | 5 | 70/192 |
| http://13.203.226.116:4519 | IN | 3120 | 5 | 15/19 |
| http://52.195.147.51:3128 | JP | 2065 | 5 | 84/225 |
| http://49.156.44.115:8080 | KH | 3528 | 5 | 8/19 |
| socks5://27.110.158.162:1080 | PH | 2635 | 5 | 5/5 |
| http://102.244.78.61:8080 | CM | 1291 | 4 | 112/150 |
| http://102.244.78.61:8082 | CM | 1288 | 4 | 113/150 |
| http://190.85.43.6:8080 | CO | 6554 | 4 | 4/4 |
| http://177.234.217.85:999 | EC | 2794 | 4 | 58/116 |
| http://177.234.217.93:999 | EC | 4740 | 4 | 82/120 |
| http://181.188.203.40:999 | EC | 6275 | 4 | 74/158 |
| http://51.94.221.175:1857 | ES | 1122 | 4 | 71/202 |
| http://103.81.65.74:8585 | ID | 6383 | 4 | 31/131 |
| http://160.19.145.101:3127 | ID | 6492 | 4 | 40/259 |
| http://160.191.130.131:8080 | ID | 3509 | 4 | 28/101 |
| http://192.42.85.26:8080 | ID | 4611 | 4 | 54/249 |
| http://15.152.38.117:5773 | JP | 3166 | 4 | 50/201 |
| http://102.38.15.44:8080 | LY | 2519 | 4 | 17/95 |
| http://185.238.238.169:58080 | PL | 1898 | 4 | 88/183 |
| http://47.129.105.10:56945 | SG | 2107 | 4 | 61/178 |
| http://195.226.213.254:8888 | UA | 4706 | 4 | 100/259 |
| http://18.222.28.236:1256 | US | 1101 | 4 | 58/133 |
| http://18.222.28.236:46232 | US | 1065 | 4 | 49/132 |
| socks5://46.39.252.44:1080 | RU | 952 | 4 | 5/6 |
| socks5://43.130.38.45:51029 | US | 4811 | 4 | 48/259 |
| socks5://104.222.239.126:20081 | US | 6980 | 4 | 4/4 |
| http://177.11.151.185:12323 | BR | 5875 | 3 | 36/132 |
| http://177.23.152.193:18800 | BR | 7861 | 3 | 3/3 |
| http://38.156.14.66:999 | DO | 2887 | 3 | 16/56 |
| http://41.196.16.233:1976 | EG | 1011 | 3 | 9/11 |
| http://18.170.45.5:34702 | GB | 1051 | 3 | 45/183 |
| http://85.137.245.60:8888 | HK | 2522 | 3 | 9/12 |
| http://103.147.134.37:8082 | ID | 6404 | 3 | 20/55 |
| http://103.173.230.250:8080 | ID | 4824 | 3 | 26/150 |
| http://121.101.132.38:8090 | ID | 4439 | 3 | 26/59 |
| http://203.2.151.21:8080 | ID | 4984 | 3 | 16/89 |
| http://38.210.201.192:999 | MX | 3649 | 3 | 5/11 |
| http://187.172.50.220:999 | MX | 1605 | 3 | 15/21 |
| http://200.110.105.25:999 | MX | 4159 | 3 | 22/74 |
| http://49.157.158.178:8084 | PH | 3257 | 3 | 41/230 |
| http://112.198.132.107:8082 | PH | 6282 | 3 | 4/5 |
| http://152.32.83.253:8081 | PH | 6998 | 3 | 4/9 |
| http://206.42.117.129:8080 | PK | 7801 | 3 | 6/20 |
| http://45.177.16.130:999 | PY | 2574 | 3 | 68/259 |
| http://185.78.113.230:81 | RU | 6079 | 3 | 75/257 |
| http://18.217.248.118:8000 | US | 890 | 3 | 36/100 |
| http://154.59.56.74:999 | VE | 5769 | 3 | 151/224 |
| http://13.245.183.150:31346 | ZA | 2652 | 3 | 46/178 |
| socks5://118.179.136.122:9090 | BD | 2940 | 3 | 30/162 |
| socks5://163.61.54.211:1080 | ID | 5483 | 3 | 7/32 |
| socks5://102.17.10.186:1080 | MG | 2464 | 3 | 3/3 |
| socks5://187.251.238.198:1080 | MX | 4828 | 3 | 4/8 |
| socks5://129.222.104.91:1080 | NE | 6829 | 3 | 3/3 |
| socks5://213.6.241.27:1080 | PS | 1193 | 3 | 7/21 |
| socks5://195.91.129.101:1337 | RU | 6131 | 3 | 10/19 |
| socks5://46.160.90.7:1080 | UA | 1109 | 3 | 9/32 |
| socks5://95.47.149.79:8090 | UA | 2093 | 3 | 3/3 |
