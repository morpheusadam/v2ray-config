<div align="center">

<img src="docs/banner.svg" alt="v2ray-config" width="100%">

# Free V2Ray Configs: VLESS, VMess, Trojan, Shadowsocks, Hysteria2

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="⚡ Connect in one tap" height="56" src="https://img.shields.io/badge/%E2%9A%A1%20Connect%20in%20one%20tap-00A868?style=for-the-badge&labelColor=1f1f22"></a>

### [⚡ Connect in one tap → morpheusadam.github.io/v2ray-config](https://morpheusadam.github.io/v2ray-config/)

**Add to your app, copy, or scan a QR code. Every config is tested on real websites every 3 hours.**

<p>
<a href="../../stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="../../commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=updated&color=blue"></a>
<a href="../../actions/workflows/verify.yml"><img alt="Verify" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=tested%20every%203h&logo=githubactions&logoColor=white"></a>
</p>

<sub><a href="README.md">English</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

## The family

Three projects that work together. GitHub tests the configs and ranks them. Each app then tries the top of that ranking on its own connection, learns which configs work on that network, and keeps using those.

| Project | What it does | Get it |
|---|---|---|
| **v2ray-config** | Free subscription feed. A GitHub Action opens real sites through every config every 3 hours, ranks the results and adds an Iran-reachability score and a crowd score. No signup. | <a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Subscription links" src="https://img.shields.io/badge/Subscription%20links-00A868?style=for-the-badge"></a> |
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | Android app (fork of v2rayNG). A connect-first race aims for a working connection in under 20 seconds, then a pool of 6 servers and a live guard keep it up. Version 2.7.0 learns your network. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0"><img alt="Download v2rayV 2.7.0" src="https://img.shields.io/badge/Download-2.7.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | Windows, Linux and macOS app (fork of v2rayN). The same Auto Mode brain as v2rayV, with a redesigned desktop interface. Version 7.26.0. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

---

## Quick start

**Phone (Android 7.0+):** download the v2rayV APK from the [2.7.0 release](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0), install it, open it and press the power button. It loads the feed, tests it and connects.

**Desktop (Windows, Linux, macOS):** download v2rayN-Pro-Max from the [7.26.0 release](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0) for your system and start it. Auto Mode reads the same feed.

**Any other client:** paste one of the subscription links below.

## 📡 Subscription links

Paste **one** link into your app's subscription settings. The list updates itself every 3 hours, so you add it once and forget it.

| | Subscription | Best for | Mirror |
|:-:|:--|:--|:-:|
| ✅ | **[Verified](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt)** <sub>recommended</sub> | Everyone. Only configs that opened real sites on the last test | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt) |
| ⚡ | **[Top 30](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt)** | The 30 fastest, ranked the same way as the apps | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt) |
| 🪶 | **[Lite](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt)** | A slow line or a small phone | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt) |
| 🇮🇷 | **[Censored network](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt)** | Protocols that get through filtering | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt) |

**Copy-ready** (copy icon at the right of each box):

**✅ Verified** <sub>recommended</sub>
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**⚡ Top 30**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt
```

**🪶 Lite**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 Censored network**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

<details>
<summary>🌍 <b>raw.githubusercontent.com blocked?</b> The same four links through the jsDelivr mirror</summary>

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt
```

</details>

More bundles (per protocol, Reality, TLS, all 70k+) are in **📊 All bundles** further down.

---

## 🏆 Top 10 configs: copy all of them in one go

<!-- BEST:START -->
<sub>🕒 Last test <b>2026-12-24T22:38:34Z</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s)</sub>

| Rank | Protocol | Security | Transport | Server | Ping | Speed |
|:-:|:--|:--|:--|:-:|--:|--:|
| 🥇 1 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 151 ms | 1.7 MB/s |
| 🥈 2 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 222 ms | 1.5 MB/s |
| 🥉 3 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 240 ms | 1.4 MB/s |
| 🏅 4 | **VLESS** | 🔒 TLS | WebSocket | 🇩🇪 DE | 922 ms | 171 kB/s |
| 🏅 5 | **VLESS** | 🔒 TLS | XHTTP | 🇩🇪 DE | 756 ms | 869 kB/s |
| 🏅 6 | **VLESS** | 🔒 TLS | XHTTP | 🇺🇸 US | 173 ms | 2.5 MB/s |
| 🏅 7 | **VLESS** | 🔒 TLS | WebSocket | 🌐 | 288 ms | 289 kB/s |
| 🏅 8 | **VLESS** | 🔒 TLS | XHTTP | 🌐 | — | — |
| 🏅 9 | **VLESS** | 🔒 TLS | WebSocket | 🇭🇰 HK | 471 ms | 785 kB/s |
| 🏅 10 | **VLESS** | 🔒 TLS | gRPC | 🇸🇪 SE | 690 ms | 336 kB/s |

**📋 All 10 in one box.** Press the copy icon at the top right of the box, then in your app choose **Import from clipboard**: every line becomes one server.

```text
vless://a3d18bab-1760-4002-8d81-41cb3b9fa77a@199.195.254.136:27393?security=reality&encryption=none&pbk=QNCSQOamj8nmYHLUNfsQ9ZhwexU5eGUW3TiNGzCxl3w&headerType=none&fp=chrome&type=tcp&sni=www.apple.com&sid=a827c5c49e9bcf48#%F0%9F%87%BA%F0%9F%87%B8%20USA-Vless-%5B%40BS1388%5D%20%2383
vless://48b0e993-c3a4-4f7e-a771-36c64095fb0e@154.40.137.87:443?encryption=none&flow=xtls-rprx-vision&security=reality&sni=www.apple.com&fp=safari&pbk=6f45-R8BVMbqU6BUjTTw-edUuD-Ec3IFVu9jlL-f-ng&sid=93923204863bd5bd&type=tcp&headerType=none#🇺🇸
vless://0aa4c943-cb18-4c8c-80be-34424b93ee29@47.251.163.147:443?encryption=none&flow=xtls-rprx-vision&security=reality&sni=www.microsoft.com&fp=chrome&pbk=MMrWC_Whh5pSNr4KM9D7X8FqLHsvdIt7qBk44mP2OVA&sid=d981ca1f40d41290&type=tcp&headerType=none#4FreeIran-cbf6611235
vless://bd6c11e0-0233-4fb1-ba97-8d5f16d7155f@188.114.99.137:2083?security=tls&encryption=none&insecure=0&host=site.check-looks.space&fp=qq&type=ws&allowInsecure=0&sni=site.check-looks.space#DE
vless://e09c2ee4-ccec-47b9-fe5c-9d3a3de10a8a@kala.fortresshost.ir:443?type=xhttp&encryption=mlkem768x25519plus.native.0rtt.0Vh97j6xS7KWSt0KJUlPGDqvOnB6YEWo0xWQ3HQgYm4&path=%2FMeh%3Fdi%3D443&host=kala.fortresshost.ir&mode=auto&extra=%7B%22scMaxBufferedPosts%22%3A30%2C%22scMaxEachPostBytes%22%3A%221000000%22%2C%22scStreamUpServerSecs%22%3A%2220-80%22%2C%22xPaddingBytes%22%3A%22100-1000%22%2C%22scMinPostsIntervalMs%22%3A%2230%22%2C%22xmux%22%3A%7B%22maxConcurrency%22%3A%2216-32%22%2C%22hMaxRequestTimes%22%3A%22600-900%22%2C%22hMaxReusableSecs%22%3A%221800-3000%22%7D%7D&security=tls&fp=chrome&alpn=h2&sni=kala.fortresshost.ir#%F0%9F%87%A9%F0%9F%87%AA%20DE%20tls-0130
vless://3a4a4cef-d1b9-4b7e-9f92-038208791fb9@us1.relaysurf.icu:8443?type=xhttp&security=tls&fp=chrome&sni=us1.relaysurf.icu&path=/connect&mode=packet-up#🇺🇸
vless://59ded0dc-106a-4c00-aef8-1d7a6ffb931c@23.106.155.178:802?encryption=none&security=tls&sni=mymi.zhmajcl.dpdns.org&fp=random&type=ws&host=mymi.zhmajcl.dpdns.org&path=%2F
vless://b9e92e24-c983-4e6d-9b9f-f36fc8d29ee7@usir.vgs.net.tr:443?security=tls&type=xhttp&path=%2Frequestdatasources&host=usir.vgs.net.tr&packetEncoding=none&alpn=h2%2Chttp%2F1.1&sni=digikala.vgs.net.tr&fp=firefox&mode=auto&extra=%7B%22xPaddingBytes%22%3A%22100-1000%22%7D&encryption=mlkem768x25519plus.native.0rtt.LwKhz4TCnv9sz8Rwkf8MP7dn9SQVb7MYNIWF9QcCsAc#%F0%9F%87%BA%F0%9F%87%B8%20AetrisVPN
vless://54a84681-99f5-4cff-b42a-832746b0877d@172.64.156.164:443?encryption=none&security=tls&sni=xx.jimobenpao.com&fp=chrome&alpn=http%2F1.1&type=ws&host=xx.jimobenpao.com&path=%2F&insecure=0#%F0%9F%87%BA%F0%9F%87%B8%20AetrisVPN
vless://b2fe1fa4-6a79-4938-a3f4-63b54ae7f16b@138.124.86.230:48115?security=tls&type=grpc&path=138-124-86-230-sslip-io&serviceName=138-124-86-230-sslip-io&sni=138-124-86-230.sslip.io&fp=firefox#ProxyRift%20070
```
<!-- BEST:END -->

---

## Which client?

| Client | Platform | How |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | Built for this list. Press power once: it imports, tests and connects on its own. Latest: [2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0). |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max) | Windows, Linux, macOS | The desktop sibling, with the same Auto Mode brain. Latest: [7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0). |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | Subscription settings → **+** → paste a link |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows, macOS, Linux | Subscriptions → Add → paste |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups → **+** → Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | All | New profile → From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | All | Any tool that converts a subscription |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | All | Needs a converter — this repo publishes raw URIs, not Clash YAML |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription → paste |


## How it works, in plain words

1. **Collect.** `harvest.py` gathers configs from many public sources and removes duplicates.
2. **Test.** Every 3 hours a GitHub Action starts a real tunnel for each candidate and opens real sites (YouTube, Wikipedia, BBC) through it. Configs that load them go into the verified bundle.
3. **Rank.** The working configs are ranked. Two small adjustments are applied: how likely a config is to be reachable from Iran (CDN-fronted configs and Reality configs with a popular SNI score a little higher, plain TLS to an unknown address a little lower) and, once a server has at least 5 anonymous app reports, what users actually saw.
4. **Publish.** The result goes out as the subscription links above and as `app/feed.json`, which the apps read.
5. **Pick on the device.** The app tests the top of the list on the user's own connection. Timeouts adapt to the network, a race picks the first config that reaches the real internet, a pool of 6 varied servers stands by, and a live guard switches when a connection fails or its speed drops sharply. What worked on a network is remembered for that network. When the international internet is cut, national mode retries over DNS-over-HTTPS and scans for clean Cloudflare addresses.

<details>
<summary><b>📊 All bundles and the latest test numbers</b></summary>

<!-- VERIFIED:START -->
Last check 2026-12-24T22:38:34Z: 5000 servers tested through real sites (YouTube, Wikipedia, BBC), not just a ping.

| Result | Servers |
|---|---|
| ✅ opened real sites | 2661 |
| 🚫 whitelist-only (ping works, sites don't) | 5 |
| 🧊 froze under load | 0 |
| ⚠️ partial | 72 |
| ❌ dead | 2262 |

**verified** (500): `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt` · **verified-lite**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt` · **verified-iran**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt` · **top 30, fastest** (30): `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt`
<!-- VERIFIED:END -->

<!-- BUNDLES:START -->
| Bundle | Configs | Link |
|---|---|---|
| **all** | 74422 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all.txt` |
| **mini** | 100 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/mini.txt` |
| **lite** | 300 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite.txt` |
| **medium** | 1000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/medium.txt` |
| **vless** | 35910 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless.txt` |
| **vmess** | 10923 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vmess.txt` |
| **trojan** | 9672 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/trojan.txt` |
| **shadowsocks** | 14757 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks.txt` |
| **hysteria2** | 1996 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/hysteria2.txt` |
| **tuic** | 274 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tuic.txt` |
| **wireguard** | 664 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/wireguard.txt` |
| **reality** | 13260 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality.txt` |
| **tls** | 29675 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tls.txt` |
| **best** | 2000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt` |
| **iran** | 3000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt` |
<!-- BUNDLES:END -->

</details>

How it works, the algorithms and the FAQ: **[docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md)**

---

## ⭐ Star history

[![Star History Chart](https://api.star-history.com/svg?repos=morpheusadam/v2ray-config&type=Date)](https://star-history.com/#morpheusadam/v2ray-config&Date)

If this helped you, a star (top right) helps other people find a working link.
