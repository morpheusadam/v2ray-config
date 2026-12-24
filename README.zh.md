<div align="center">

<img src="docs/banner.svg" alt="v2ray-config" width="100%">

# 免费 V2Ray 配置：VLESS、VMess、Trojan、Shadowsocks、Hysteria2

<a href="https://morpheusadam.github.io/v2ray-config/"><img alt="⚡ 一键连接" height="56" src="https://img.shields.io/badge/%E2%9A%A1%20Connect%20in%20one%20tap-00A868?style=for-the-badge&labelColor=1f1f22"></a>

### [⚡ 一键连接 → morpheusadam.github.io/v2ray-config](https://morpheusadam.github.io/v2ray-config/)

**一键添加到客户端、复制或扫描二维码。每个配置每 3 小时在真实网站上测试一次。**

<p>
<a href="../../stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="../../commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?style=flat-square&label=updated&color=blue"></a>
<a href="../../actions/workflows/verify.yml"><img alt="Verify" src="https://img.shields.io/github/actions/workflow/status/morpheusadam/v2ray-config/verify.yml?style=flat-square&label=tested%20every%203h&logo=githubactions&logoColor=white"></a>
</p>

<sub><a href="README.md">English</a> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

## 项目家族

三个互相配合的项目。GitHub 负责测试配置并排序。随后每个应用在用户自己的网络上试用排名靠前的配置，记住这个网络里哪些能用，并继续使用它们。

| 项目 | 作用 | 获取 |
|---|---|---|
| **v2ray-config** | 免费的已验证订阅源。GitHub Action 每 3 小时通过每个配置打开真实网站，对结果排序，并加上伊朗可达性评分和用户反馈评分。无需注册。 | <a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Subscription links" src="https://img.shields.io/badge/Subscription%20links-00A868?style=for-the-badge"></a> |
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | Android 应用（v2rayNG 的分支）。“先连上再说”的竞速机制力求在 20 秒内建立可用连接，之后由 6 台服务器的连接池和实时守护维持。2.7.0 版会学习你的网络。 | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0"><img alt="Download v2rayV 2.7.0" src="https://img.shields.io/badge/Download-2.7.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | Windows、Linux 和 macOS 应用（v2rayN 的分支）。与 v2rayV 相同的 Auto Mode 大脑，界面经过重新设计。版本 7.26.0。 | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

---

## 快速开始

**手机（Android 7.0 及以上）：**从 [2.7.0 发布页](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0)下载 v2rayV 的 APK，安装后打开，按一下电源键。它会自己加载订阅、测速并连接。

**电脑（Windows、Linux、macOS）：**从 [7.26.0 发布页](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0)下载适合你系统的 v2rayN-Pro-Max 并运行。Auto Mode 读取的是同一份订阅。

**其他客户端：**粘贴下方任一订阅链接。

## 📋 订阅链接

**✅ 已验证（推荐）**：只包含上次测试中能打开真实网站的配置。

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**🪶 精简版**：适合慢速网络的短列表。

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 受审查网络**：能穿过过滤的协议。

```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

**raw.githubusercontent.com 被墙？** 通过镜像获取同一文件：

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
```

---

## 🏆 前 10 名配置：复制一个即可连接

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

## 用哪个客户端

| 客户端 | 平台 | 怎么用 |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | 专为这份列表做的。按一次电源键，自己导入、测速并连接。最新版：[2.7.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.7.0)。 |
| [v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max) | Windows、Linux、macOS | 桌面版兄弟项目，使用同一套 Auto Mode 大脑。最新版：[7.26.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0)。 |
| [v2rayNG](https://github.com/2dust/v2rayNG) | Android | 订阅设置 → **+** → 粘贴链接 |
| [v2rayN](https://github.com/2dust/v2rayN) | Windows、macOS、Linux | Subscriptions → Add → 粘贴 |
| [NekoBox](https://github.com/MatsuriDayo/NekoBoxForAndroid) | Android | Groups → **+** → Subscription |
| [Hiddify](https://github.com/hiddify/hiddify-next) | 全平台 | New profile → From URL |
| [sing-box](https://github.com/SagerNet/sing-box) | 全平台 | 用任意订阅转换工具 |
| [Clash Meta / Mihomo](https://github.com/MetaCubeX/mihomo) | 全平台 | 需要转换器 — 这里发布的是原始 URI，不是 Clash YAML |
| [Streisand](https://apps.apple.com/app/streisand/id6450534064) · [V2Box](https://apps.apple.com/app/v2box-v2ray-client/id6446814690) | iOS | Add subscription → 粘贴 |


## 工作原理，用大白话说

1. **收集。**`harvest.py` 从许多公开来源收集配置并去重。
2. **测试。**每 3 小时，GitHub Action 为每个候选配置建立真实隧道，并通过它打开真实网站（YouTube、Wikipedia、BBC）。能打开的配置进入 verified 集合。
3. **排序。**可用的配置会被排序，并加入两项小幅调整：从伊朗访问的可能性（CDN 前置的配置和使用热门 SNI 的 Reality 配置略加分，连接未知地址的普通 TLS 略减分），以及当某个服务器至少有 5 份匿名应用报告后，用户实际看到的结果。
4. **发布。**结果以上面的订阅链接和 `app/feed.json` 发布，应用读取的就是后者。
5. **在设备上挑选。**应用在用户自己的网络上测试列表靠前的配置。超时时间随网络自动调整，竞速选出第一个能连到真实互联网的配置，6 台各不相同的服务器随时待命，实时守护在连接失败或速度骤降时切换。在某个网络上有效的配置会为该网络记住。国际网络被切断时，国家模式会通过 DNS-over-HTTPS 重试，并扫描干净的 Cloudflare 地址。

<details>
<summary><b>📊 全部订阅包和最新测试数据</b></summary>





</details>

工作原理与常见问题：**[docs/HOW-IT-WORKS.zh.md](docs/HOW-IT-WORKS.zh.md)**
