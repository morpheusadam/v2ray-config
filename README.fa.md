<div align="center">

<img src="docs/banner.svg" alt="v2ray-config — free V2Ray subscription links, rebuilt from measurement every day" width="100%">

# کانفیگ و ساب رایگان V2Ray — VLESS، VMess، Trojan، Shadowsocks، Hysteria2

**لیستی که هر روز از روی اندازه‌گیری دوباره ساخته می‌شود، نه یک‌بار جمع شده و رها شده.**

هر لینک اینجا دانلود، decode و ثابت شده که کانفیگ سالم دارد. هر پروکسی اینجا قبل از ورود،
یک تونل TLS واقعی به GitHub باز کرده. هیچ‌چیز روی حرف قبول نشده.

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="اتصال با یک لمس" src="https://img.shields.io/badge/%E2%9A%A1%20%D8%A7%D8%AA%D8%B5%D8%A7%D9%84%20%D8%A8%D8%A7%20%DB%8C%DA%A9%20%D9%84%D9%85%D8%B3-00A868?style=for-the-badge&labelColor=1f1f22"></a>

<sub>افزودن به اپ با یک لمس، دکمهٔ کپی و QR: <a href="https://morpheusadam.github.io/v2ray-config/">https://morpheusadam.github.io/v2ray-config/</a></sub>

<p>
<a href="https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/all.txt"><img alt="Subscription catalog" src="https://img.shields.io/badge/%D9%84%DB%8C%D9%86%DA%A9%20%D8%B3%D8%A7%D8%A8-00A868?style=for-the-badge"></a>
<a href="https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/all.txt"><img alt="Proxy list" src="https://img.shields.io/badge/%D9%84%DB%8C%D8%B3%D8%AA%20%D9%BE%D8%B1%D9%88%DA%A9%D8%B3%DB%8C-6C4EF5?style=for-the-badge"></a>
<a href="subs/STATUS.md"><img alt="Standings" src="https://img.shields.io/badge/%D8%AC%D8%AF%D9%88%D9%84%20%D8%B2%D9%86%D8%AF%D9%87-1f1f22?style=for-the-badge"></a>
</p>

[![Subscriptions](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fsubs%2Fbadge.json&style=for-the-badge&color=00c853)](subs/all.txt)
[![Proxies](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fbadge.json&style=for-the-badge&color=6c4ef5)](proxies/all.txt)
[![Density](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fproxies%2Fdensity-badge.json&style=for-the-badge&color=0aa36b)](proxies/STATUS.md)

[![Daily update](https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/daily.yml?style=flat-square&label=daily%20rebuild&logo=githubactions&logoColor=white)](../../actions)
[![Last commit](https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=last%20update&color=blue)](../../commits/main)
[![Stars](https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow)](../../stargazers)
[![Forks](https://img.shields.io/github/forks/morpheusadam/v2ray-config?style=flat-square&color=blue)](../../forks)
[![Verify](https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=verify%20(3h)&logo=githubactions&logoColor=white)](../../actions/workflows/verify.yml)
[![License](https://img.shields.io/github/license/morpheusadam/v2ray-config?style=flat-square&color=lightgrey)](LICENSE)

[English](README.md) · **فارسی** · [Русский](README.ru.md) · [中文](README.zh.md)

</div>

---

<div dir="rtl">

**فهرست:** [شروع سریع](#شروع-سریع) · [ده کانفیگ برتر](#ده-کانفیگ-برتر) · [چه چیز جدید است](#چه-چیز-جدید-است) · [لینک ساب](#لینک-ساب-را-بردار) · [کدام کلاینت؟](#کدام-کلاینت) · [عددهای زنده](#عددهای-زنده) · [چطور ساخته می‌شود](#چطور-ساخته-میشود) · [Star History](#star-history)

---

## شروع سریع

روی دکمهٔ کپیِ هر کادر بزن و در کلاینتت به‌عنوان لینک ساب (subscription) paste کن. تمام. اگر اولین باری است که این کار را می‌کنی، [صفحهٔ یک‌لمسی](https://morpheusadam.github.io/v2ray-config/) را باز کن و روی **Add to app** بزن.

**۱. Verified (پیشنهادی).** فقط کانفیگ‌هایی که در آخرین اجرا از یک تونل واقعی سایت‌های واقعی را باز کرده‌اند؛ هر ۳ ساعت دوباره تست می‌شود:

</div>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

<div dir="rtl">

**۲. Verified lite.** همین ایده، اما کوتاه، برای اینترنت ضعیف یا گوشی کم‌حافظه:

</div>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

<div dir="rtl">

**۳. Best.** ۲۰۰۰ کانفیگ از منابعی که امتیازشان ۸۵ یا بیشتر بود:

</div>

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt
```

<div dir="rtl">

**raw.githubusercontent.com پیش تو بسته است؟** همین فایل‌ها از آینهٔ jsDelivr:

</div>

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
```

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/best.txt
```

<div dir="rtl">

روی شبکهٔ فیلترشده `verified-iran.txt` (همان پوشه) را هم امتحان کن. نمی‌دانی کلاینتت لینک را کجا می‌گیرد؟ [کدام کلاینت؟](#کدام-کلاینت) را ببین.

---

## ده کانفیگ برتر

ده کانفیگ برتر که زنده تست شده‌اند، هرکدام در یک کادر جدا تا یک کانفیگ را مستقیم کپی کنی. این لیست هر ۳ ساعت با اجرای تأیید (verify) به‌روز می‌شود.

</div>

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

<div dir="rtl">

---

## چه چیز جدید است

- **تأیید با تونل واقعی.** یک workflow در GitHub Actions ([`verify.yml`](.github/workflows/verify.yml)، هر ۳ ساعت) هزاران کانفیگ را با xray-knife از تونل‌های واقعی Xray رد می‌کند و روی سایت‌های واقعی (YouTube، Wikipedia، BBC) می‌آزماید، نه فقط یک URL تست. خیلی از سرورها به `generate_204` جواب می‌دهند و بعد TLS هر سایت واقعی را reset می‌کنند: روی گوشی «وصل» دیده می‌شوند و هیچ‌چیز باز نمی‌شود. این مرحله آن‌ها را می‌گیرد. جزئیات در [`verify.py`](verify.py).
- **بسته‌های جدید:** `verified.txt` و `verified-lite.txt` و `verified-iran.txt`، فقط سرورهایی که در آخرین اجرا سایت واقعی باز کرده‌اند. سرورهای مرده و whitelist-only از بسته‌های قبلی هم حذف می‌شوند و سرورهای تأییدشده اول می‌آیند.
- **`subs/verify/blocklist.json`:** سرورهایی که URLهای تست را رد می‌کنند ولی TLS سایت‌های واقعی را reset می‌کنند، همراه با همسایه‌هایشان در همان /24. اپ اندروید [v2rayV](apps/v2rayV) این فایل را دانلود می‌کند و از آن‌ها رد می‌شود.
- **Auto Mode در v2rayV:** یک استخر ۵ تا ۶ تایی از سرورها نگه می‌دارد، سریع وصل می‌شود، با افت سرعت خودش سرور را عوض می‌کند و ساب‌های قدیمی‌تر از ۴۲ ساعت را کهنه حساب می‌کند.

---

</div>

<div dir="rtl">

## لینک ساب را بردار

یکی از این‌ها را در کلاینتت وارد کن. تمام کار همین است.

</div>

**کاتالوگ ساب‌ها** — فهرست منابع، بهترین‌ها اول:

```
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/all.txt
```

**لیست پروکسی** — HTTP و SOCKS4a و SOCKS5 که از شبکهٔ فیلترشده به GitHub می‌رسند:

```
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/proxies/all.txt
```

<div dir="rtl">

> [!IMPORTANT]
> فایل `subs/all.txt` فهرستی از **لینک‌های ساب** است، نه فهرستی از سرور. بیشتر کلاینت‌ها یک
> لینک می‌خواهند که خودش کانفیگ برگرداند — برای آن‌ها یکی از ردیف‌های
> [جدول برترین‌ها](#بهترین-منابع-همین-حالا) را بردار و همان را paste کن. اگر کلاینتت
> می‌تواند یک فایل پر از لینک را import کند (v2rayV، v2rayN، bulk import در NekoBox)،
> کاتالوگ را بده تا خودش همه را بکشد.

### اگر raw.githubusercontent.com پیش تو بسته است

</div>

```
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/all.txt
https://raw.githack.com/morpheusadam/v2ray-config/main/subs/all.txt
```

<div dir="rtl">

همان بایت‌ها، فقط از هاست دیگر. فهرست‌های فیلترینگ که raw را می‌شناسند معمولاً این‌ها را
نمی‌شناسند.

---

## عددهای زنده

</div>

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

<div dir="rtl">

جدول کامل با تاریخچه و تاریخ هر لینک: [subs/STATUS.md](subs/STATUS.md) ·
[proxies/STATUS.md](proxies/STATUS.md)

---

## کدام کلاینت؟

</div>

| کلاینت | پلتفرم | روش |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2rayV) | Android | برای همین لیست ساخته شده. یک‌بار دکمهٔ پاور را بزن — خودش import، تست و وصل می‌کند. |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2rayN-Pro-Max) | Windows، Linux | نسخهٔ دسکتاپ، جایی که Auto Mode از آن شروع شد. آن هم برای همین لیست ساخته شده. |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | تنظیمات ساب ← **+** ← paste |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows، macOS، Linux | Subscriptions ← Add ← paste |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups ← **+** ← Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | همه | New profile ← From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | همه | هر ابزاری که ساب را تبدیل کند |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | همه | به converter نیاز دارد — اینجا URI خام منتشر می‌شود نه YAML کلش |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription ← paste |

<div dir="rtl">

---

## بهترین منابع همین حالا

بر اساس امتیاز پایین، هر روز بازسازی می‌شود. هرکدام را مستقیم در کلاینت بگذار.

</div>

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

<div dir="rtl">

فهرست کامل و رتبه‌بندی‌شدهٔ همهٔ منابع در [`subs/all.txt`](subs/all.txt) است.

---

## چطور ساخته می‌شود

</div>

```mermaid
flowchart LR
    H["harvest<br/>جست‌وجو و جمع‌آوری لینک"] --> S["score<br/>دسترس‌پذیری · تازگی · یکتایی"]
    S --> V["تأیید با تونل واقعی<br/>Xray روی سایت‌های واقعی، هر ۳ ساعت"]
    V --> B["بسته‌ها<br/>verified.txt · best.txt · ..."]
    V --> K["blocklist.json<br/>سرورهای whitelist-only"]
    B --> A["اپ‌ها<br/>v2rayV · v2rayN · Hiddify ..."]
    K --> A
```

<div dir="rtl">

کل مسیر از ابتدا تا انتها همین است. مرحلهٔ اول، با جزئیات:

</div>

```mermaid
flowchart LR
    A["جست‌وجوی GitHub<br/>۱۲ query"] --> B["خواندن هر repo<br/>README و درخت فایل"]
    B --> C["جمع‌آوری لینک‌های<br/>کاندید"]
    C --> D{"دانلودش کن.<br/>کانفیگ دارد؟"}
    D -->|نه| E["ثبت می‌شود، منتشر نه"]
    D -->|بله| F["نمونه‌ای از سرورهایش<br/>با TCP زده می‌شود"]
    F --> G["امتیاز: دسترس‌پذیری · تازگی ·<br/>یکتایی · سرعت · حجم"]
    G --> H["subs/all.txt<br/>بهترین‌ها اول"]
    E -.->|"۱۲ روز سکوت"| I["retired.txt"]
    H -.->|"۱۲ روز بدون تغییر"| I
```

<div dir="rtl">

کل ماجرا یک فایل پایتون است، [`harvest.py`](harvest.py)، فقط با کتابخانهٔ استاندارد، که
روزی یک‌بار با [GitHub Actions](.github/workflows/daily.yml) اجرا می‌شود. بدون سرور، بدون
دیتابیس، بدون API key.

### الگوریتم امتیاز

ترتیب تزئینی نیست. منابع بر اساس عددی بین ۰ تا ۱۰۰ مرتب می‌شوند:

</div>

```
0.34·reach + 0.20·freshness + 0.14·clean + 0.12·speed + 0.12·volume + 0.08·modern
```

| بخش | چه چیزی را می‌سنجد |
|---|---|
| **reach** | چند درصد از نمونهٔ تصادفی سرورهایش دست‌دادن TCP را کامل کردند |
| **freshness** | چند روز از آخرین تغییر محتوای *decode‌شده* گذشته. encode دوبارهٔ همان سرورها تغییر حساب نمی‌شود |
| **clean** | نصفش اینکه چقدر خودش را تکرار نمی‌کند، نصفش اینکه چقدر بقیه را تکرار نمی‌کند |
| **speed** | میانهٔ زمان دست‌دادن. عمداً وزن کم دارد — پایین‌تر توضیح داده شده |
| **volume** | چند کانفیگ دارد، تا سقف ۳۰۰ |
| **modern** | Reality و TLS و Hysteria2 و TUIC به‌جای VMess خالی روی TCP |

<div dir="rtl">

**چرا سرعت تقریباً بی‌اثر است.** مرتب‌کردن سرورها با ping اینجا *بدتر از تصادفی* اندازه‌گیری
شد. سریع‌ترین جواب‌دهنده‌ها در عمل CDN edge هایی بودند جلوی هاست‌های مرده — در ۲۰ میلی‌ثانیه
دست می‌دهند و هیچ ترافیکی نمی‌برند. آنچه اتصال سالم را پیش‌بینی می‌کند دسترس‌پذیری و تازگی
است؛ latency بیشتر فاصلهٔ یک load balancer را نشان می‌دهد.

### دوازده روز، بعد بیرون

لینکی که ۱۲ روز جواب ندهد، یا ۱۲ روز تغییر نکند، از فایل بیرون می‌رود. پاک نمی‌شود — با تاریخ
و دلیلش به [`subs/retired.txt`](subs/retired.txt) می‌رود تا اگر برگشت، دوباره غریبه حساب
نشود. لینک تازه‌کشف‌شده تا وقتی به همان اندازه تماشا نشده مصونیت دارد، چون «۱۲ روز تغییر
نکرده» ادعایی دربارهٔ مشاهده است و روز اول مشاهده‌ای وجود ندارد.

---

## لیست پروکسی مسئلهٔ دیگری است

فایل [`proxies/all.txt`](proxies/all.txt) برای یک کار وجود دارد: رسیدن به GitHub از شبکه‌ای
که آن را بسته، تا کلاینت اصلاً بتواند لیست ساب را دانلود کند.

برای همین تست‌های معمول پروکسی اینجا بی‌فایده‌اند. یک ورودی فقط وقتی قبول می‌شود که تونل TLS
به `raw.githubusercontent.com:443` باز کند — **با نام، نه با IP** — و با `Range: bytes=0-15`
بایت بگیرد، آن هم زیر هشت ثانیه. نتیجه‌اش:

- SOCKS5 باید address type دامنه را بپذیرد. روی شبکه‌ای که DNS دروغ می‌گوید، دادن IP به
  پروکسی کل ماجرا را بی‌اثر می‌کند.
- SOCKS4 باید **SOCKS4a** باشد. SOCKS4 ساده اصلاً نمی‌تواند hostname حمل کند.
- HTTP باید `CONNECT` به ۴۴۳ را اجازه دهد. پروکسی‌هایی که فقط `GET` می‌دهند رایج‌ترین
  false positive یک چکر ساده‌اند و تعدادشان هم کم نیست.

عددی که اهمیت دارد **density** است: از یک نمونهٔ تصادفی فایل، چندتا در پاس دوم هنوز کار
می‌کنند. هر اجرا اندازه‌گیری و در هدر خود فایل نوشته می‌شود. تعداد یعنی کیفیت نیست — لیست
کوچکی که نصفش کار کند از لیست بزرگی که هیچ‌کدامش کار نکند بهتر است.

قالب، با scheme که همیشه نوشته می‌شود چون ورودی برچسب‌دار برای کلاینت یک handshake خرج
دارد و ورودی خالی سه تا:

</div>

```
socks5://1.2.3.4:1080 | DE | 412ms | 12d
http://5.6.7.8:3128 | NL | 780ms | 3d
```

<div dir="rtl">

هرچه بعد از اولین `|` یا فاصله بیاید metadata است و کلاینت‌ها نادیده می‌گیرند.

---

## اضافه‌کردن منبع خودت

دو فایل متنی ساده که هر دو دستی قابل ویرایش‌اند:

- [`rapo.txt`](rapo.txt) — مخزن‌های GitHub برای استخراج لینک ساب، هر خط یک
  `https://github.com/owner/repo`.
- [`proxies/sources.txt`](proxies/sources.txt) — لیست‌های پروکسی، هر خط یک URL.

یک خط اضافه کن و pull request بده. اجرای روز بعد برش می‌دارد، اثباتش می‌کند و کنار بقیه
رتبه‌بندی‌اش می‌کند. منبعی که از کار بیفتد در [proxies/STATUS.md](proxies/STATUS.md) جداگانه
گزارش می‌شود و بی‌صدا شکست نمی‌خورد — همان‌طور که بار اول سه منبع مرده همین‌طور پیدا شدند.

خودت هم می‌توانی اجرایش کنی:

</div>

```bash
python harvest.py subs search       # جست‌وجوی مخزن جدید روی GitHub
python harvest.py subs run          # جمع‌آوری، اثبات، رتبه‌بندی، بازنویسی
python harvest.py proxies run       # کل بخش پروکسی
python harvest.py subs status       # چاپ جدول رتبه‌ها
python harvest.py daily             # همه‌اش، همان که CI اجرا می‌کند
```

<div dir="rtl">

پایتون ۳٫۱۰ به بالا، بدون هیچ وابستگی. `GITHUB_TOKEN` اختیاری است و فقط سقف rate limit را
بالا می‌برد.

مشخصات فنی کامل: [standard.md](standard.md) · قرارداد پروکسی:
[proxies/PROMPT.md](proxies/PROMPT.md)

---

## سؤال‌هایی که واقعاً پرسیده می‌شود

<details>
<summary><b>رایگان است؟ زیرش چیزی هست؟</b></summary>

رایگان است، بدون اکانت، بدون ثبت‌نام، بدون telemetry. هیچ‌کدام از این سرورها را این پروژه
اداره نمی‌کند — کانفیگ‌های عمومی‌اند که آدم‌های دیگر منتشر کرده‌اند و اینجا جمع و تست شده‌اند.
ایرادش ذاتی است: سرور عمومی رایگان مشترک است، غیرقابل‌پیش‌بینی، و ممکن است یک‌شبه ناپدید شود.
دقیقاً به همین دلیل هر روز از نو ساخته می‌شود.

</details>

<details>
<summary><b>هر چند وقت آپدیت می‌شود؟</b></summary>

هر ۲۴ ساعت، ساعت ۰۳:۲۰ UTC، خودکار. بج بالای صفحه زنده از آخرین اجرا خوانده می‌شود؛ اگر
قدیمی بود یعنی job خراب است و خودت می‌بینی.

</details>

<details>
<summary><b>چه پروتکل‌هایی؟</b></summary>

VLESS (با Reality و XTLS)، VMess، Trojan، Shadowsocks، ShadowsocksR، Hysteria، Hysteria2،
TUIC، AnyTLS، Juicity، WireGuard و SOCKS — هر چه منابع بالادستی منتشر کنند. امتیازدهی
Reality و TLS و Hysteria2 را ترجیح می‌دهد، چون این‌ها در برابر active probing دوام می‌آورند
و VMess خالی روی TCP روزبه‌روز کمتر دوام می‌آورد.

</details>

<details>
<summary><b>چرا کلاینتم می‌گوید سرور پیدا نشد؟</b></summary>

تقریباً همیشه چون `subs/all.txt` را در کلاینتی paste کرده‌ای که انتظار لینکِ برگردانندهٔ
کانفیگ دارد. آن فایل فهرستی *از لینک‌ها* است. یا یکی از ردیف‌های
[جدول برترین‌ها](#بهترین-منابع-همین-حالا) را بردار، یا کلاینتی استفاده کن که کاتالوگ import
می‌کند.

</details>

<details>
<summary><b>در ایران، چین یا روسیه کار می‌کند؟</b></summary>

لینک‌ها کار می‌کنند، به شرطی که به GitHub برسی — و سخت‌ترین بخش همین است. mirror ها و لیست
پروکسی دقیقاً برای همین‌اند. دسترسی *از* شبکهٔ سانسورشده به یک سرور مشخص، تنها بخشی است که
از روی یک runner در اروپا قابل تست نیست؛ پس رتبه‌بندی را «این سرورها زنده‌اند» بخوان، نه
«این سرورها از جای تو زنده‌اند».

</details>

<details>
<summary><b>می‌شود جای دیگری هم استفاده کرد؟</b></summary>

لیست پروکسی HTTP/SOCKS معمولی است و هرجا پروکسی کار کند کار می‌کند. لطفاً اسکریپت scrape
رویش نبند — این‌ها سرورهای آدم‌های دیگرند و کوبیدنشان دقیقاً همان کاری است که ناپدیدشان
می‌کند.

</details>

---

## Star History

</div>

[![Star History Chart](https://api.star-history.com/svg?repos=morpheusadam/v2ray-config&type=Date)](https://star-history.com/#morpheusadam/v2ray-config&Date)

<div dir="rtl">

اگر این لیست وقتت را نجات داد، لطفاً به مخزن ستاره (star) بده. هزینه‌ای ندارد و کمک می‌کند بقیه به‌جای لینک مرده، لینک سالم پیدا کنند. ممنون.

---

## حقوقی و صادقانه

برای پژوهش، آموزش و رسیدن به اینترنت آزاد در جایی که محدود شده منتشر شده. هیچ‌چیز اینجا
متعلق به این پروژه نیست و توسط آن اداره یا تأیید نمی‌شود؛ هر ورودی کانفیگ عمومی‌ای است که
شخص دیگری منتشر کرده و اینجا خودکار جمع شده. هیچ ترافیکی از چیزی که من کنترل کنم عبور
نمی‌کند، و نمی‌توانم ضمانت کنم اپراتورهای این سرورها با آن چه می‌کنند — فرض را بر این بگذار
که یک پروکسی عمومی رایگان ترافیکت را می‌بیند، و برای هر چیزی که برایت مهم است رمزنگاری
سرتاسری داشته باش.

قوانینی که به تو مربوط است را رعایت کن. تحت لایسنس [MIT](LICENSE).

</div>

---

<div align="center">

**در کنار [v2rayV](https://github.com/morpheusadam/v2rayV) ساخته شده** — کلاینت اندرویدی که
همین لیست را می‌خواند و با یک فشار خودش وصل می‌شود.

اگر یک بعدازظهر برایت وقت خرید، یک ⭐ کمک می‌کند بقیه هم پیدایش کنند.

<sub>کلمات کلیدی: کانفیگ رایگان v2ray · لینک ساب رایگان · وی‌لس · وی‌مس · تروجان ·
شادوساکس · هیستریا۲ · ریالیتی · کانفیگ v2rayng · پروکسی رایگان · سوکس۵ ·
free v2ray config · vless subscription · 免费节点 · бесплатный впн конфиг</sub>

</div>
