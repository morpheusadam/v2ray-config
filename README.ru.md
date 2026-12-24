<div align="center">

<img src="docs/banner.svg" alt="v2ray-config" width="100%">

# Бесплатные конфиги V2Ray: VLESS, VMess, Trojan, Shadowsocks, Hysteria2

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="⚡ Подключиться в одно касание" height="56" src="https://img.shields.io/badge/%E2%9A%A1%20Connect%20in%20one%20tap-00A868?style=for-the-badge&labelColor=1f1f22"></a>

### [⚡ Подключиться в одно касание → morpheusadam.github.io/v2ray-config](https://morpheusadam.github.io/v2ray-config/)

**Добавьте в приложение, скопируйте или сканируйте QR. Каждый конфиг проверяется на реальных сайтах каждые 3 часа.**

<p>
<a href="../../stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="../../commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=updated&color=blue"></a>
<a href="../../actions/workflows/verify.yml"><img alt="Verify" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=tested%20every%203h&logo=githubactions&logoColor=white"></a>
</p>

<sub><a href="README.md">English</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

## Семья проектов

Три проекта, которые работают вместе. GitHub проверяет конфиги и ранжирует их. Затем каждое приложение пробует верх списка на собственном соединении пользователя, запоминает, какие конфиги работают в этой сети, и продолжает ими пользоваться.

| Проект | Что делает | Получить |
|---|---|---|
| **v2ray-config** | Бесплатная проверенная лента подписок. GitHub Action каждые 3 часа открывает реальные сайты через каждый конфиг, ранжирует результат и добавляет оценку доступности из Ирана и оценку по отчётам пользователей. Без регистрации. | <a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Subscription links" src="https://img.shields.io/badge/Subscription%20links-00A868?style=for-the-badge"></a> |
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | Приложение для Android (форк v2rayNG). Гонка «сначала подключиться» стремится дать рабочее соединение меньше чем за 20 секунд, затем его поддерживают пул из 6 серверов и живой контроль. Версия 2.7.0 запоминает вашу сеть. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0"><img alt="Download v2rayV 2.7.0" src="https://img.shields.io/badge/Download-2.7.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | Приложение для Windows, Linux и macOS (форк v2rayN). Тот же мозг Auto Mode, что и в v2rayV, и переработанный интерфейс. Версия 7.26.0. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

---

## Быстрый старт

**Телефон (Android 7.0+):** скачайте APK v2rayV из [релиза 2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0), установите, откройте и нажмите кнопку питания. Приложение загрузит ленту, проверит её и подключится.

**Компьютер (Windows, Linux, macOS):** скачайте v2rayN-Pro-Max для своей системы из [релиза 7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0) и запустите. Auto Mode читает ту же ленту.

**Любой другой клиент:** вставьте одну из ссылок на подписку ниже.

## 📋 Ссылки на подписку

**✅ Проверенные (рекомендуется)**: только конфиги, открывшие реальные сайты.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**🪶 Lite**: короткий список для медленной сети.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 Цензурируемая сеть**: протоколы, которые проходят фильтрацию.

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

**raw.githubusercontent.com заблокирован?** Тот же файл через зеркало:

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

---

## 🏆 Топ-10 конфигов: скопируйте один

<!-- BEST:START -->
🕒 Tested on real sites at 2026-12-24T17:01:34Z; only fast ones (ping < 2.5 s, > 40 kB/s). Press the copy icon on a block, then import from clipboard.

#### 🥇 1 · VLESS
```text
vless://0aa4c943-cb18-4c8c-80be-34424b93ee29@47.251.163.147:443?encryption=none&flow=xtls-rprx-vision&security=reality&sni=www.microsoft.com&fp=chrome&pbk=MMrWC_Whh5pSNr4KM9D7X8FqLHsvdIt7qBk44mP2OVA&sid=d981ca1f40d41290&type=tcp&headerType=none#🇺🇸
```

#### 🥈 2 · VLESS
```text
vless://a3d18bab-1760-4002-8d81-41cb3b9fa77a@199.195.254.136:27393?&security=reality&pbk=QNCSQOamj8nmYHLUNfsQ9ZhwexU5eGUW3TiNGzCxl3w&sid=a827c5c49e9bcf48&fp=chrome&sni=www.apple.com&type=tcp&headerType=none&host=www.apple.com&path=%2F#%E7%BE%8E%E5%9B%BD_1223194987%20t.me%2Frjsxrd
```

#### 🥉 3 · VLESS
```text
vless://48b0e993-c3a4-4f7e-a771-36c64095fb0e@154.40.137.87:443?flow=xtls-rprx-vision&fp=chrome&pbk=6f45-R8BVMbqU6BUjTTw-edUuD-Ec3IFVu9jlL-f-ng&security=reality&sid=93923204863bd5bd&sni=www.apple.com&type=tcp#🇺🇸%20@CAA_V2ray%20|%20TS
```

#### 🏅 4 · VLESS
```text
vless://bd6c11e0-0233-4fb1-ba97-8d5f16d7155f@188.114.99.137:2083?security=tls&sni=site.check-looks.space&fp=safari&type=ws&path=/&host=site.check-looks.space&packetEncoding=xudp&encryption=none#%F0%9F%8C%80%20CYBERPORTAL%20%7C%20White%20Keys%20%23557%20t.me%2Frjsxrd
```

#### 🏅 5 · VLESS
```text
vless://bd6c11e0-0233-4fb1-ba97-8d5f16d7155f@188.114.97.6:2083?security=tls&type=ws&path=%2F&host=site.check-looks.space&packetEncoding=xudp&sni=site.check-looks.space&fp=chrome&encryption=none#CF%E4%B8%AD%E8%BD%AC_1223192518%20t.me%2Frjsxrd
```

#### 🏅 6 · VLESS
```text
vless://e09c2ee4-ccec-47b9-fe5c-9d3a3de10a8a@kala.fortresshost.ir:443?type=xhttp&encryption=mlkem768x25519plus.native.0rtt.0Vh97j6xS7KWSt0KJUlPGDqvOnB6YEWo0xWQ3HQgYm4&path=%2FMeh%3Fdi%3D443&host=kala.fortresshost.ir&mode=auto&extra=%7B%22scMaxBufferedPosts%22%3A30%2C%22scMaxEachPostBytes%22%3A%221000000%22%2C%22scStreamUpServerSecs%22%3A%2220-80%22%2C%22xPaddingBytes%22%3A%22100-1000%22%2C%22scMinPostsIntervalMs%22%3A%2230%22%2C%22xmux%22%3A%7B%22maxConcurrency%22%3A%2216-32%22%2C%22hMaxRequestTimes%22%3A%22600-900%22%2C%22hMaxReusableSecs%22%3A%221800-3000%22%7D%7D&security=tls&fp=chrome&alpn=h2&sni=kala.fortresshost.ir#%F0%9F%87%A9%F0%9F%87%AA%20DE%20tls-0130
```

#### 🏅 7 · VLESS
```text
vless://59ded0dc-106a-4c00-aef8-1d7a6ffb931c@23.106.155.178:802?encryption=none&security=tls&sni=mymi.zhmajcl.dpdns.org&fp=random&type=ws&host=mymi.zhmajcl.dpdns.org&path=%2F
```

#### 🏅 8 · VLESS
```text
vless://43875cea-4940-4e9c-8362-b3858171968f@143.246.202.102:8010?security=tls&sni=ch2.skskks.top&type=xhttp&host=ch2.skskks.top&path=%2Fxh&fp=firefox&alpn=h2&allowInsecure=0#🔒
```

#### 🏅 9 · VMESS
```text
vmess://eyJ2IjoiMiIsInBzIjoi8J+HuvCfh7gg0KHQqNCQIHwgW0tQXSIsImFkZCI6IjE3My4yMzIuMTgyLjcxIiwicG9ydCI6IjEyNzAiLCJpZCI6IjVjMDQwZjFkLTQ1ZGItNDNiZC04ZDQ2LWU0OTUwZTQzMzczNSIsImFpZCI6IjAiLCJzY3kiOiJhdXRvIiwibmV0IjoidGNwIiwidHlwZSI6Im5vbmUiLCJob3N0IjoieG1maGxweS5jb20iLCJ0bHMiOiJ0bHMiLCJzbmkiOiJ4bWZobHB5LmNvbSIsInBhdGgiOiIiLCJhbHBuIjoiIiwiZnAiOiIifQ==
```

#### 🏅 10 · VMESS
```text
vmess://eyJhZGQiOiI2Ny4yMjAuOTUuNDkiLCJhaWQiOiIwIiwiYWxwbiI6bnVsbCwiZnAiOm51bGwsImhvc3QiOiJ4bWZobHB5LmNvbSIsImlkIjoiNWMwNDBmMWQtNDVkYi00M2JkLThkNDYtZTQ5NTBlNDMzNzM1IiwibmFtZSI6InYyZ28gfCDwn4e68J+HuCBVUyB8IFZNRVNTIHwgMTMxMyIsIm5ldCI6InRjcCIsInBhdGgiOiIvIiwicG9ydCI6MTI3MCwicHMiOiIyNSB8IPCfh7rwn4e4IHwgNjcuMjIwLjk1LjQ5OjEyNzAgfCAzbXMgfCA3MjkuOE1icHMiLCJzY3kiOiJhdXRvIiwic25pIjoieG1maGxweS5jb20iLCJ0bHMiOiJ0bHMiLCJ0eXBlIjpudWxsLCJ2IjpudWxsfQ==
```

<!-- BEST:END -->

---

## Какой клиент?

| Клиент | Платформа | Как |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | Сделан под этот список. Одно нажатие: сам импортирует, проверяет и подключается. Последняя версия: [2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0). |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max) | Windows, Linux, macOS | Настольный собрат с тем же мозгом Auto Mode. Последняя версия: [7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0). |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | Подписки → **+** → вставить ссылку |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows, macOS, Linux | Subscriptions → Add → вставить |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups → **+** → Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | Все | New profile → From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | Все | Через любой конвертер подписок |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | Все | Нужен конвертер — здесь сырые URI, не Clash YAML |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription → вставить |


## Как это работает, простыми словами

1. **Сбор.** `harvest.py` собирает конфиги из множества открытых источников и убирает дубликаты.
2. **Проверка.** Каждые 3 часа GitHub Action поднимает для каждого кандидата настоящий туннель и открывает через него реальные сайты (YouTube, Wikipedia, BBC). Конфиги, которые их открыли, попадают в набор verified.
3. **Ранжирование.** Рабочие конфиги ранжируются. Добавляются две небольшие поправки: вероятность доступности из Ирана (конфиги за CDN и Reality с популярным SNI получают чуть больше, чистый TLS на неизвестный адрес чуть меньше) и, когда у сервера есть хотя бы 5 анонимных отчётов приложений, то, что пользователи видели на самом деле.
4. **Публикация.** Результат выходит как ссылки на подписку выше и как `app/feed.json`, который читают приложения.
5. **Выбор на устройстве.** Приложение проверяет верх списка на собственном соединении пользователя. Таймауты подстраиваются под сеть, гонка выбирает первый конфиг, который достаёт до реального интернета, наготове стоит пул из 6 разных серверов, а живой контроль переключает, когда соединение падает или скорость резко снижается. Что сработало в сети, запоминается для этой сети. Когда международный интернет отрезан, национальный режим повторяет попытки через DNS-over-HTTPS и ищет чистые адреса Cloudflare.

<details>
<summary><b>📊 Все наборы и последние результаты проверки</b></summary>





</details>

Как это работает и FAQ: **[docs/HOW-IT-WORKS.ru.md](docs/HOW-IT-WORKS.ru.md)**
