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

## 📋 Subscription links

**✅ Verified (recommended)**: only configs that opened real sites on the last test.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**🪶 Lite**: a short list for a slow line or a small phone.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 Censored network**: protocols that survive filtering.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

**raw.githubusercontent.com blocked?** The same file through a mirror:

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

---

## 🏆 Top 10 configs: copy one and connect

<!-- BEST:START -->
🕒 Tested on real sites at 2026-12-24T13:56:41Z. Press the copy icon on a block, then import from clipboard.

#### 🥇 1 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@176.126.194.16:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%AC%F0%9F%87%A7%20%5B240.0ms%20%2B%2F-1ms%5D%20vless-2192171174
```

#### 🥈 2 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@45.43.192.70:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B252.3ms%20%2B%2F-1ms%5D%20vless-2185710645
```

#### 🥉 3 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@45.43.192.79:52014?flow=xtls-rprx-vision&fp=random&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&security=reality&sid=d4b7e8c1a9f2b3e5&sni=cloudflare.com&type=tcp#vless-2191183463
```

#### 🏅 4 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@176.126.194.34:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%AC%F0%9F%87%A7%20%5B234.7ms%20%2B%2F-1ms%5D%20vless-2183558649
```

#### 🏅 5 · VLESS
```text
vless://052ff513-0ecd-42cd-b724-190fb42c67b4@23.238.110.6:443?security=reality&pbk=1_CSS7nA3U8kSSv58ByLZ00QiWviEabgHdH6KpjwBTs&sid=b53f8b8c&fp=chrome&sni=apple.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B315.2ms%20%2B%2F-7ms%5D%20vless-2175829197
```

#### 🏅 6 · WIREGUARD
```text
wireguard://%2BNRk3W2ROPo7bcYWVyrlOUfs0OCshw9pco9gyyNBNGg%3D@188.114.97.220:880?address=172.16.0.2/32,2606:4700:110:845a:b189:5a19:9caf:ba57/128&reserved=245,134,47&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-39
```

#### 🏅 7 · WIREGUARD
```text
wireguard://oANVI6A%2FmuwLMA0LNDm+GYD%2FdT8f8X3+lVVG6aamRF4=@8.6.112.80:1014?address=172.16.0.2%2F32%2C2606%3A4700%3A110%3A899f%3A1e79%3Ac497%3A52d5%3A2192%2F128&dns=1.1.1.1%2C1.0.0.1%2C8.8.8.8%2C8.8.4.4%2C2606%3A4700%3A4700%3A%3A1111&mtu=1280&publickey=bmXOC%2BF1FxEMF9dyiK2H5%2F1SUtzH0JuVo51h2wPfgyo%3D&reserved=244%2C155%2C131#Rose%20%7C%20WIREGUARD%20%7C%2010863
```

#### 🏅 8 · WIREGUARD
```text
wireguard://yN1JTfs09lhO94+naZ7XOwoGsywBgDM2DhU440nVrVI=@162.159.195.25:1010?address=172.16.0.2%2F32%2C2606%3A4700%3A110%3A8841%3A4823%3A26be%3Ab97e%3Ae1ad%2F128&dns=1.1.1.1%2C8.8.8.8%2C208.67.222.222%2C2606%3A4700%3A4700%3A%3A1111&mtu=1300&publickey=bmXOC%2BF1FxEMF9dyiK2H5%2F1SUtzH0JuVo51h2wPfgyo&reserved=67%2C26%2C146#Rose%20%7C%20WIREGUARD%20%7C%2010987
```

#### 🏅 9 · VLESS
```text
vless://ef3d730e-185e-4f2c-b716-26d113046bf2@96.44.178.67:52281?encryption=mlkem768x25519plus.native.0rtt.OlJfCBHcXFHdwQZ8mmwZOB82LB_P9yCuVvL3dQ2Pgns&flow=xtls-rprx-vision&security=reality&sni=www.sony.fi&fp=chrome&pbk=Dqi139W6LrS-hHFHhcIxQPY4lb6t54kZFrB2XEPr9A8&sid=94936509e84407de&spx=%2Fba1a4941fe9d6e0&type=tcp&headerType=none#%F0%9F%87%BA%F0%9F%87%B8%20USA-Vless-%5B%40BS1388%5D%20%233
```

#### 🏅 10 · WIREGUARD
```text
wireguard://kHeYJ5CakzTU3F%2FhfcOcC6l5zw1ZRNl2WCzo0fZr5ng%3D@8.34.70.230:864?address=172.16.0.2/32,2606:4700:110:87dc:43e1:d06a:5b6c:a601/128&reserved=96,30,41&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-22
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
Last check 2026-12-24T13:56:41Z: 5000 servers tested through real sites (YouTube, Wikipedia, BBC), not just a ping.

| Result | Servers |
|---|---|
| ✅ opened real sites | 1828 |
| 🚫 whitelist-only (ping works, sites don't) | 16 |
| 🧊 froze under load | 0 |
| ⚠️ partial | 78 |
| ❌ dead | 3078 |

**verified** (500): `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt` · **verified-lite**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt` · **verified-iran**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt` · **top 30, fastest** (30): `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt`
<!-- VERIFIED:END -->

<!-- BUNDLES:START -->
| Bundle | Configs | Link |
|---|---|---|
| **all** | 73415 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all.txt` |
| **mini** | 100 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/mini.txt` |
| **lite** | 300 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite.txt` |
| **medium** | 1000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/medium.txt` |
| **vless** | 34971 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless.txt` |
| **vmess** | 10614 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vmess.txt` |
| **trojan** | 9774 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/trojan.txt` |
| **shadowsocks** | 14791 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks.txt` |
| **hysteria2** | 2114 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/hysteria2.txt` |
| **tuic** | 275 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tuic.txt` |
| **wireguard** | 663 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/wireguard.txt` |
| **reality** | 12900 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality.txt` |
| **tls** | 29135 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tls.txt` |
| **best** | 2000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt` |
| **iran** | 3000 | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt` |
<!-- BUNDLES:END -->

</details>

How it works, the algorithms and the FAQ: **[docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md)**

---

## ⭐ Star history

[![Star History Chart](https://api.star-history.com/svg?repos=morpheusadam/v2ray-config&type=Date)](https://star-history.com/#morpheusadam/v2ray-config&Date)

If this helped you, a star (top right) helps other people find a working link.
