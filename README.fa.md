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
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | برنامهٔ اندروید (فورک v2rayNG). مسابقهٔ «اول وصل شو» هدفش اتصال کارکرد در کمتر از ۲۰ ثانیه است؛ بعد یک استخر ۶ سروری و نگهبان زنده اتصال را نگه می‌دارند. نسخهٔ 2.7.0 شبکهٔ تو را یاد می‌گیرد. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0"><img alt="Download v2rayV 2.7.0" src="https://img.shields.io/badge/Download-2.7.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | برنامهٔ ویندوز، لینوکس و مک (فورک v2rayN). همان مغز Auto Mode برنامهٔ v2rayV، با رابط دسکتاپ بازطراحی‌شده. نسخهٔ 7.26.0. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

</div>

---

## شروع سریع

**گوشی (اندروید 7.0 به بالا):** فایل APK برنامهٔ v2rayV را از [انتشار 2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0) دانلود و نصب کن، برنامه را باز کن و دکمهٔ پاور را بزن. خودش ساب را می‌گیرد، تست می‌کند و وصل می‌شود.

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
<sub>🕒 Last test <b>2026-12-26T17:44:27Z</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s)</sub>

| Rank | Protocol | Security | Transport | Server | Ping | Speed |
|:-:|:--|:--|:--|:-:|--:|--:|
| 🥇 1 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 206 ms | 1.5 MB/s |
| 🥈 2 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 150 ms | 2.1 MB/s |
| 🥉 3 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 131 ms | 2.1 MB/s |
| 🏅 4 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 124 ms | 3.1 MB/s |
| 🏅 5 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 135 ms | 2.7 MB/s |
| 🏅 6 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 188 ms | 1.6 MB/s |
| 🏅 7 | **VLESS** | 🔒 TLS | XHTTP | 🇩🇪 DE | 807 ms | 850 kB/s |
| 🏅 8 | **VLESS** | 🔒 TLS | XHTTP | 🇺🇸 US | 672 ms | 1.4 MB/s |
| 🏅 9 | **VLESS** | 🔒 TLS | XHTTP | 🇨🇭 CH | 758 ms | 444 kB/s |
| 🏅 10 | **VLESS** | 🔒 TLS | gRPC | 🇸🇪 SE | 658 ms | 362 kB/s |

**📋 All 10 in one box.** Press the copy icon at the top right of the box, then in your app choose **Import from clipboard**: every line becomes one server.

```text
vless://48b0e993-c3a4-4f7e-a771-36c64095fb0e@154.40.137.87:443?&security=reality&flow=xtls-rprx-vision&pbk=6f45-R8BVMbqU6BUjTTw-edUuD-Ec3IFVu9jlL-f-ng&sid=93923204863bd5bd&fp=chrome&sni=www.apple.com&type=tcp&headerType=none&path=%2F#🇺🇸
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@216.152.155.194:52014?flow=xtls-rprx-vision&fp=chrome&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&security=reality&sid=d4b7e8c1a9f2b3e5&sni=cloudflare.com#@Ariston_ch-118ms
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@173.232.182.133:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=random&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B329.7ms%20%2B%2F-1ms%5D%20vless-2182187905
vless://2785c8cb-a8c9-4233-a59f-ce43cf9b3a91@aws17-c3e7.ir-learn.com:443?path=/Cpanel/Api/Logs/key=t2pbubf3irftgbja1x7eh2o9i52nh6mi8z19uoz5p4jo5423x8550yywrdf3yove&security=tls&alpn=http/1.1&encryption=none&insecure=0&fp=chrome&type=ws&allowInsecure=0&sni=aws17-c3e7.ir-learn.com#🇺🇸
vless://61d7b154-0477-475c-9a3c-bb5947ffad55@aws26-31bb.ir-learn.com:443?alpn=http/1.1&fp=chrome&path=/Cpanel/Api/Logs/key=liodfjh5z6sct8q5vtfstmyphcbpugn4luykgiyf4c9sah378e4egolt19xu3o5g&security=tls&sni=aws26-31bb.ir-learn.com&type=ws#🇺🇸
vless://fd609c20-40c8-4ac8-a294-28f8a40bc6ad@aws16-beee.ir-learn.com:443?host=aws16-beee.ir-learn.com&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dj5y3isv065cz6h8lyfhtqk5dsfianl9dilnlatetn8bx1mre0tahl7gc6z3zszve&security=tls&sni=aws16-beee.ir-learn.com&type=ws
vless://e09c2ee4-ccec-47b9-fe5c-9d3a3de10a8a@kala.fortresshost.ir:443?type=xhttp&encryption=mlkem768x25519plus.native.0rtt.0Vh97j6xS7KWSt0KJUlPGDqvOnB6YEWo0xWQ3HQgYm4&path=%2FMeh%3Fdi%3D443&host=kala.fortresshost.ir&mode=auto&extra=%7B%22scMaxBufferedPosts%22%3A30%2C%22scMaxEachPostBytes%22%3A%221000000%22%2C%22scStreamUpServerSecs%22%3A%2220-80%22%2C%22xPaddingBytes%22%3A%22100-1000%22%2C%22scMinPostsIntervalMs%22%3A%2230%22%2C%22xmux%22%3A%7B%22maxConcurrency%22%3A%2216-32%22%2C%22hMaxRequestTimes%22%3A%22600-900%22%2C%22hMaxReusableSecs%22%3A%221800-3000%22%7D%7D&security=tls&fp=chrome&alpn=h2&sni=kala.fortresshost.ir#%F0%9F%87%A9%F0%9F%87%AA%20DE%20tls-0130
vless://b9e92e24-c983-4e6d-9b9f-f36fc8d29ee7@usir.vgs.net.tr:443?security=tls&type=xhttp&path=%2Frequestdatasources&host=usir.vgs.net.tr&packetEncoding=none&alpn=h2%2Chttp%2F1.1&sni=digikala.vgs.net.tr&fp=firefox&mode=auto&extra=%7B%22xPaddingBytes%22%3A%22100-1000%22%7D&encryption=mlkem768x25519plus.native.0rtt.LwKhz4TCnv9sz8Rwkf8MP7dn9SQVb7MYNIWF9QcCsAc#%F0%9F%87%BA%F0%9F%87%B8%20USA-Vless-%5B%40BS1388%5D%20%23183
vless://43875cea-4940-4e9c-8362-b3858171968f@ch2.skskks.top:8010?alpn=h2&encryption=none&fp=chrome&host=ch2.skskks.top&path=%2Fxh&security=tls&sni=ch2.skskks.top&type=xhttp#4Nika-fbd9ac03ae
vless://b2fe1fa4-6a79-4938-a3f4-63b54ae7f16b@138.124.86.230:48115?mode=gun&security=tls&encryption=none&insecure=0&fp=chrome&type=grpc&serviceName=138-124-86-230-sslip-io&allowInsecure=0&sni=138-124-86-230.sslip.io#🇸🇪
```
<!-- BEST:END -->

---

## کدام کلاینت؟

<div dir="rtl">

| کلاینت | پلتفرم | روش |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | برای همین لیست ساخته شده. یک‌بار دکمهٔ پاور را بزن؛ خودش import، تست و وصل می‌کند. آخرین نسخه: [2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0). |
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
