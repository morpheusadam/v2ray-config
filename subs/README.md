<div align="center">

# 📡 Subscriptions & Proxies

**Free V2Ray / Xray subscription links: VLESS, VMess, Trojan, Shadowsocks, Hysteria2, TUIC, WireGuard.**<br>
Copy one link into your app once. It refreshes itself: tested bundles every 3 hours, the full harvest twice a day.

<p>
<a href="https://github.com/morpheusadam/v2ray-config/actions/workflows/verify.yml"><img alt="tested every 3h" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=tested%20every%203h&logo=githubactions&logoColor=white"></a>
<a href="bundles/verified.txt"><img alt="verified updated" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config/main?path=subs%2Fbundles%2Fverified.txt&style=flat-square&label=verified%20updated&color=00c853"></a>
<a href="bundles/index.txt"><img alt="own bundles" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fsubs%2Fbundles-badge.json&style=flat-square"></a>
<a href="STATUS.md"><img alt="sources" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fsubs%2Fbadge.json&style=flat-square"></a>
<a href="../proxies/STATUS.md"><img alt="proxies" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fbadge.json&style=flat-square"></a>
</p>

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Connect in one tap" height="44" src="https://img.shields.io/badge/%E2%9A%A1%20Connect%20in%20one%20tap-00A868?style=for-the-badge&labelColor=1f1f22"></a>

<sub><a href="#-quick-start">Quick start</a> · <a href="#-recommended-tested-every-3-hours">Recommended</a> · <a href="#-size-packs">Size packs</a> · <a href="#-by-protocol">By protocol</a> · <a href="#-proxies-http--socks">Proxies</a> · <a href="#-add-a-link-to-your-app">Apps</a> · <a href="#-raw-base64-or-mirror">Link types</a> · <a href="#-راهنمای-فارسی">فارسی</a></sub>

</div>

---

## 🚀 Quick start

1. Not sure which one? Take **Verified**. It only holds configs that opened real websites on the last test.
2. Copy the link from the box (hover it, then click the copy icon on the right).
3. In your app, add it as a **subscription** (not as a single config), update it, run a delay/ping test, connect.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

> [!TIP]
> If `raw.githubusercontent.com` is blocked or slow on your network, use the **jsDelivr mirror** of the same file:
> `https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt`

---

## ✅ Recommended: tested every 3 hours

Every config in these four was opened against real sites by the verifier. Dead ones drop out on the next run.

| | Bundle | Best for | Size | Open file | Base64 | Mirror | Scan |
|:-:|---|---|:-:|:-:|:-:|:-:|:-:|
| ✅ | **Verified** <sub>recommended</sub> | Everyone | 500 | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt) | <img src="qr/verified.svg" width="96" alt="QR verified"> |
| ⚡ | **Top 30** | The fastest few, ranked like the apps do it | 30 | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt) | <img src="qr/top.svg" width="96" alt="QR top"> |
| 🪶 | **Verified Lite** | Slow line, small phone | ~100 | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt) | <img src="qr/verified-lite.svg" width="96" alt="QR verified-lite"> |
| 🇮🇷 | **Verified Iran** | Censored networks: protocols that get through filtering | ~150 | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt) | <img src="qr/verified-iran.svg" width="96" alt="QR verified-iran"> |

<details>
<summary><b>📋 Copy boxes: the four recommended links</b></summary>

**Verified**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```
**Top 30**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt
```
**Verified Lite**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```
**Verified Iran**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

**Same four through the jsDelivr mirror** (for networks that block GitHub):
```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt
```
</details>

---

## 📦 Size packs

Built twice a day from every source that scored well (see [STATUS.md](STATUS.md)). Bigger means more choice, but a slower update and a longer ping test.

| | Bundle | Configs | Use it when | Open file | Base64 | Mirror | Scan |
|:-:|---|:-:|---|:-:|:-:|:-:|:-:|
| 🔹 | **Mini** | 100 | You want a quick list that tests in seconds | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/mini.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/mini-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/mini.txt) | <img src="qr/mini.svg" width="80" alt="QR mini"> |
| 🔸 | **Lite** | 300 | Daily use on a phone | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/lite.txt) | <img src="qr/lite.svg" width="80" alt="QR lite"> |
| 🔶 | **Medium** | 1,000 | Desktop, or Lite stopped working | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/medium.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/medium-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/medium.txt) | <img src="qr/medium.svg" width="80" alt="QR medium"> |
| ⭐ | **Best** | 2,000 | The best-scored servers across all sources | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/best.txt) | <img src="qr/best.svg" width="80" alt="QR best"> |
| 🇮🇷 | **Iran** | 3,000 | Censored networks, untested but filtering-friendly protocols | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/iran.txt) | <img src="qr/iran.svg" width="80" alt="QR iran"> |
| 🗄️ | **All** | everything (~75k) | Power users and scripts only: ~16 MB | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/all.txt) | |

> [!WARNING]
> **All** is huge. Most phone apps freeze or time out on it. `all-base64.txt` is over 20 MB, which is past jsDelivr's limit, so it has no mirror; use the raw link.

<details>
<summary><b>📋 Copy boxes: size packs</b></summary>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/mini.txt
```
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/lite.txt
```
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/medium.txt
```
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt
```
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/iran.txt
```
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/all.txt
```
</details>

---

## 🔌 By protocol

One protocol per file. Handy when your app supports only some of them, or your network blocks the rest.

| Protocol | What it is | Open file | Base64 | Mirror |
|---|---|:-:|:-:|:-:|
| **VLESS** | Light, the most common, often paired with Reality | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/vless.txt) |
| **VMess** | The classic V2Ray protocol, works in every client | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vmess.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vmess-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/vmess.txt) |
| **Trojan** | Looks like ordinary HTTPS | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/trojan.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/trojan-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/trojan.txt) |
| **Shadowsocks** | Simple and fast, supported almost everywhere | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/shadowsocks.txt) |
| **Hysteria2** | QUIC/UDP, very fast on lossy lines | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/hysteria2.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/hysteria2-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/hysteria2.txt) |
| **TUIC** | QUIC/UDP, low latency | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tuic.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tuic-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/tuic.txt) |
| **WireGuard** | VPN-style UDP tunnel | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/wireguard.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/wireguard-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/wireguard.txt) |

### 🔐 By security layer

| Layer | What it is | Open file | Base64 | Mirror |
|---|---|:-:|:-:|:-:|
| **Reality** | Borrows a real site's TLS handshake; the hardest to detect | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/reality.txt) |
| **TLS** | Encrypted like normal HTTPS, any protocol | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tls.txt) | [🔤 b64](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tls-base64.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/tls.txt) |

> [!NOTE]
> The protocol and security files are not tested by the verifier, only harvested and filtered; some are big (VLESS ~8 MB, TLS ~6 MB). For day-to-day use the tested bundles above are the better pick.

<details>
<summary><b>📋 Copy boxes: every protocol and security link</b></summary>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vless.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/vmess.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/trojan.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/shadowsocks.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/hysteria2.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tuic.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/wireguard.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/reality.txt
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/tls.txt
```
</details>

---

## 🌍 Proxies (HTTP / SOCKS)

<a href="../proxies/STATUS.md"><img alt="proxies" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fbadge.json&style=flat-square"></a>
<a href="../proxies/STATUS.md"><img alt="density" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fdensity-badge.json&style=flat-square"></a>

Plain HTTP, SOCKS5 and SOCKS4 proxies. Each one had to open a real TLS tunnel to GitHub and return data within 8 seconds to get in. A proxy leaves the list after it fails three runs in a row.

| File | What's inside | Open file | Mirror |
|---|---|:-:|:-:|
| **proxies/all.txt** | Every working proxy, one per line | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/all.txt) | [🌐 CDN](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/proxies/all.txt) |
| **proxies/STATUS.md** | Counts, test method, protocol split | [📊 view](../proxies/STATUS.md) | |
| **proxies/sources.txt** | Where they are collected from | [📄 raw](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/sources.txt) | |

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/all.txt
```

Each line looks like this:

```text
socks5://203.0.113.7:1080 | DE | 412ms | 3d
```

`scheme://host:port`, then country, handshake time and days alive. Everything after the first space is ignored by tools, so you can feed the file as it is. Use them in a browser extension (FoxyProxy, SwitchyOmega), in Telegram (Settings → Data and Storage → Proxy → SOCKS5), or with `curl -x`.

> [!CAUTION]
> Public proxies are run by strangers and are **not encrypted** by themselves. Fine for reaching a blocked site; never send passwords or banking over an HTTP proxy. A V2Ray config from the sections above is the safer choice.

---

## 📲 Add a link to your app

Every link on this page is a **subscription link**: add it once, and the app pulls the fresh list each time you press *Update*.

<details open>
<summary><b>🤖 Android: v2rayNG</b></summary>

1. Open the ☰ menu → **Subscription group setting** → **+**.
2. Give it a name, paste the link into **URL**, save.
3. Back on the main screen: ⋮ → **Update subscription**.
4. ⋮ → **Test all real delay**, then sort by delay and tap the fastest. Press ▶.
</details>

<details>
<summary><b>🤖 Android / 🍎 iOS / 💻 desktop: Hiddify</b></summary>

1. Copy the link.
2. Tap **+** (New profile) → **Add from clipboard**.
3. Tap the big connect button. Hiddify picks the best server on its own.
</details>

<details>
<summary><b>🪟 Windows: v2rayN</b></summary>

1. **Subscription group** → **Subscription group settings** → **Add**.
2. Paste the link into **URL**, give it a remark, **OK**.
3. **Subscription group** → **Update subscriptions without proxy**.
4. Select all servers → right click → **Test real delay**, sort, set the fastest as active.
</details>

<details>
<summary><b>🤖 Android: NekoBox · 🍎 iOS: Streisand / Shadowrocket / V2Box</b></summary>

- **NekoBox**: Groups → **+** → Type **Subscription** → paste URL → save → update.
- **Streisand / V2Box**: **+** → **Add subscription** (or *Subscription URL*) → paste → update.
- **Shadowrocket**: **+** → Type **Subscribe** → paste into URL → Done → pull to refresh.
</details>

<details>
<summary><b>📷 Scanning a QR code</b></summary>

Most mobile apps have **Import from QR code** / **Scan** in the **+** menu. Scan a QR from the tables above with your phone while this page is open on another screen. The QR holds the subscription link, so it keeps updating like a pasted one.
</details>

> [!IMPORTANT]
> Add the link as a **subscription**, not with *Import config from clipboard*. Pasting the URL as a single config does nothing.
> Clash / Clash Meta / Mihomo need a YAML profile; these files are plain share-link lists and won't load there directly.

---

## 🔤 Raw, Base64 or mirror?

| Link type | Example | When to use it |
|---|---|---|
| 📄 **Raw** `.txt` | `.../bundles/verified.txt` | The default. One `vless://`, `vmess://` … link per line. Works in v2rayNG, v2rayN, Hiddify, NekoBox, Streisand. |
| 🔤 **Base64** `-base64.txt` | `.../bundles/verified-base64.txt` | Older clients and Shadowrocket-style apps that expect the whole list base64-encoded. Same configs. |
| 🌐 **jsDelivr mirror** | `cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/...` | When GitHub raw is blocked or slow. Served from a CDN, can lag behind GitHub by up to ~12 hours. Max 20 MB per file. |

To open a file in the browser and copy single configs by hand, click any **📄 raw** link above: it is plain text, one config per line.

---

## 🗂️ Everything else in this folder

| Path | What it is |
|---|---|
| [`bundles/`](bundles/) | All the bundle files above, plus [`index.txt`](bundles/index.txt) listing them with live counts |
| [`all.txt`](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/all.txt) | Not configs: a list of **other people's subscription links** that are alive. Paste it into the app's *Auto Mode* or feed it to your own tools |
| [`STATUS.md`](STATUS.md) | Ranking of every source: score, reach, speed, freshness, last change |
| [`verify/report.json`](verify/report.json) | Last verifier run: how many configs tested, passed, dropped |
| `retired.txt`, `status.json`, `verify/*.json` | Machine state for the harvester (large; not meant for apps) |

How a config gets here: sources are harvested ➜ duplicates and junk removed ➜ the verifier opens real sites through each server every 3 hours ➜ the best land in **Verified / Top 30**. Full details: [main README](../README.md).

---

<div dir="rtl">

## 🇮🇷 راهنمای فارسی

**یه لینک رو یک‌بار توی برنامه‌ت اضافه کن، خودش به‌روز می‌شه.** باندل‌های تست‌شده هر ۳ ساعت، بقیه روزی دو بار.

**کدوم لینک رو بردارم؟**

| اگه… | این لینک |
|---|---|
| نمی‌دونی کدوم، یا فقط می‌خوای وصل شی | **Verified** (پیشنهادی) |
| اینترنتت فیلتر شدیده | **Verified Iran** |
| اینترنتت کنده یا گوشیت ضعیفه | **Verified Lite** یا **Mini** |
| فقط سریع‌ترین‌ها رو می‌خوای | **Top 30** |
| سرور بیشتر می‌خوای | **Best** یا **Medium** |

**لینک پیشنهادی (روش نگه دار، آیکن کپی سمت راست رو بزن):**

</div>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

<div dir="rtl">

**اگه گیت‌هاب برات باز نمی‌شه** همون فایل از مسیر جایگزین (میرور jsDelivr):

</div>

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

<div dir="rtl">

**اضافه کردن در v2rayNG:** منوی ☰ ← Subscription group setting ← دکمه + ← لینک رو توی URL بذار و ذخیره کن ← برگرد، از منوی ⋮ بزن Update subscription ← بعد Test all real delay ← سریع‌ترین رو انتخاب کن و وصل شو.

**اضافه کردن در Hiddify:** لینک رو کپی کن ← دکمه + ← Add from clipboard ← دکمه اتصال.

**اضافه کردن در v2rayN (ویندوز):** Subscription group ← Subscription group settings ← Add ← لینک توی URL ← OK ← بعد Update subscriptions.

**نکته‌ها:**
- لینک رو به‌صورت **Subscription** اضافه کن، نه «Import from clipboard» به‌عنوان یه کانفیگ تکی.
- اگه چیزی وصل نشد، اول Update subscription بزن، بعد تست پینگ دوباره.
- لینک‌های **Base64** همون کانفیگ‌ها هستن، برای برنامه‌هایی که فرمت base64 می‌خوان (مثل Shadowrocket).
- فایل **All** خیلی بزرگه (حدود ۱۶ مگ)؛ گوشی معمولاً هنگ می‌کنه. سراغش نرو مگه برای اسکریپت.
- **پروکسی‌های HTTP/SOCKS** (فایل `proxies/all.txt`) رمزنگاری ندارن؛ برای باز کردن سایت فیلترشده یا تلگرام خوبن، ولی رمز و اطلاعات بانکی باهاشون نفرست.

</div>

---

<div align="center">
<sub>Generated lists, nothing edited by hand. Free to use. If it helped, a ⭐ on the <a href="https://github.com/morpheusadam/v2ray-config">repo</a> keeps it going.</sub>
</div>
