# Proxy status

Generated 2027-01-01T23:12:58Z by `harvest.py`.

- **1028** endpoints opened a TLS tunnel to `raw.githubusercontent.com` this run
- **3278** entries in `all.txt` (a proxy is kept until it fails 3 runs running)
- **25654** endpoints on record
- retirement age: **12 days** with no successful request
- **density: 130/600 (22%)** — of a random sample of the shipped file, how many worked on a second pass

The test is the app's own: handshake, TLS with SNI, `Range: bytes=0-15`, HTTP 206
or 200, non-empty body, all inside eight seconds. A proxy that answers a generic
liveness check but refuses `CONNECT` — the commonest false positive there is —
fails here, which is the point.

Entries are **not** sorted by speed. The app draws 600 at random and shuffles first,
so ranking is discarded; what matters is the share of the file that works, and the
order is chosen to make the daily diff readable instead.

| protocol | entries |
|---|---|
| http | 2814 |
| socks5 | 459 |
| socks4 | 5 |

| country | entries |
|---|---|
| ID | 959 |
| PH | 177 |
| ?? | 167 |
| CO | 146 |
| MX | 144 |
| TH | 118 |
| IN | 107 |
| BR | 103 |
| TR | 96 |
| US | 91 |
| BD | 89 |
| VE | 74 |
| RU | 64 |
| KE | 61 |
| PK | 60 |
| EC | 47 |
| DO | 44 |
| UA | 44 |
| PE | 43 |
| ZA | 38 |
| CL | 37 |
| VN | 35 |
| AR | 34 |
| EG | 26 |
| JP | 25 |

## Sources

A source that has moved returns 404 and yields nothing, which in a log looks
exactly like a quiet day. Anything reading **0 usable** here is worth replacing.

| source | http | lines | usable | new this run | last yielded |
|---|---|---|---|---|---|
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS5_RAW.txt | 206 | 7 | 7 | 1 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks5.txt | 206 | 21 | 21 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/http.txt | 206 | 73 | 73 | 12 | 2027-01-01 |
| https://raw.githubusercontent.com/prxchk/proxy-list/main/all.txt | 206 | 100 | 100 | 81 | 2027-01-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/HTTPS_RAW.txt | 206 | 136 | 136 | 35 | 2027-01-01 |
| https://raw.githubusercontent.com/roosterkid/openproxylist/main/SOCKS4_RAW.txt | 206 | 150 | 150 | 47 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/socks4.txt | 206 | 168 | 168 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks5.txt | 206 | 247 | 247 | 105 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks5.txt | 206 | 270 | 270 | 1 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks5.txt | 206 | 348 | 348 | 38 | 2027-01-01 |
| https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt | 206 | 400 | 400 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks5.txt | 206 | 405 | 405 | 160 | 2027-01-01 |
| https://raw.githubusercontent.com/vakhov/fresh-proxy-list/master/http.txt | 206 | 528 | 528 | 0 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/http.txt | 206 | 554 | 554 | 527 | 2027-01-01 |
| https://raw.githubusercontent.com/zloi-user/hideip.me/main/socks4.txt | 206 | 618 | 618 | 138 | 2027-01-01 |
| https://raw.githubusercontent.com/rdavydov/proxy-list/main/proxies/socks4.txt | 206 | 630 | 630 | 444 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt | 206 | 751 | 751 | 551 | 2027-01-01 |
| https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt | 206 | 1034 | 1034 | 177 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-socks4.txt | 206 | 1603 | 1603 | 1118 | 2027-01-01 |
| https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies-http.txt | 206 | 1801 | 1801 | 1584 | 2027-01-01 |
| https://raw.githubusercontent.com/sunny9577/proxy-scraper/master/generated/http_proxies.txt | 206 | 1917 | 1917 | 255 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks5.txt | 206 | 2202 | 2202 | 145 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/socks4.txt | 206 | 2513 | 2506 | 664 | 2027-01-01 |
| https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt | 206 | 2634 | 2627 | 1694 | 2027-01-01 |
| https://raw.githubusercontent.com/hookzof/socks5_list/master/proxy.txt | 206 | 8053 | 8053 | 6266 | 2027-01-01 |
| https://raw.githubusercontent.com/proxifly/free-proxy-list/main/proxies/all/data.txt | 206 | 14502 | 14495 | 1483 | 2027-01-01 |

## Longest-running entries

Consecutive successful runs is the only signal here that predicts tomorrow.

| proxy | country | ms | streak | successes/checks |
|---|---|---|---|---|
| http://141.94.22.37:3128 | FR | 1197 | 46 | 97/102 |
| http://43.212.249.212:3128 | TW | 1943 | 22 | 22/22 |
| socks5://57.128.231.218:1006 | PL | 2399 | 21 | 22/30 |
| socks5://57.128.231.218:1009 | PL | 6578 | 21 | 23/31 |
| http://52.74.26.202:8080 | SG | 1040 | 20 | 20/20 |
| http://42.96.12.16:55555 | VN | 1664 | 20 | 20/20 |
| http://43.212.249.212:80 | TW | 1864 | 14 | 14/14 |
| socks5://57.128.231.218:1007 | PL | 2568 | 12 | 20/30 |
| http://13.209.65.136:18108 | KR | 2354 | 11 | 80/184 |
| http://102.244.78.61:8081 | CM | 1389 | 10 | 130/172 |
| http://102.244.78.61:8082 | CM | 1442 | 10 | 134/175 |
| http://102.244.78.61:8089 | CM | 1378 | 10 | 130/174 |
| http://102.244.78.61:8090 | CM | 1442 | 10 | 132/178 |
| http://15.229.149.81:3128 | BR | 1988 | 9 | 151/196 |
| http://217.52.247.73:1981 | EG | 1102 | 9 | 13/27 |
| http://103.161.16.194:60099 | VN | 6939 | 8 | 19/21 |
| http://40.192.70.191:11223 | IN | 3018 | 6 | 71/130 |
| http://206.135.52.21:8080 | MX | 6228 | 6 | 22/50 |
| http://102.244.78.61:8080 | CM | 1392 | 5 | 132/175 |
| http://102.244.78.61:8083 | CM | 1417 | 5 | 135/174 |
| http://102.244.78.61:8084 | CM | 1381 | 5 | 126/174 |
| http://102.244.78.61:8085 | CM | 1376 | 5 | 134/176 |
| http://102.244.78.61:8086 | CM | 1349 | 5 | 126/174 |
| http://102.244.78.61:8087 | CM | 1372 | 5 | 130/176 |
| http://102.244.78.61:8088 | CM | 1353 | 5 | 130/174 |
| http://41.65.103.168:8080 | EG | 3453 | 5 | 54/116 |
| http://160.20.38.58:3125 | ID | 6375 | 5 | 43/132 |
| http://110.173.190.153:8080 | IN | 2441 | 5 | 5/5 |
| http://130.250.199.73:999 | MX | 4578 | 5 | 24/88 |
| http://120.28.192.201:8081 | PH | 7008 | 5 | 14/45 |
| http://161.22.32.31:8080 | VE | 1604 | 5 | 86/164 |
| socks5://103.191.218.119:69 | ID | 6744 | 5 | 79/272 |
| http://200.110.218.13:999 | AR | 7381 | 4 | 7/22 |
| http://143.95.220.183:8888 | BR | 3421 | 4 | 4/4 |
| http://45.167.124.250:999 | CO | 4832 | 4 | 5/6 |
| http://157.15.67.180:7777 | ID | 3235 | 4 | 8/19 |
| http://160.22.134.73:1111 | ID | 7034 | 4 | 33/136 |
| http://43.207.113.167:7579 | JP | 4655 | 4 | 87/238 |
| http://52.195.147.51:3128 | JP | 2747 | 4 | 104/250 |
| http://13.209.65.136:34155 | KR | 2305 | 4 | 61/153 |
| http://189.196.45.158:999 | MX | 3397 | 4 | 42/148 |
| http://206.135.47.110:999 | MX | 4882 | 4 | 78/157 |
| http://185.238.238.113:58080 | PL | 6455 | 4 | 84/255 |
| http://183.89.202.45:8081 | TH | 4254 | 4 | 41/111 |
| http://43.213.79.120:3128 | TW | 2474 | 4 | 13/16 |
| http://18.217.248.118:8000 | US | 899 | 4 | 56/125 |
| http://34.221.124.45:53980 | US | 5243 | 4 | 4/4 |
| http://34.221.124.45:8080 | US | 2637 | 4 | 4/4 |
| http://44.249.13.48:3128 | US | 1334 | 4 | 4/4 |
| socks5://122.187.52.182:1080 | IN | 3243 | 4 | 4/4 |
| http://190.123.83.137:999 | AR | 5730 | 3 | 90/123 |
| http://168.194.147.18:8080 | BR | 4193 | 3 | 8/20 |
| http://187.110.232.118:8080 | BR | 3957 | 3 | 16/82 |
| http://177.93.33.55:999 | CO | 1746 | 3 | 43/107 |
| http://179.1.126.45:999 | CO | 1644 | 3 | 7/27 |
| http://38.41.184.73:999 | DO | 7037 | 3 | 47/159 |
| http://38.188.247.12:999 | DO | 1655 | 3 | 57/129 |
| http://179.49.202.42:999 | DO | 7671 | 3 | 18/77 |
| http://177.234.217.85:999 | EC | 7286 | 3 | 69/141 |
| http://51.94.221.175:44704 | ES | 3416 | 3 | 21/67 |
| http://45.186.106.145:3128 | GT | 2701 | 3 | 49/119 |
| http://138.118.106.237:999 | GT | 7605 | 3 | 22/180 |
| http://103.144.18.84:3128 | ID | 3107 | 3 | 33/121 |
| http://103.172.120.102:8097 | ID | 7638 | 3 | 34/189 |
| http://103.189.110.50:8082 | ID | 7780 | 3 | 8/29 |
| http://103.213.131.169:1080 | ID | 6360 | 3 | 9/16 |
| http://121.101.129.131:8080 | ID | 5833 | 3 | 41/152 |
| http://146.196.109.86:8080 | ID | 3133 | 3 | 10/21 |
| http://163.128.183.65:8818 | ID | 5288 | 3 | 10/45 |
| http://103.48.68.30:83 | IN | 5812 | 3 | 4/8 |
| http://103.169.53.145:8080 | IN | 6207 | 3 | 26/130 |
| http://116.80.43.203:6000 | JP | 2761 | 3 | 8/14 |
| http://116.80.58.42:6000 | JP | 5857 | 3 | 3/3 |
| http://116.80.63.194:6000 | JP | 5878 | 3 | 3/3 |
| http://140.238.32.108:3128 | JP | 5408 | 3 | 161/285 |
| http://49.156.44.117:8080 | KH | 3439 | 3 | 27/129 |
| http://43.202.114.177:31192 | KR | 2438 | 3 | 86/196 |
| http://43.202.114.177:7428 | KR | 5846 | 3 | 109/200 |
| http://191.44.71.42:9999 | NL | 4799 | 3 | 4/9 |
| http://179.1.151.25:3128 | PE | 6103 | 3 | 4/22 |
| http://152.32.68.171:65535 | PH | 5068 | 3 | 4/8 |
| http://180.191.142.241:8081 | PH | 7425 | 3 | 35/125 |
| http://103.138.223.233:8080 | PK | 6995 | 3 | 10/25 |
| http://193.33.157.101:8080 | SY | 4436 | 3 | 33/198 |
| http://43.213.46.8:1080 | TW | 3077 | 3 | 12/16 |
| http://43.213.58.211:1111 | TW | 3345 | 3 | 9/12 |
| http://43.213.58.211:18538 | TW | 4216 | 3 | 9/12 |
| http://18.222.28.236:1256 | US | 1995 | 3 | 75/158 |
| http://18.222.28.236:46232 | US | 4516 | 3 | 62/157 |
| http://98.94.14.234:8181 | US | 1160 | 3 | 31/92 |
| http://195.158.8.123:3128 | UZ | 4143 | 3 | 187/284 |
| http://161.22.33.124:999 | VE | 7501 | 3 | 6/16 |
| http://118.69.183.149:8080 | VN | 6261 | 3 | 8/28 |
| http://102.66.104.162:8865 | ZA | 5780 | 3 | 38/192 |
| http://103.68.111.190:8443 | ?? | 225 | 3 | 3/3 |
| http://103.166.8.46:8080 | ?? | 7430 | 3 | 3/3 |
| http://116.80.64.95:6000 | ?? | 1724 | 3 | 3/3 |
| http://162.35.163.246:3128 | ?? | 4895 | 3 | 3/3 |
| socks5://103.115.20.99:8199 | ID | 7485 | 3 | 6/19 |
| socks5://102.211.145.29:1080 | KE | 5004 | 3 | 10/48 |
