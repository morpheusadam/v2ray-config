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
| **[v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV)** | Android 应用（v2rayNG 的分支）。“先连上再说”的竞速机制力求在 20 秒内建立可用连接，之后由 6 台服务器的连接池和实时守护维持。2.8.0 版会学习你的网络。 | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0"><img alt="Download v2rayV 2.8.0" src="https://img.shields.io/badge/Download-2.8.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | Windows、Linux 和 macOS 应用（v2rayN 的分支）。与 v2rayV 相同的 Auto Mode 大脑，界面经过重新设计。版本 7.26.0。 | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

---

## 快速开始

**手机（Android 7.0 及以上）：**从 [2.8.0 发布页](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0)下载 v2rayV 的 APK，安装后打开，按一下电源键。它会自己加载订阅、测速并连接。

**电脑（Windows、Linux、macOS）：**从 [7.26.0 发布页](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0)下载适合你系统的 v2rayN-Pro-Max 并运行。Auto Mode 读取的是同一份订阅。

**其他客户端：**粘贴下方任一订阅链接。

## 📡 订阅链接

把**一个**链接粘贴到客户端的订阅设置里。列表每 3 小时自动更新，添加一次即可。

| | 订阅 | 适合 | 镜像 |
|:-:|:--|:--|:-:|
| ✅ | **[已验证](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt)** <sub>推荐</sub> | 所有人。只包含上次测试中能打开真实网站的配置 | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt) |
| ⚡ | **[前 30 名](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt)** | 最快的 30 个，排序与应用相同 | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt) |
| 🪶 | **[精简版](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt)** | 慢速网络或低配手机 | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt) |
| 🇮🇷 | **[受审查网络](https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt)** | 能穿过过滤的协议 | [jsDelivr](https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt) |

**一键复制**（每个框右侧的复制图标）：

**✅ 已验证** <sub>推荐</sub>
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified.txt
```

**⚡ 前 30 名**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/top.txt
```

**🪶 精简版**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-lite.txt
```

**🇮🇷 受审查网络**
```text
https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/verified-iran.txt
```

<details>
<summary>🌍 <b>raw.githubusercontent.com 被封？</b> 通过 jsDelivr 镜像的同样四个链接</summary>

```text
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/top.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-lite.txt
https://cdn.jsdelivr.net/gh/morpheusadam/v2ray-config@main/subs/bundles/verified-iran.txt
```

</details>

更多订阅（按协议、Reality、TLS、全部 7 万+）在下方 **📊 All bundles** 中。

---

## 🏆 前 10 名配置：一次复制全部

<!-- BEST:START -->
<sub>🕒 Last test <b>2026-12-31T13:04:23Z</b> · only fast servers (ping &lt; 2.5 s, &gt; 40 kB/s) · 🇮🇷 8 also opened from inside Iran</sub>

| Rank | Protocol | Security | Transport | Server | Ping | Speed | Iran |
|:-:|:--|:--|:--|:-:|--:|--:|:-:|
| 🥇 1 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 221 ms | 1.8 MB/s | ✅ |
| 🥈 2 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 269 ms | 820 kB/s | ✅ |
| 🥉 3 | **VLESS** | 🔒 TLS | WebSocket | 🇺🇸 US | 203 ms | 1.4 MB/s | ✅ |
| 🏅 4 | **VLESS** | 🛡️ Reality | TCP | 🇷🇴 RO | 772 ms | 360 kB/s | ✅ |
| 🏅 5 | **VMess** | 🔒 TLS | TCP | 🇺🇸 US | 261 ms | 484 kB/s | ✅ |
| 🏅 6 | **Shadowsocks** | — | TCP | 🇺🇸 US | 138 ms | 1.8 MB/s | ✅ |
| 🏅 7 | **Shadowsocks** | — | TCP | 🇺🇸 US | 123 ms | 1.7 MB/s | ✅ |
| 🏅 8 | **Shadowsocks** | — | TCP | 🇺🇸 US | 112 ms | 1.8 MB/s | ✅ |
| 🏅 9 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 140 ms | 1.7 MB/s | · |
| 🏅 10 | **VLESS** | 🛡️ Reality | TCP | 🇺🇸 US | 176 ms | 1.7 MB/s | · |

**📋 All 10 in one box.** Press the copy icon at the top right of the box, then in your app choose **Import from clipboard**: every line becomes one server.

```text
vless://61d7b154-0477-475c-9a3c-bb5947ffad55@aws26-31bb.ir-learn.com:443?alpn=http/1.1&fp=chrome&host=aws26-31bb.ir-learn.com&packetEncoding=xudp&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dliodfjh5z6sct8q5vtfstmyphcbpugn4luykgiyf4c9sah378e4egolt19xu3o5g&security=tls&sni=aws26-31bb.ir-learn.com&type=ws#%F0%9F%87%BA%F0%9F%87%B8%20United%20States%20%C2%B7%20Ashburn%20%C2%B7%20aad53564
vless://a3a26b69-84b3-4355-af99-64962794f5e3@aws25-1c33.ir-learn.com:443?security=tls&type=ws&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dk8cw23t17jcly5pszjw7f1uf073k8cvpihnbfbxftsvaludehjobffxeuqnebd9s&packetEncoding=xudp&alpn=http%2F1.1&sni=aws25-1c33.ir-learn.com&fp=chrome&encryption=none#%F0%9F%87%BA%F0%9F%87%B8US_2039
vless://61d7b154-0477-475c-9a3c-bb5947ffad55@100.62.176.71:443?encryption=none&security=tls&sni=aws26-31bb.ir-learn.com&fp=chrome&alpn=http%2F1.1&type=ws&path=%2FCpanel%2FApi%2FLogs%2Fkey%3Dliodfjh5z6sct8q5vtfstmyphcbpugn4luykgiyf4c9sah378e4egolt19xu3o5g#%5Bsource-claimed%5D%20%5Bsocket%3Apassed%5D%20%5B%F0%9F%87%BA%F0%9F%87%B8%20US%5D%20VLESS-ws%20%7C%20src%3A0xradikal-all%20%7C%202ms
vless://06285b43-b428-4512-9e49-715154406d4a@194.242.46.101:443?flow=xtls-rprx-vision&fp=firefox&pbk=O9yxLy77NJhH6PTE3WpGepSfyHFrZ2lodsQ4hgJ6mWE&security=reality&sid=15a718e184b318cd&sni=buchacloud.msemse.ru#@Ariston_ch-547ms
vmess://eyJ2IjogIjIiLCAiYWlkIjogIjAiLCAic2N5IjogImF1dG8iLCAibmV0IjogInRjcCIsICJ0eXBlIjogIiIsICJ0bHMiOiAidGxzIiwgInNuaSI6ICJ4bWZobHB5LmNvbSIsICJwcyI6ICJbc291cmNlLWNsYWltZWRdIFtzb2NrZXQ6cGFzc2VkXSBb8J+HuvCfh7ggVVNdIFZNZXNzLXRjcCB8IHNyYzoweHJhZGlrYWwtYWxsIHwgNTNtcyIsICJhZGQiOiAiNjYuMTg1LjMwLjE4NiIsICJwb3J0IjogMTI3MCwgImlkIjogIjVjMDQwZjFkLTQ1ZGItNDNiZC04ZDQ2LWU0OTUwZTQzMzczNSJ9
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0@79.110.53.234:19999#%F0%9F%87%BA%F0%9F%87%B8%20%5B320.2ms%20%2B%2F-28ms%5D%20shadowsocks-2179486735
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0@82.102.31.194:19999#%F0%9F%87%BA%F0%9F%87%B8%20%5B294.5ms%20%2B%2F-4ms%5D%204Mohsen-5716cb1d54
ss://YWVzLTI1Ni1nY206WlJwZ2FCZUd4dEVOSVhndmhwa1pCS3o5R25XUlMyZFljeDlPK2EyaXdOND0@38.128.66.98:19999#🇺🇸%20@CAA_V2ray%20|%20TS
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@173.232.182.124:52014?security=reality&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&sid=d4b7e8c1a9f2b3e5&fp=chrome&sni=cloudflare.com&flow=xtls-rprx-vision&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20%5B338.3ms%20%2B%2F-1ms%5D%20vless-2198262152
vless://652c1a22-1b2a-42f0-8b01-16de5ca99da3@67.220.73.147:52014?flow=xtls-rprx-vision&fp=random&pbk=JUkCK2CiHZ92Em3r49FEwQ8HXflDOnPXYWnrSmDG22s&security=reality&sid=d4b7e8c1a9f2b3e5&sni=cloudflare.com&type=tcp#%F0%9F%87%BA%F0%9F%87%B8%20USA-Vless-%5B%40BS1388%5D%20%231
```
<!-- BEST:END -->

---

## 用哪个客户端

| 客户端 | 平台 | 怎么用 |
|---|---|---|
| [v2rayV](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayV) | Android | 专为这份列表做的。按一次电源键，自己导入、测速并连接。最新版：[2.8.0](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0)。 |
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
