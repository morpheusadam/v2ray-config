<div align="center">

<img src="docs/banner.svg" alt="v2ray-config" width="100%">

# کانفیگ رایگان V2Ray: VLESS، VMess، Trojan، Shadowsocks، Hysteria2

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="⚡ اتصال با یک لمس" height="56" src="https://img.shields.io/badge/%E2%9A%A1%20Connect%20in%20one%20tap-00A868?style=for-the-badge&labelColor=1f1f22"></a>

### [⚡ اتصال با یک لمس → morpheusadam.github.io/v2ray-config](https://morpheusadam.github.io/v2ray-config/)

**افزودن مستقیم به برنامه، کپی یا اسکن QR. همهٔ کانفیگ‌ها هر ۳ ساعت روی سایت‌های واقعی تست می‌شوند.**

<p>
<a href="../../stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="../../commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=updated&color=blue"></a>
<a href="../../actions/workflows/verify.yml"><img alt="Verify" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=tested%20every%203h&logo=githubactions&logoColor=white"></a>
</p>

<sub><a href="README.md">English</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

<div dir="rtl">

## خانوادهٔ ما

سه پروژه که کنار هم کار می‌کنند. گیت‌هاب کانفیگ‌ها را تست و رتبه‌بندی می‌کند. هر برنامه بعد از آن بالای فهرست را روی اینترنت خود کاربر امتحان می‌کند، یاد می‌گیرد روی آن شبکه کدام کانفیگ‌ها کار می‌کنند و همان‌ها را نگه می‌دارد.

| پروژه | چه کار می‌کند | دریافت |
|---|---|---|
| **v2ray-config** | ساب رایگان و تست‌شده. یک Action در گیت‌هاب هر ۳ ساعت با هر کانفیگ سایت‌های واقعی را باز می‌کند، نتیجه را رتبه‌بندی می‌کند و امتیاز دسترسی از ایران و امتیاز جمعی کاربران را اضافه می‌کند. بدون ثبت‌نام. | <a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Subscription links" src="https://img.shields.io/badge/Subscription%20links-00A868?style=for-the-badge"></a> |
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | برنامهٔ اندروید (فورک v2rayNG). مسابقهٔ «اول وصل شو» هدفش اتصال کارکرد در کمتر از ۲۰ ثانیه است؛ بعد یک استخر ۶ سروری و نگهبان زنده اتصال را نگه می‌دارند. نسخهٔ 2.8.0 شبکهٔ تو را یاد می‌گیرد. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0"><img alt="Download v2rayV 2.8.0" src="https://img.shields.io/badge/Download-2.8.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | برنامهٔ ویندوز، لینوکس و مک (فورک v2rayN). همان مغز Auto Mode برنامهٔ v2rayV، با رابط دسکتاپ بازطراحی‌شده. نسخهٔ 7.26.0. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

</div>

---

## شروع سریع

**گوشی (اندروید 7.0 به بالا):** فایل APK برنامهٔ v2rayV را از [انتشار 2.8.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0) دانلود و نصب کن، برنامه را باز کن و دکمهٔ پاور را بزن. خودش ساب را می‌گیرد، تست می‌کند و وصل می‌شود.

**دسکتاپ (ویندوز، لینوکس، مک):** نسخهٔ مناسب سیستمت را از [انتشار 7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0) دانلود و اجرا کن. Auto Mode همین ساب را می‌خواند.

**هر کلاینت دیگر:** یکی از لینک‌های ساب پایین را paste کن.

## 📡 لینک‌های ساب

**یکی** از لینک‌ها را در بخش Subscription برنامه‌ات paste کن. لیست هر ۳ ساعت خودش به‌روز می‌شود؛ یک بار اضافه کن و تمام.

| | ساب | مناسب برای | Mirror |
|:-:|:--|:--|:-:|
| ✅ | **[تأییدشده](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt)** <sub>پیشنهادی</sub> | همه. فقط کانفیگ‌هایی که در آخرین تست سایت واقعی باز کردند | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt) |
| ⚡ | **[۳۰ تای سریع](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt)** | ۳۰ کانفیگ سریع‌تر، با همان رتبه‌بندی برنامه‌ها | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt) |
| 🪶 | **[سبک](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt)** | اینترنت کند یا گوشی ضعیف | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt) |
| 🇮🇷 | **[اینترنت فیلترشده](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt)** | پروتکل‌هایی که از فیلتر رد می‌شوند | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt) |

**آمادهٔ کپی** (آیکون کپی سمت راست هر باکس):

**✅ تأییدشده** <sub>پیشنهادی</sub>
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**⚡ ۳۰ تای سریع**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt
```

**🪶 سبک**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 اینترنت فیلترشده**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

<details>
<summary>🌍 <b>raw.githubusercontent.com باز نمی‌شود؟</b> همین چهار لینک از mirror جی‌اس‌دلیور</summary>

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt
```

</details>

ساب‌های بیشتر (بر اساس پروتکل، Reality، TLS، همهٔ ۷۰ هزار کانفیگ) پایین‌تر در **📊 همهٔ باندل‌ها** است.

---

## 🏆 ۱۰ کانفیگ برتر: همه را یک‌جا کپی کن

<!-- BEST:START -->
<sub>🕒 Last test <b>2026-12-31T17:15:46Z</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s) · 🇮🇷 10 also opened from inside Iran</sub>

| Rank | Protocol | Security | Transport | Server | Ping | Speed | Iran |
|:-:|:--|:--|:--|:-:|--:|--:|:-:|
| 🥇 1 | **VLESS** | 🛡️ Reality | TCP | 🇷🇴 RO | 729 ms | 386 kB/s | ✅ |
| 🥈 2 | **VLESS** | 🛡️ Reality | XHTTP | 🇺🇸 US | 213 ms | 1.9 MB/s | ✅ |
| 🥉 3 | **VLESS** | 🛡️ Reality | TCP | 🇯🇵 JP | 572 ms | 345 kB/s | ✅ |
| 🏅 4 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 162 ms | 1.3 MB/s | ✅ |
| 🏅 5 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 240 ms | 702 kB/s | ✅ |
| 🏅 6 | **VMess** | 🔒 TLS | TCP | 🇺🇸 US | 228 ms | 472 kB/s | ✅ |
| 🏅 7 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 141 ms | 1.1 MB/s | ✅ |
| 🏅 8 | **VMess** | 🔒 TLS | TCP | 🇺🇸 US | 128 ms | 1.6 MB/s | ✅ |
| 🏅 9 | **Shadowsocks** | — | TCP | 🇺🇸 US | 174 ms | 720 kB/s | ✅ |
| 🏅 10 | **Shadowsocks** | — | TCP | 🇺🇸 US | 176 ms | 654 kB/s | ✅ |

**📋 All 10 in one box.** Press the copy icon at the top right of the box, then in your app choose **Import from clipboard**: every line becomes one server.

```text
vless://06285b43-b428-4512-9e49-715154406d4a@194.242.46.101:443?flow=xtls-rprx-vision&fp=firefox&pbk=O9yxLy77NJhH6PTE3WpGepSfyHFrZ2lodsQ4hgJ6mWE&security=reality&sid=15a718e184b318cd&sni=buchacloud.msemse.ru#@Ariston_ch-547ms
vless://525253ff-1c7d-4303-a11a-5de41ad00ae1@66.179.95.26:443?mode=auto&path=%2Fapi%2Fgeo%2Fhjgkhjgkhjgk&security=reality&encryption=none&extra=%7B%22xmux%22%3A%7B%22hKeepAlivePeriod%22%3A0%2C%22hMaxReusableSecs%22%3A%221800-3000%22%2C%22maxConcurrency%22%3A%220%22%2C%22maxConnections%22%3A%223%22%7D%7D&pbk=HNG3LMuumgm0WC7-8cvvQseY0Iz-1jyQfY_S1RMEsw8&host=us1.waspguard.ru&fp=safari&type=xhttp&sni=us1.waspguard.ru&sid=ae15116a1fb99374#%F0%9F%87%BA%F0%9F%87%B8%20US%20reality-0126
vless://aadf7985-9cc4-456b-b8ec-7cdd7d5f11a6@38.207.136.179:443?flow=xtls-rprx-vision&fp=chrome&pbk=qU5Hj4zl68gH-PoXoM8mFW0Ow0HT0xbxsbwgk5aQ0Co&security=reality&sid=e60808a5876b245d&sni=www.apple.com#@Ariston_ch-500ms
vless://61d7b154-0477-475c-9a3c-bb5947ffad55@aws26-31bb.ir-learn.com:443?alpn=http/1.1&fp=chrome&host=aws26-31bb.ir-learn.com&packetEncoding=xudp&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dliodfjh5z6sct8q5vtfstmyphcbpugn4luykgiyf4c9sah378e4egolt19xu3o5g&security=tls&sni=aws26-31bb.ir-learn.com&type=ws#%F0%9F%87%BA%F0%9F%87%B8%20United%20States%20%C2%B7%20Ashburn%20%C2%B7%20aad53564
vless://a3a26b69-84b3-4355-af99-64962794f5e3@aws25-1c33.ir-learn.com:443?security=tls&type=ws&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dk8cw23t17jcly5pszjw7f1uf073k8cvpihnbfbxftsvaludehjobffxeuqnebd9s&packetEncoding=xudp&alpn=http%2F1.1&sni=aws25-1c33.ir-learn.com&fp=chrome&encryption=none#%F0%9F%87%BA%F0%9F%87%B8US_2039
vmess://eyJ2IjogIjIiLCAiYWlkIjogIjAiLCAic2N5IjogImF1dG8iLCAibmV0IjogInRjcCIsICJ0eXBlIjogIiIsICJ0bHMiOiAidGxzIiwgInNuaSI6ICJ4bWZobHB5LmNvbSIsICJwcyI6ICJbc291cmNlLWNsYWltZWRdIFtzb2NrZXQ6cGFzc2VkXSBb8J+HuvCfh7ggVVNdIFZNZXNzLXRjcCB8IHNyYzoweHJhZGlrYWwtYWxsIHwgNTNtcyIsICJhZGQiOiAiNjYuMTg1LjMwLjE4NiIsICJwb3J0IjogMTI3MCwgImlkIjogIjVjMDQwZjFkLTQ1ZGItNDNiZC04ZDQ2LWU0OTUwZTQzMzczNSJ9
vless://61d7b154-0477-475c-9a3c-bb5947ffad55@100.62.176.71:443?encryption=none&security=tls&sni=aws26-31bb.ir-learn.com&fp=chrome&alpn=http%2F1.1&type=ws&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dliodfjh5z6sct8q5vtfstmyphcbpugn4luykgiyf4c9sah378e4egolt19xu3o5g#%5Bsource-claimed%5D%20%5Bsocket%3Apassed%5D%20%5B%F0%9F%87%BA%F0%9F%87%B8%20US%5D%20VLESS-ws%20%7C%20src%3A0xradikal-all%20%7C%202ms
vmess://eyJhZGQiOiAiNjcuMjIwLjk1LjQ5IiwgImFpZCI6ICIwIiwgImFscG4iOiAiIiwgImZwIjogIiIsICJob3N0IjogIiIsICJpZCI6ICI1YzA0MGYxZC00NWRiLTQzYmQtOGQ0Ni1lNDk1MGU0MzM3MzUiLCAibmV0IjogInRjcCIsICJwYXRoIjogIiIsICJwb3J0IjogIjEyNzAiLCAicHMiOiAi8J+HuvCfh7ggQENBQV9WMnJheSB8IFRTIiwgInNjeSI6ICJhdXRvIiwgInNuaSI6ICJ4bWZobHB5LmNvbSIsICJ0bHMiOiAidGxzIiwgInR5cGUiOiAiIiwgInYiOiAiMiJ9
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0@67.219.151.70:19999#%F0%9F%87%BA%F0%9F%87%B8%20Columbus
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@69.30.254.115:19999#@v2FreeHub
```
<!-- BEST:END -->

---

## کدام کلاینت؟

<div dir="rtl">

| کلاینت | پلتفرم | روش |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | برای همین لیست ساخته شده. یک‌بار دکمهٔ پاور را بزن؛ خودش import، تست و وصل می‌کند. آخرین نسخه: [2.8.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0). |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max) | Windows، Linux، macOS | همتای دسکتاپ، با همان مغز Auto Mode. آخرین نسخه: [7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0). |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | تنظیمات ساب ← **+** ← paste |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows، macOS، Linux | Subscriptions ← Add ← paste |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups ← **+** ← Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | همه | New profile ← From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | همه | هر ابزاری که ساب را تبدیل کند |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | همه | به converter نیاز دارد — اینجا URI خام منتشر می‌شود نه YAML کلش |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription ← paste |

</div>

<div dir="rtl">

## چطور کار می‌کند، به زبان ساده

1. **جمع‌آوری.** `harvest.py` کانفیگ‌ها را از منبع‌های عمومی زیادی جمع می‌کند و تکراری‌ها را حذف می‌کند.
2. **تست.** هر ۳ ساعت یک Action در گیت‌هاب برای هر کانفیگ یک تونل واقعی بالا می‌آورد و از داخل آن سایت‌های واقعی (YouTube، Wikipedia، BBC) را باز می‌کند. کانفیگ‌هایی که این سایت‌ها را باز کنند وارد بستهٔ verified می‌شوند.
3. **رتبه‌بندی.** کانفیگ‌های سالم رتبه می‌گیرند و دو تعدیل کوچک اضافه می‌شود: احتمال دسترسی از ایران (کانفیگ‌های پشت CDN و Reality با SNI پرکاربرد کمی امتیاز بیشتر و TLS ساده به آدرس ناشناس کمی کمتر می‌گیرند) و، وقتی برای یک سرور دست‌کم ۵ گزارش ناشناس از برنامه‌ها رسیده باشد، چیزی که کاربران واقعاً دیده‌اند.
4. **انتشار.** نتیجه به شکل لینک‌های ساب بالا و فایل `app/feed.json` منتشر می‌شود که برنامه‌ها آن را می‌خوانند.
5. **انتخاب روی دستگاه.** برنامه بالای فهرست را روی اینترنت خود کاربر تست می‌کند. زمان‌های انتظار با شبکه تنظیم می‌شوند، یک مسابقه اولین کانفیگی را که به اینترنت واقعی می‌رسد برمی‌دارد، یک استخر ۶ سروریِ متنوع آماده می‌ماند و یک نگهبان زنده وقتی اتصال قطع شود یا سرعت یکدفعه بیفتد عوض می‌کند. آنچه روی یک شبکه جواب داده برای همان شبکه به خاطر سپرده می‌شود. وقتی اینترنت بین‌الملل قطع است، حالت ملی با DNS-over-HTTPS دوباره تلاش می‌کند و آدرس‌های تمیز Cloudflare را اسکن می‌کند.

</div>

<details>
<summary><b>📊 همهٔ بسته‌ها و عددهای آخرین تست</b></summary>





</details>

چطور کار می‌کند، الگوریتم‌ها و سؤال‌ها: **[docs/HOW-IT-WORKS.fa.md](docs/HOW-IT-WORKS.fa.md)**

---

## ⭐ آمار ستاره‌ها

[![Star History Chart](https://api.star-history.com/svg?repos=morpheusadam/v2ray-config&type=Date)](https://star-history.com/#morpheusadam/v2ray-config&Date)

اگر به کارت آمد، یک ستاره (بالا سمت راست) کمک می‌کند بقیه هم لینک سالم پیدا کنند.
