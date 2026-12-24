<div align="center">

<img src="docs/banner.svg" alt="v2ray-config: free V2Ray subscription links, rebuilt from measurement every day" width="100%">

# Free V2Ray Subscription Links: VLESS, VMess, Trojan, Shadowsocks, Hysteria2

**Copy one link into your client. Every config is tested through a real tunnel to real websites, every 3 hours.**

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="One-tap connect" src="https://img.shields.io/badge/%E2%9A%A1%20One--tap%20connect%20%E2%86%92%20Pages%20site-00A868?style=for-the-badge&labelColor=1f1f22"></a>

<sub>Add to your app with one tap, copy buttons, QR codes: <a href="https://morpheusadam.github.io/v2ray-config/">https://morpheusadam.github.io/v2ray-config/</a></sub>

<p>
<a href="../../stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="../../forks"><img alt="Forks" src="https://img.shields.io/github/forks/morpheusadam/v2ray-config?style=flat-square&color=blue"></a>
<a href="../../commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=last%20commit&color=blue"></a>
<a href="../../actions/workflows/daily.yml"><img alt="Daily rebuild" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/daily.yml?style=flat-square&label=daily%20rebuild&logo=githubactions&logoColor=white"></a>
<a href="../../actions/workflows/verify.yml"><img alt="Verify" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=verify%20(3h)&logo=githubactions&logoColor=white"></a>
<a href="LICENSE"><img alt="License" src="https://img.shields.io/github/license/morpheusadam/v2ray-config?style=flat-square&color=lightgrey"></a>
</p>

<p>
<a href="subs/all.txt"><img alt="Live subscriptions" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fsubs%2Fbadge.json&style=flat-square&color=00c853"></a>
<a href="proxies/all.txt"><img alt="Proxies" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fbadge.json&style=flat-square&color=6c4ef5"></a>
<a href="proxies/STATUS.md"><img alt="Density" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fdensity-badge.json&style=flat-square&color=0aa36b"></a>
</p>

<sub><b>English</b> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

**Contents:** [Quick start](#quick-start-copy-one-link) · [Best configs](#best-configs--copy-one-and-connect) · [What's new](#whats-new) · [Get the subscription](#get-the-subscription) · [Which client?](#which-client) · [Live numbers](#live-numbers) · [How this is built](#how-this-is-built) · [Algorithms](#the-algorithms-in-detail) · [Proxy list](#the-proxy-list-is-a-different-problem) · [FAQ](#questions-people-actually-ask) · [Star history](#star-history)

---

## Quick start: copy one link

Click the copy button on a block, paste it into your client as a subscription URL. Done.
New to this? Open the [one-tap page](https://morpheusadam.github.io/v2ray-config/) and press **Add to app**.

**1. Verified (recommended).** Only configs that opened real websites through a real tunnel on the last run, re-tested every 3 hours:

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**2. Verified lite.** The same idea, a short list for a slow line or a small phone:

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**3. Best.** 2,000 configs from the sources that scored 85 or better:

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt
```

**raw.githubusercontent.com blocked where you are?** Same files through the jsDelivr mirror:

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
```

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/best.txt
```

A censored network? Try `verified-iran.txt` (same folder), or the `iran.txt` bundle below. Client not sure what to do with the link? See [Which client?](#which-client).

---

## Best configs — copy one and connect

The ten best live-tested configs, one per block, so you can copy a single config straight into your client. This list is refreshed every 3 hours by the verification run.

<!-- BEST:START -->
Top 10 configs, opened real sites at 2026-12-24T00:27:05Z. Hover a block, press the copy icon, then import from clipboard.

**1. VLESS**
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@173.232.182.25:52014?&security=reality&flow=xtls-rprx-vision&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&type=tcp&headerType=none&path=%2F#4Sarina-8d11b3827c
```

**2. VLESS**
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@173.232.182.160:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=random&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B241.0ms%20%2B%2F-1ms%5D%20vless-2177314675
```

**3. WIREGUARD**
```text
wireguard://%2BHV83BM2P8siuUsJUUcPeEIlg36dGqYiZ1zefPoJcFk%3D@188.114.96.60:939?address=172.16.0.2/32,2606:4700:110:8a91:ca66:c74:41cb:e5f5/128&reserved=11,161,200&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-47
```

**4. WIREGUARD**
```text
wireguard://%2BNRk3W2ROPo7bcYWVyrlOUfs0OCshw9pco9gyyNBNGg%3D@188.114.97.220:880?address=172.16.0.2/32,2606:4700:110:845a:b189:5a19:9caf:ba57/128&reserved=245,134,47&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-39
```

**5. WIREGUARD**
```text
wireguard://kHeYJ5CakzTU3F%2FhfcOcC6l5zw1ZRNl2WCzo0fZr5ng%3D@8.34.70.230:864?address=172.16.0.2/32,2606:4700:110:87dc:43e1:d06a:5b6c:a601/128&reserved=96,30,41&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-22
```

**6. VLESS**
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@176.126.194.43:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%AC%F0%9F%87%A7%20%5B235.5ms%20%2B%2F-1ms%5D%20vless-2183401083
```

**7. VLESS**
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@45.43.192.61:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B236.1ms%20%2B%2F-2ms%5D%20vless-2183557975
```

**8. HYSTERIA2**
```text
hysteria2://a1af96a453698e684a4837a5112cb1b2@129.153.220.80:443?sni=129.153.220.80&insecure=1#%F0%9F%87%BA%F0%9F%87%B8%20%5B321.2ms%20%2B%2F-6ms%5D%20hysteria2-2209555992
```

**9. VLESS**
```text
vless://052ff513-0ecd-42cd-b724-190fb42c67b4@23.238.110.6:443?security=reality&pbk=1_CSS7nA3U8kSSv58ByLZ00QiWviEabgHdH6KpjwBTs&sid=b53f8b8c&fp=chrome&sni=apple.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B315.2ms%20%2B%2F-7ms%5D%20vless-2175829197
```

**10. VLESS**
```text
vless://0aa4c943-cb18-4c8c-80be-34424b93ee29@47.251.163.147:443?encryption=none&flow=xtls-rprx-vision&security=reality&sni=www.microsoft.com&fp=chrome&pbk=MMrWC_Whh5pSNr4KM9D7X8FqLHsvdIt7qBk44mP2OVA&sid=d981ca1f40d41290&type=tcp&headerType=none#🇺🇸
```

<!-- BEST:END -->

---

## What's new

- **Real-tunnel verification.** A GitHub Actions workflow ([`verify.yml`](.github/workflows/verify.yml), every 3 hours) pushes thousands of configs through real Xray tunnels with xray-knife and checks them against real sites (YouTube, Wikipedia, BBC), not just a test URL. Many servers answer `generate_204` and then reset the TLS handshake of any real site. They look connected and nothing opens. This catches them. See [`verify.py`](verify.py).
- **New bundles:** `verified.txt`, `verified-lite.txt` and `verified-iran.txt`: only servers that opened real sites on the last run. Dead and whitelist-only servers are also removed from the existing bundles, and verified servers go first.
- **`subs/verify/blocklist.json`:** servers that pass the check URLs but reset TLS on real sites, together with their /24 siblings. The [v2rayV](apps/v2rayV) Android app downloads it and skips them.
- **v2rayV Auto Mode:** keeps a pool of 5-6 servers, connects fast, switches by itself when speed drops, and treats subscriptions older than 42 hours as stale.

---

## Also in this repo

Three related projects were merged here (their original repositories are archived):

- [apps/v2rayV](apps/v2rayV): an Android V2Ray client written in Kotlin, built to keep working on Iran's National Internet (whitelists and total shutdowns included).
- [apps/v2rayN-Pro-Max](apps/v2rayN-Pro-Max): a Windows V2Ray client written in C#.
- [tools/SpoonBoy](tools/SpoonBoy): a V2Ray / Xray toolkit with ready-made configs and rules.

Prebuilt releases stay on the original repositories' Releases pages.

<div align="center">

<img src="docs/stats.svg" alt="Live statistics: live sources, configs behind them, ready-made bundles, proven proxies" width="100%">

<br>

<table>
<tr>
<td width="33%" valign="top" align="center">
<h3>🎯 Just want a link</h3>
<p align="left">Paste <code>best.txt</code> into any client. 2,000 configs, only from sources that scored 85 or better.</p>
<a href="https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt"><img alt="best.txt" src="https://img.shields.io/badge/take%20best.txt-00A868?style=for-the-badge"></a>
</td>
<td width="33%" valign="top" align="center">
<h3>🇮🇷 On a censored network</h3>
<p align="left">REALITY, XTLS-Vision, Hysteria2 and TUIC only — the protocols that survive active probing.</p>
<a href="https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt"><img alt="iran.txt" src="https://img.shields.io/badge/take%20iran.txt-6C4EF5?style=for-the-badge"></a>
</td>
<td width="33%" valign="top" align="center">
<h3>🔧 Want everything</h3>
<p align="left">The full catalog of 1,500 proved sources, plus 31 bundles split by protocol and size.</p>
<a href="subs/bundles/index.txt"><img alt="All bundles" src="https://img.shields.io/badge/all%20bundles-1f1f22?style=for-the-badge"></a>
</td>
</tr>
</table>

</div>

## Get the subscription

<table>
<tr><th align="left" width="30%">What you want</th><th align="left">Paste this</th></tr>
<tr>
<td><b>One link that just works</b><br><sub>recommended</sub></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt</code></td>
</tr>
<tr>
<td><b>A censored network</b></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt</code></td>
</tr>
<tr>
<td><b>Everything, 39k configs</b></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all.txt</code></td>
</tr>
<tr>
<td><b>Small, for a slow line</b></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite.txt</code></td>
</tr>
<tr>
<td><b>The source catalog</b><br><sub>links, not servers</sub></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/all.txt</code></td>
</tr>
<tr>
<td><b>Proxies to reach GitHub</b></td>
<td><code>https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/all.txt</code></td>
</tr>
</table>

> [!IMPORTANT]
> `subs/all.txt` is a list of **subscription links**, not a list of servers. If your client
> expects one URL that returns configs — which is most of them — use a bundle instead. If it
> can import a file of links (v2rayV, v2rayN, NekoBox's bulk import), give it the catalog and
> let it pull all of them.

### Every bundle

Deduplicated by endpoint across every source, ordered so configs from the best-scoring
sources come first, split by protocol and size so a phone is not handed forty thousand
lines. Each also exists as `-base64.txt` for clients that insist on it.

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

<!-- VERIFIED:START -->
Last check 2026-12-24T00:27:05Z: 5000 servers tested through real sites (YouTube, Wikipedia, BBC), not just a ping.

| Result | Servers |
|---|---|
| ✅ opened real sites | 1609 |
| 🚫 whitelist-only (ping works, sites don't) | 2 |
| 🧊 froze under load | 0 |
| ⚠️ partial | 53 |
| ❌ dead | 3336 |

**verified** (500): `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt` · **verified-lite**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt` · **verified-iran**: `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt`
<!-- VERIFIED:END -->

Pick `mini` or `lite` on a slow connection, `vless` or `reality` if you know what your
network tolerates, `best` if you would rather have forty servers that work than four
thousand that might. The full index is at
[`subs/bundles/index.txt`](subs/bundles/index.txt).

### Mirrors, if raw.githubusercontent.com is blocked where you are

```
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/all.txt
https://raw.githack.com/morpheusadam/v2ray-config/main/subs/all.txt
```

Same bytes, different hostnames. Block lists that name the raw host usually do not name
these.

---

## Live numbers

<!-- SUBS-STATS:START -->
| | |
|---|---|
| **Live subscription links** | 4077 |
| **Links on record** | 30149 |
| **Configs behind them** | 927,436+ |
| **Last rebuild** | 2026-12-22T19:56:28Z |
<!-- SUBS-STATS:END -->

<!-- PROXY-STATS:START -->
| | |
|---|---|
| **Proxies in the list** | 3122 |
| **Reached GitHub on re-check** | 27% (161 of 600 drawn at random) |
| **Protocols** | http 2435, socks5 681, socks4 6 |
| **Last rebuild** | 2026-12-22T19:56:28Z |
<!-- PROXY-STATS:END -->

Full standings, with per-link history and dates: [subs/STATUS.md](subs/STATUS.md) ·
[proxies/STATUS.md](proxies/STATUS.md)

---

## Which client?

| Client | Platform | How |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2rayV) | Android | Built for this list. Press power once — it imports, tests and connects on its own. |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2rayN-Pro-Max) | Windows, Linux | The desktop sibling, where Auto Mode started. Also built for this list. |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | Subscription settings → **+** → paste a link |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows, macOS, Linux | Subscriptions → Add → paste |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups → **+** → Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | All | New profile → From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | All | Any tool that converts a subscription |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | All | Needs a converter — this repo publishes raw URIs, not Clash YAML |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription → paste |

---

## The best sources right now

Ranked by the score below, rebuilt every day. Paste any of these straight into a client.

<!-- SUBS-TOP:START -->
| # | Score | Subscription link | Configs | Reachable |
|---|---|---|---|---|
| 1 | **96** | `https://raw.githubusercontent.com/arg9244/V2R-Subs/HEAD/subs/1000/012.txt` | 517 | 100% |
| 2 | **95** | `https://raw.githubusercontent.com/arg9244/V2R-Subs/HEAD/subs/1000/014.txt` | 545 | 100% |
| 3 | **95** | `https://raw.githubusercontent.com/kort0881/vpn-vless-configs-russia/main/data/githubmirror/clean/trojan.txt` | 328 | 100% |
| 4 | **94** | `https://raw.githubusercontent.com/sevcator/5ubscrpt10n/main/mini/m1n1-5ub-13.txt` | 594 | 100% |
| 5 | **94** | `https://raw.githubusercontent.com/10Dream/sub-mod/main/sub/normal/10ium-telegram-configs-collector-trojan` | 334 | 100% |
| 6 | **94** | `https://raw.githubusercontent.com/arg9244/V2R-Subs/HEAD/subs/1000/011.txt` | 415 | 100% |
| 7 | **94** | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless.txt` | 586 | 100% |
| 8 | **93** | `https://raw.githubusercontent.com/10Dream/sub-mod/main/sub/base64/10ium-telegram-configs-collector-trojan` | 262 | 100% |
| 9 | **93** | `https://raw.githubusercontent.com/sevcator/5ubscrpt10n/main/mini/m1n1-5ub-78.txt` | 312 | 100% |
| 10 | **93** | `https://raw.githubusercontent.com/kort0881/vpn-vless-configs-russia/main/data/githubmirror/clean/ss.txt` | 161 | 100% |
| 11 | **93** | `https://raw.githubusercontent.com/pie-with-jam/5ubscrpt10n-Reborn/main/mini/m1n1-5ub-18.txt` | 420 | 100% |
| 12 | **93** | `https://raw.githubusercontent.com/kort0881/vpn-vless-configs-russia/main/data/githubmirror/clean/vless.txt` | 488 | 100% |
| 13 | **92** | `https://raw.githubusercontent.com/kort0881/vpn-vless-configs-russia/main/output/vless.txt` | 474 | 100% |
| 14 | **92** | `https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks.txt` | 288 | 92% |
| 15 | **92** | `https://raw.githubusercontent.com/MahanKenway/Freedom-V2Ray/HEAD/configs/trojan_sub.txt` | 246 | 100% |
<!-- SUBS-TOP:END -->

The full ranked list of every source lives in [`subs/all.txt`](subs/all.txt).

---

## How this is built

The whole pipeline, end to end:

```mermaid
flowchart LR
    H["harvest<br/>search GitHub, collect links"] --> S["score<br/>reach · freshness · uniqueness"]
    S --> V["real-tunnel verify<br/>Xray against real sites, every 3 h"]
    V --> B["bundles<br/>verified.txt · best.txt · ..."]
    V --> K["blocklist.json<br/>whitelist-only servers"]
    B --> A["apps<br/>v2rayV · v2rayN · Hiddify ..."]
    K --> A
```

A subscription catalog for V2Ray, Xray and sing-box clients, rebuilt from measurement every
day. Every link was fetched, decoded and proved to carry working configs; every proxy opened
a real TLS tunnel to GitHub before it was allowed in. Nothing is in these files on trust.

The first stage, in detail:

```mermaid
flowchart LR
    A["Search GitHub<br/>12 queries"] --> B["Read every repo<br/>README · file tree"]
    B --> C["Collect candidate<br/>links"]
    C --> D{"Fetch it.<br/>Does it carry<br/>configs?"}
    D -->|no| E["Recorded, not published"]
    D -->|yes| F["Dial a sample of<br/>its servers over TCP"]
    F --> G["Score: reach · freshness ·<br/>uniqueness · speed · volume"]
    G --> H["subs/all.txt<br/>best first"]
    E -.->|"12 days quiet"| I["retired.txt"]
    H -.->|"12 days unchanged"| I
```

The whole thing is one Python file, [`harvest.py`](harvest.py), standard library only, run
once a day by [GitHub Actions](.github/workflows/daily.yml). No servers, no database, no
API keys.

### The score

Order is not decoration. Sources are sorted by a number in 0–100:

```
0.34·reach + 0.20·freshness + 0.14·clean + 0.12·speed + 0.12·volume + 0.08·modern
```

| Part | What it measures |
|---|---|
| **reach** | Share of a random sample of its servers that completed a TCP handshake |
| **freshness** | Days since the file's *decoded* contents changed. Re-encoding the same servers daily does not count |
| **clean** | Half how little the list repeats itself, half how little it repeats everyone else |
| **speed** | Median handshake time. Weighted low on purpose — see below |
| **volume** | How many configs it carries, saturating at 300 |
| **modern** | Reality, TLS, Hysteria2 and TUIC rather than bare VMess over TCP |

**Why speed barely counts.** Ranking servers by ping measured *worse than random* here. The
fastest responders turned out to be CDN edges sitting in front of dead hosts — they answer
a handshake in 20 ms and carry nothing. Reachability and freshness predict a working
connection; latency mostly predicts how close a load balancer is.

### Twelve days, then out

A link that stops answering, or stops changing, for twelve days leaves the file. It is not
deleted — it goes to [`subs/retired.txt`](subs/retired.txt) with the date and the reason, so
a source that comes back is recognised instead of rediscovered as a stranger. A newly found
link is immune until it has been watched that long, because "unchanged for twelve days" is a
claim about observation, and on day one there is none.

---

## The algorithms, in detail

Five decisions do almost all the work. Each is written out here because each one is the
answer to a specific way this could have gone wrong.

### 1. Scoring — why the weights are where they are

Each component is normalised to 0–1, then combined. The curves matter as much as the
weights, so here they are:

```mermaid
flowchart TB
    subgraph inputs["measured per source"]
        R["reach<br/><i>reachable / sampled</i>"]
        S["latency<br/><i>median TCP handshake</i>"]
        F["days since<br/>content changed"]
        V["configs<br/>in window"]
        C["duplicate<br/>ratios"]
        M["protocol<br/>markers"]
    end
    R -->|"linear, ×0.34"| SUM(("score<br/>0–100"))
    S -->|"log decay, ×0.12"| SUM
    F -->|"linear to 12d, ×0.20"| SUM
    V -->|"log₁₀ to 300, ×0.12"| SUM
    C -->|"harmonic, ×0.14"| SUM
    M -->|"capped, ×0.08"| SUM
    SUM --> ORD["subs/all.txt<br/>sorted descending"]
```

**Speed decays logarithmically, not linearly.**
`speed = 1 − ln(ms / 60) / ln(2000 / 60)`, clamped to 0–1. The difference between 60 ms and
200 ms is something a person feels; the difference between 1.2 s and 1.5 s is not. A linear
scale would treat those two gaps as comparable, which is wrong in both directions.

**Volume saturates.** `volume = log₁₀(1 + n) / log₁₀(301)`. Three hundred live configs in a
64 KB window is more than anyone can use, so a list with thirty thousand is not scored a
hundred times higher than one with three hundred — it is scored roughly the same, and then
has to win on reachability like everything else.

**Cleanliness is two things at once.** Half of it is how little the list repeats itself
(`unique endpoints / total configs`); half is how little it repeats everyone else. The
second half is the interesting one:

```
cross_unique = mean over endpoints of  1 / (number of sources publishing that endpoint)
```

A server that twenty lists carry contributes 0.05; one that only this source has
contributes 1.0. Aggregators that scrape each other therefore sink, and the source that
actually found something rises — which is the behaviour you want, because when the popular
server dies it dies for all twenty at once.

### 2. Why latency is almost ignored

This is the counter-intuitive one, and it is not a guess.

| Ranking strategy | Configs that then passed a real tunnel test |
|---|---|
| Lowest TCP handshake time first | **2.1 %** |
| Random order | **7.5 %** |

Ranking by ping performed **three and a half times worse than not ranking at all**. The
reason is that the fastest responders are CDN edges and load balancers sitting in front of
dead backends: they complete a TCP handshake in 20 ms and carry nothing. Reachability is
evidence; latency is mostly a measure of how close a front door is.

So TCP probing is used to *drop* hosts, never to *rank* them, and `speed` keeps a 0.12
weight purely because a 2-second handshake really is a bad sign.

### 3. Retirement — a state machine, not a rule

```mermaid
stateDiagram-v2
    [*] --> Watched: first seen
    Watched --> Watched: under 12 days<br/>immune either way
    Watched --> Live: carries configs
    Live --> Live: content changed
    Live --> Stale: unchanged 12 days
    Live --> Silent: no configs 12 days
    Stale --> retired.txt
    Silent --> retired.txt
    retired.txt --> Live: reappears, history intact
```

The immunity window is the part that is easy to get wrong. *"Unchanged for twelve days"* is
a claim about **observation**, not about the file — on the day a link is discovered there is
no observation at all, so a brand-new source cannot be judged stale. Retirement writes to
[`subs/retired.txt`](subs/retired.txt) with the date and reason rather than deleting, so a
source that returns is recognised instead of rediscovered as a stranger with no record.

### 4. Deduplication is ordered, not arbitrary

When the same server appears in forty lists, which copy gets published matters — the copies
differ in transport parameters, SNI and remarks, and some of those are wrong.

```mermaid
flowchart LR
    A["all configs<br/>from all sources"] --> B["sort by the score of<br/>the source it came from"]
    B --> C{"endpoint<br/>seen before?"}
    C -->|yes| D["discard this copy"]
    C -->|no| E["keep — and this is the<br/>copy that gets published"]
    E --> F["bundles/*.txt"]
```

Sorting first means the surviving copy is always the one from the best-scoring source. It
costs one sort and removes a whole category of silent corruption.

### 5. Proxy validation — the full handshake, or nothing

A proxy is only useful here if it can do one specific thing: reach GitHub. So that is
exactly what is tested, end to end, with an eight-second wall clock.

```mermaid
sequenceDiagram
    participant H as harvest.py
    participant P as candidate proxy
    participant G as raw.githubusercontent.com

    H->>P: TCP connect (≤6 s)
    Note over H,P: protocol chosen by port,<br/>or as declared
    alt HTTP
        H->>P: CONNECT host:443
        P-->>H: 200 required
    else SOCKS5
        H->>P: greet, then ATYP 0x03 + hostname
        Note right of H: by name, never by IP —<br/>the network may lie in DNS
        P-->>H: reply[1] == 0 required
    else SOCKS4a
        H->>P: dest IP 0.0.0.1 + hostname
        P-->>H: 0x5A required
    end
    H->>G: TLS handshake, SNI set
    H->>G: GET ... Range: bytes=0-15
    G-->>H: 206 or 200, non-empty body
    Note over H: over 8 s total = failure,<br/>not a slow success
```

Every shortcut here has a name and a victim. Accept a TCP connect and half the list hangs
forever. Accept a plain `GET` and you ship the enormous population of proxies that allow
`GET` and refuse `CONNECT`. Hand the proxy an IP instead of a hostname and it works in
testing and fails on exactly the networks this exists for.

**Then it must do it twice.** One pass measured 43 % density — nearly six in ten entries
were already dead when someone read the file. A second probe seven hours later, in a
separate run, is now required before publication.

### The number that grades all of it

Not the count of entries. This:

> Of N drawn at random from the published file, how many work **right now**?

Measured on every run, the way a client would: random sample, full check, count. It is
written into the file's own header, so the file grades itself in public. Count is vanity;
density is the product.

---

## The proxy list is a different problem

[`proxies/all.txt`](proxies/all.txt) exists for one job: reaching GitHub from a network that
blocks it, so a client can download the subscription list at all.

That makes the usual proxy check useless. An entry qualifies here only by opening a TLS
tunnel to `raw.githubusercontent.com:443` **addressed by name**, sending
`Range: bytes=0-15`, and getting bytes back — inside eight seconds. Consequences:

- SOCKS5 must accept a domain-name address. Handing a proxy an IP defeats the point on a
  network that answers DNS with a lie.
- SOCKS4 must be **SOCKS4a**. Plain SOCKS4 cannot carry a hostname.
- HTTP must allow `CONNECT` to 443. Proxies that permit only `GET` are the most common false
  positive in a naive checker, and there are a great many of them.

The number that matters is **density**: of a random sample of the file, how many still work
on a second pass. It is measured on every run and written into the file's own header. Count
is not quality — a small list where half the entries work beats a huge one where none do.

Format, with the scheme always written out because a labelled entry costs a client one
handshake and a bare one costs three:

```
socks5://1.2.3.4:1080 | DE | 412ms | 12d
http://5.6.7.8:3128 | NL | 780ms | 3d
```

Everything after the first `|` or space is metadata that clients ignore.

---

## Adding your own sources

Two plain text files, both hand-editable:

- [`rapo.txt`](rapo.txt) — GitHub repositories to mine for subscription links, one
  `https://github.com/owner/repo` per line.
- [`proxies/sources.txt`](proxies/sources.txt) — proxy lists to pull, one URL per line.

Add a line, open a pull request (see [CONTRIBUTING.md](CONTRIBUTING.md)), or use the [*Suggest a source*](../../issues/new/choose) form. The next daily run picks it up, proves it, and ranks it
alongside everything else. A source that stops working is reported per-source in
[proxies/STATUS.md](proxies/STATUS.md) rather than failing silently, which is how three dead
sources were caught the first time this ran.

You can also run it yourself:

```bash
python harvest.py subs search       # find new repositories on GitHub
python harvest.py subs run          # collect, prove, rank, rewrite
python harvest.py proxies run       # the whole proxy side
python harvest.py subs status       # print the standings
python harvest.py daily             # everything, which is what CI runs
```

Python 3.10+. No dependencies. `GITHUB_TOKEN` is optional and only raises API rate limits.

Full technical specification: [standard.md](standard.md) ·
Proxy contract: [proxies/PROMPT.md](proxies/PROMPT.md)

---

## Questions people actually ask

<details>
<summary><b>Is this free? Is there a catch?</b></summary>

Free, and there is no account, no signup, and no telemetry. None of these servers are
operated by this project — they are public configs published by other people, collected and
tested. The catch is inherent: free public servers are shared, unpredictable, and can vanish
between one day and the next. That is exactly why this rebuilds daily.
</details>

<details>
<summary><b>How often does it update?</b></summary>

Once a day, automatically, plus a second proxy-only pass a few hours later (GitHub may delay
scheduled runs, so the exact minute varies). The badges at the top read live from the last
run, so if they are stale, the job is broken and you can see it.
</details>

<details>
<summary><b>Which protocols are supported?</b></summary>

VLESS (including Reality and XTLS), VMess, Trojan, Shadowsocks, ShadowsocksR, Hysteria,
Hysteria2, TUIC, AnyTLS, Juicity, WireGuard and SOCKS — whatever the upstream sources
publish. The scoring prefers Reality, TLS and Hysteria2, because those survive active
probing and bare VMess over TCP increasingly does not.
</details>

<details>
<summary><b>Why does my client say "no servers" or import nothing?</b></summary>

Almost always because `subs/all.txt` was pasted into a client that expected a link
returning configs. That file is a list *of links*. Either pick a single link from the
[top table](#the-best-sources-right-now), or use a client that imports a catalog.
</details>

<details>
<summary><b>Does this work in Iran, China or Russia?</b></summary>

The links do, when you can reach GitHub — which is the hard part on those networks. That is
what the mirrors and the proxy list are for. Reachability *from* a censored network to a
given server is the one leg that cannot be tested from a CI runner in Europe, so treat the
ranking as "these servers are alive", not "these servers are alive from where you are".
</details>

<details>
<summary><b>Can I use these for something other than a VPN client?</b></summary>

The proxy list is ordinary HTTP/SOCKS and works anywhere a proxy works. Please do not point
a scraper at it — these are other people's servers, and hammering them is how they
disappear.
</details>

---

## Star history

[![Star History Chart](https://api.star-history.com/svg?repos=morpheusadam/v2ray-config&type=Date)](https://star-history.com/#morpheusadam/v2ray-config&Date)

If this saved you an afternoon, please star the repo (top right of this page). It costs nothing, and it is what lets other people find a working link instead of a dead one. Thank you.

---

## Legal and honest

Published for research, education, and reaching the open internet where it is restricted.
Nothing here is operated, owned, or endorsed by this project; every entry is a public config
someone else published, collected automatically. No traffic passes through anything I
control, and I cannot vouch for what any of these operators do with it — assume a free
public proxy sees your traffic, and use end-to-end encryption for anything you care about.

Obey the laws that apply to you. Licensed under [MIT](LICENSE).

---

<div align="center">

**Built alongside [v2rayV](https://github.com/morpheusadam/v2rayV)** — an Android client
that reads this list and connects itself in one press.

If this saved you an afternoon, a ⭐ helps other people find it.


<sub>Keywords: free v2ray config · v2ray subscription link · vless subscription · vmess free
config · trojan config · shadowsocks free · hysteria2 subscription · reality config ·
xray config · sing-box subscription · free proxy list · socks5 proxy list · v2rayng config ·
کانفیگ رایگان · 免费节点 · бесплатный впн конфиг</sub>

</div>

<!-- jala:footer:start -->
---

### Connect & support

- Website: [bineret.com](https://bineret.com)
- Telegram: [@Bineretweb](https://t.me/Bineretweb)
- GitHub: [@morpheusadam](https://github.com/morpheusadam)
- Donate (crypto: USDT, BTC, ETH): https://github.com/morpheusadam/.github/blob/main/DONATE.md

If this project is useful to you, a star helps other people find it.
<!-- jala:footer:end -->
