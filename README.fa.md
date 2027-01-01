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
<sub>🕒 Last test <b>2027-01-01T17:28:20Z</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s) · 🇮🇷 10 also opened from inside Iran</sub>

| Rank | Protocol | Security | Transport | Server | Ping | Speed | Iran |
|:-:|:--|:--|:--|:-:|--:|--:|:-:|
| 🥇 1 | **VLESS** | 🔒 TLS | XHTTP | 🇩🇪 DE | 838 ms | 794 kB/s | ✅ |
| 🥈 2 | **Shadowsocks** | — | TCP | 🇺🇸 US | 180 ms | 406 kB/s | ✅ |
| 🥉 3 | **Shadowsocks** | — | TCP | 🇺🇸 US | 85 ms | 1.4 MB/s | ✅ |
| 🏅 4 | **Shadowsocks** | — | TCP | 🇺🇸 US | 94 ms | 1.6 MB/s | ✅ |
| 🏅 5 | **Shadowsocks** | — | TCP | 🇺🇸 US | 81 ms | 1.2 MB/s | ✅ |
| 🏅 6 | **VLESS** | 🛡️ Reality | XHTTP | 🇺🇸 US | 265 ms | 1.4 MB/s | ✅ |
| 🏅 7 | **Shadowsocks** | — | TCP | 🇺🇸 US | 179 ms | 786 kB/s | ✅ |
| 🏅 8 | **VLESS** | 🛡️ Reality | TCP | 🇩🇪 DE | 577 ms | 427 kB/s | ✅ |
| 🏅 9 | **Shadowsocks** | — | TCP | 🇺🇸 US | 92 ms | 1.3 MB/s | ✅ |
| 🏅 10 | **Shadowsocks** | — | TCP | 🇺🇸 US | 111 ms | 1.5 MB/s | ✅ |

**📋 All 10 in one box.** Press the copy icon at the top right of the box, then in your app choose **Import from clipboard**: every line becomes one server.

```text
vless://e09c2ee4-ccec-47b9-fe5c-9d3a3de10a8a@kala.fortresshost.ir:443?type=xhttp&encryption=mlkem768x25519plus.native.0rtt.0Vh97j6xS7KWSt0KJUlPGDqvOnB6YEWo0xWQ3HQgYm4&path=%2FMeh%3Fdi%3D443&host=kala.fortresshost.ir&mode=auto&extra=%7B%22scMaxBufferedPosts%22%3A30%2C%22scMaxEachPostBytes%22%3A%221000000%22%2C%22scStreamUpServerSecs%22%3A%2220-80%22%2C%22xPaddingBytes%22%3A%22100-1000%22%2C%22scMinPostsIntervalMs%22%3A%2230%22%2C%22xmux%22%3A%7B%22maxConcurrency%22%3A%2216-32%22%2C%22hMaxRequestTimes%22%3A%22600-900%22%2C%22hMaxReusableSecs%22%3A%221800-3000%22%7D%7D&security=tls&fp=chrome&alpn=h2&sni=kala.fortresshost.ir#%F0%9F%87%A9%F0%9F%87%AA%20DE%20tls-0130
ss://YWVzLTI1Ni1nY206a0RXdlhZWm9UQmNHa0M0@15.204.246.108:8881#%F0%9F%87%BA%F0%9F%87%B8%20United%20States%20%C2%B7%20Reston%20%C2%B7%206f1881aa
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@79.110.54.178:19999#@v2FreeHub
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@185.242.5.114:19999#@v2FreeHub
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0@82.102.31.194:19999#%F0%9F%87%BA%F0%9F%87%B8%20%5B294.5ms%20%2B%2F-4ms%5D%204Mohsen-5716cb1d54
vless://525253ff-1c7d-4303-a11a-5de41ad00ae1@66.179.95.26:443?encryption=none&extra=%7B%22xmux%22:%7B%22hKeepAlivePeriod%22:0%2C%22hMaxReusableSecs%22:%221800-3000%22%2C%22maxConcurrency%22:%220%22%2C%22maxConnections%22:%223%22%7D%7D&fp=safari&host=us1.waspguard.ru&mode=auto&path=/api/geo/hjgkhjgkhjgk&pbk=HNG3LMuumgm0WC7-8cvvQseY0Iz-1jyQfY_S1RMEsw8&security=reality&sid=ae15116a1fb99374&sni=us1.waspguard.ru&type=xhttp#@Ariston_ch-280ms
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@142.202.48.52:19999#%F0%9F%87%BA%F0%9F%87%B8%20%E7%BE%8E%E5%9B%BD%20%28United%20States%29%20143%20-%20xiaohe
vless://67289a8d-0af5-40cb-84ba-8574bf65650e@104.224.47.123:443?security=reality&pbk=SbVKOEMjK0sIlbwg4akyBg5mL5KZwwB-ed4eEE7YnRc&flow=xtls-rprx-vision&fp=chrome&sni=mother-earth.fyi#ProxyRift%20052
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@82.102.30.34:19999#@v2FreeHub
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0=@23.157.40.85:19999#%F0%9F%87%AA%F0%9F%87%BA%20AetrisVPN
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
