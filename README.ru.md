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
🕒 Tested on real sites at 2026-12-24T06:11:22Z. Press the copy icon on a block, then import from clipboard.

#### 🥇 1 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@172.111.38.3:52014?security=reality&flow=xtls-rprx-vision&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&type=tcp&headerType=none&path=%2F&encryption=none#%F0%9F%87%BA%F0%9F%87%B8%20USA-Vless-%5B%40BS1388%5D%20%23128
```

#### 🥈 2 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@67.220.95.205:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=firefox&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B328.2ms%20%2B%2F-2ms%5D%20vless-2180458823
```

#### 🥉 3 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@67.220.95.227:52014?flow=xtls-rprx-vision&security=reality&sni=cloudflare.com&fp=random&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5#4Mohsen-cbffb619c2
```

#### 🏅 4 · VLESS
```text
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@142.202.49.105:52014?encryption=none&flow=xtls-rprx-vision&fp=&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&security=reality&sid=d4b7e8c1a9f2b3e5&sni=cloudflare.com&type=tcp#4Sarina-890db69c5d
```

#### 🏅 5 · VLESS
```text
vless://cdb5ab76-8610-45d9-b22d-dbb351e2b135@5.161.29.23:443?security=reality&pbk=IYPQm99cxRVVB_mrSBDHwfcuuCLBN0VtBmVf7Ad8Gjk&sid=f79125b987dc2e81&fp=firefox&sni=www.python.org&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B317.1ms%20%2B%2F-0ms%5D%20vless-2170759748
```

#### 🏅 6 · VLESS
```text
vless://d2147855-9cea-445e-9e04-16e29f5cdbdb@5.161.16.83:443?security=reality&pbk=LnZaCOjY8aYSxSHKUiXzZ7gOZPbl4QqDFsJ9KELcQC4&sid=bec997b2f7&fp=chrome&sni=www.oracle.com&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B342.3ms%20%2B%2F-1ms%5D%20vless-2170079036
```

#### 🏅 7 · WIREGUARD
```text
wireguard://kHeYJ5CakzTU3F%2FhfcOcC6l5zw1ZRNl2WCzo0fZr5ng%3D@8.34.70.230:864?address=172.16.0.2/32,2606:4700:110:87dc:43e1:d06a:5b6c:a601/128&reserved=96,30,41&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-22
```

#### 🏅 8 · WIREGUARD
```text
wireguard://oANVI6A%2FmuwLMA0LNDm+GYD%2FdT8f8X3+lVVG6aamRF4=@8.6.112.80:1014?address=172.16.0.2%2F32%2C2606%3A4700%3A110%3A899f%3A1e79%3Ac497%3A52d5%3A2192%2F128&dns=1.1.1.1%2C1.0.0.1%2C8.8.8.8%2C8.8.4.4%2C2606%3A4700%3A4700%3A%3A1111&mtu=1280&publickey=bmXOC%2BF1FxEMF9dyiK2H5%2F1SUtzH0JuVo51h2wPfgyo%3D&reserved=244%2C155%2C131#Rose%20%7C%20WIREGUARD%20%7C%2010863
```

#### 🏅 9 · WIREGUARD
```text
wireguard://%2BNRk3W2ROPo7bcYWVyrlOUfs0OCshw9pco9gyyNBNGg%3D@188.114.97.220:880?address=172.16.0.2/32,2606:4700:110:845a:b189:5a19:9caf:ba57/128&reserved=245,134,47&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-39
```

#### 🏅 10 · WIREGUARD
```text
wireguard://%2BHV83BM2P8siuUsJUUcPeEIlg36dGqYiZ1zefPoJcFk%3D@188.114.96.60:939?address=172.16.0.2/32,2606:4700:110:8a91:ca66:c74:41cb:e5f5/128&reserved=11,161,200&publickey=bmXOC%2BF1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=&dns=1.1.1.1,1.0.0.1,8.8.8.8,8.8.4.4,2606:4700:4700::1111&mtu=1280#NiREvil-47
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
