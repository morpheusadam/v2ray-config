# v2rayV — the Android V2Ray client that keeps working on Iran's National Internet

v2rayV is a free, open-source V2Ray / Xray VPN client for Android, for people who use public
subscription links and would rather have the client find a working server than tap through a
list of dead ones. It speaks VLESS, Reality, VMess, Trojan, Shadowsocks, Hysteria2 and TUIC.

<div align="center">

<img src="docs/cover.png" alt="v2rayV: works on Iran's National Internet. Woman, Life, Freedom." width="100%">

<img src="design/logo/png/mark/logo-mark-256.png" alt="v2rayV logo" width="110">

<h3>The first AI-based VPN</h3>

<p><b>Every other client hands you three hundred servers and wishes you luck.<br>
This one measures your line, tests servers against it, and connects on the first one that is
actually fast enough for you.</b></p>

<p>
<img alt="Platform" src="https://img.shields.io/badge/Android%207.0%2B-1f1f22?style=for-the-badge&labelColor=3DDC84&label=platform&logo=android&logoColor=white">
<img alt="Based on v2rayN" src="https://img.shields.io/badge/2dust%2Fv2rayNG-1f1f22?style=for-the-badge&labelColor=F15A2B&label=fork%20of">
<img alt="Cores" src="https://img.shields.io/badge/Xray%20%7C%20v2fly-1f1f22?style=for-the-badge&labelColor=6C4EF5&label=cores">
<img alt="Licence" src="https://img.shields.io/badge/GPL--3.0-1f1f22?style=for-the-badge&labelColor=2E9E6B&label=licence">
</p>

<p>
<a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0"><img alt="Releases" src="https://img.shields.io/badge/Download-2.8.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a>
<a href="#building-from-source"><img alt="Build from source" src="https://img.shields.io/badge/Build%20from%20source-1f1f22?style=for-the-badge&logo=gradle&logoColor=white"></a>
<a href="https://github.com/morpheusadam/v2ray-config"><img alt="The lists it ships with" src="https://img.shields.io/badge/Subscription%20lists-00A868?style=for-the-badge"></a>
</p>

<p>
<a href="https://github.com/morpheusadam/v2ray-config/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/morpheusadam/v2ray-config?style=flat-square&color=yellow"></a>
<a href="https://github.com/morpheusadam/v2ray-config/commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/morpheusadam/v2ray-config?path=apps%2Fv2rayV&style=flat-square&color=blue"></a>
<a href="https://kotlinlang.org"><img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4.0-7f52ff?style=flat-square&logo=kotlin&logoColor=white"></a>
<a href="https://github.com/morpheusadam/v2ray-config"><img alt="Bundled sources" src="https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fmorpheusadam%2Fv2ray-config%2Fmain%2Fsubs%2Fbadge.json&style=flat-square&label=bundled%20sources&color=00c853"></a>
</p>

<br>

<img src="docs/screenshots/01-dashboard.png" alt="v2rayV dashboard on Android: connected through an automatically chosen server, live download and upload, your line versus through-VPN throughput" width="29%">
&nbsp;&nbsp;
<img src="docs/screenshots/02-drawer.png" alt="v2rayV navigation drawer: Auto Mode, Subscriptions, Routing Settings, Asset files" width="29%">
&nbsp;&nbsp;
<img src="docs/screenshots/03-automode-settings.png" alt="Auto Mode settings: subscription sources, how many servers to keep, protocol and country filters" width="29%">

<sub>Connected on a server it found by itself · the drawer · Auto Mode settings</sub>

<br><br>

<sub><b>English</b> · <a href="README.fa.md">فارسی</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a></sub>

</div>

---

## The family

Three projects that work together. GitHub tests the configs and ranks them. Each app then tries the top of that ranking on its own connection, learns which configs work on that network, and keeps using those.

| Project | What it does | Get it |
|---|---|---|
| **[v2ray-config](https://github.com/morpheusadam/v2ray-config)** | Free subscription feed. A GitHub Action opens real sites through every config every 3 hours, ranks the results and adds an Iran-reachability score and a crowd score. No signup. | <a href="https://morpheusadam.github.io/v2ray-config/"><img alt="Subscription links" src="https://img.shields.io/badge/Subscription%20links-00A868?style=for-the-badge"></a> |
| **v2rayV** | Android app (fork of v2rayNG). A connect-first race aims for a working connection in under 20 seconds, then a pool of 6 servers and a live guard keep it up. Version 2.7.0 learns your network. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0"><img alt="Download v2rayV 2.7.0" src="https://img.shields.io/badge/Download-2.8.0-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a> |
| **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** | Windows, Linux and macOS app (fork of v2rayN). The same Auto Mode brain as v2rayV, with a redesigned desktop interface. Version 7.26.0. | <a href="https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayN-Pro-Max-7.26.0"><img alt="Download v2rayN-Pro-Max 7.26.0" src="https://img.shields.io/badge/Download-7.26.0-F15A2B?style=for-the-badge&logo=windows&logoColor=white"></a> |

---

## What is new in 2.8.0

- **The last server is tested again before you connect.** Pressing power no longer jumps back onto yesterday's server blindly. It is checked against real sites and for speed first; if it fails, your other known-good servers are tried, and then a new search starts.
- **A clock that counts up.** It starts at 0:00 the moment you press power, under the button, and runs until a server is found. The old countdown was a guess and is gone.
- **A calmer home screen.** One large button, your status, and only what you need while connected. Measured speeds, Auto Mode settings and the server pool are folded under "More details".
- **APKs for older phones and x86 connect again.** The `armeabi-v7a`, `x86` and `x86_64` files of 2.7.0 lacked the tunnel library and closed while connecting.
- **English only.** The whole app is in English, whatever language the phone is set to.

## What is new in 2.7.0

- **An on-device brain.** Timeouts scale with the network (0.6x to 1.5x), switch thresholds adapt per network, the fragment tuner remembers its rescue result for 24 hours per network, and the top 2 pool servers are pre-warmed.
- **Connect-first race.** It aims for a working connection in under 20 seconds, checked against the real internet.
- **A pool of 6 varied servers** (adjustable from 3 to 10), mixing a Reality or CDN server with a plain TCP one, and a **live guard** that switches when a connection fails or its speed drops sharply.
- **National-internet mode.** DNS-over-HTTPS retry and a clean Cloudflare IP scanner (6 second limit, cached for 6 hours).
- **Bypass preset** for 25 Iranian bank, payment and telecom apps. It is off by default.
- Also: a live card, a widget and an update card, optional weekly sharing of anonymous host:port ok/fail counts, a battery-optimization prompt, Xray core 26.12.22 and 558 unit tests.

---

> [!NOTE]
> **Early days.** Auto Mode is verified end to end on a real device. Signed APKs are on the
> [Releases](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0) page. The censored-network fallback (an optional mirror →
> discovered proxies) compiles and is unit-tested, but has not been exercised on a network
> that actually blocks GitHub.

## The main goal: keep working on Iran's National Internet

When Iran switches to the National Internet (whitelists, blocked UDP, or a full shutdown),
most clients stop at "connecting…". v2rayV is built for that day. Turn on **National internet**
on the home screen and it climbs a ladder, from what is most likely to pass to what always passes:

**archive (configs that worked on this network before) → golden basket → Starlink →
CDN with a whitelisted SNI → normal configs → DNS tunnel (dnstt, then XDNS).**

- **dnstt is bundled** as a standalone binary inside the APK, so the last rung needs no extra app.
  In a total shutdown only DNS tunnels get through, and that is where it switches.
- **Real-internet gate**: a config only counts as connected after real traffic passes, not after a handshake.
- **Health check on every connect**: speed and ping are compared with what this config gave on this
  network before. A small drop is noted; a big drop switches to the next config by itself.
- **Golden basket**: configs that passed the stability tests are kept and tried first.
- **Hot standby and one switch owner**: a pre-checked next config waits, and switching while
  connected restarts only the core, so the VPN stays up.
- **Dead configs go to the trash** and are never rescanned; **duplicates are removed everywhere**.

**Testing, honestly:** every rung was checked in an isolated lab that simulates four networks
(open, filtered, whitelist only, total shutdown). In the total-shutdown profile only the DNS
tunnels passed, as designed. Field testing on real Iranian networks is still in progress, so no
result on them is claimed yet.

## Freedom

This project exists for people whose connection to the world is cut. We stand with the Iranian people's movement for freedom: "Woman, Life, Freedom" (Zan, Zendegi, Azadi), and the nationwide protests that began on 28 December 2025.

| | |
|---|---|
| ![Protest in Kurdistan, Iran](docs/freedom/rally-kurdistan-from-behind.jpg) | ![Women Life Freedom rally, Leeds](docs/freedom/rally-leeds-diaspora.jpg) |
| A woman raises her arms above a crowd, seen from behind. Photo: Niikaaaaaa, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), [source](https://commons.wikimedia.org/wiki/File:Zan,_Zendegi,_Azadi.jpg) | Solidarity rally, Briggate, Leeds (5 May 2024). Photo: Mtaylor848, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), [source](https://commons.wikimedia.org/wiki/File:Women_Life_Freedom_protest,_Briggate,_Leeds_(5th_May_2024).jpg) |
| ![Femme, Vie, Liberte](docs/freedom/slogan-femme-vie-liberte.jpg) | ![Jin Jiyan Azadi mural, Vienna](docs/freedom/mural-jin-jiyan-azadi.jpg) |
| The slogan pasted on a wall in Dijon. Photo: DarkVador79-UA, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), [source](https://commons.wikimedia.org/wiki/File:Femme,_Vie,_Libert%C3%A9.jpg) | "Jin Jiyan Azadi" mural by Btoy, Vienna. Photo: Herzi Pinki, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), [source](https://commons.wikimedia.org/wiki/File:Jin_Jiyan_Azadi_by_Btoy,_Schwendergasse,_Vienna.jpg) |

Images are from Wikimedia Commons and keep their own licences (CC BY-SA 4.0); the images are not covered by the GPL.

## Contents

[National Internet](#the-main-goal-keep-working-on-irans-national-internet) · [Freedom](#freedom) · [Why](#why-this-exists) · [Auto Mode](#auto-mode) · [Iran mode](#iran-mode) · [What makes it work](#the-decisions-that-carry-the-whole-thing) ·
[When the internet is blocked](#reaching-the-internet-when-the-internet-is-blocked) ·
[A run, end to end](#a-run-end-to-end) · [Dashboard](#the-dashboard) ·
[In the background](#what-it-does-while-you-are-not-looking) ·
[What it does not send](#what-it-does-not-send) ·
[Install](#install) · [Build](#building-from-source) · [Layout](#project-layout) ·
[Roadmap](#roadmap) · [Credits](#credits-and-licence)

---

## Why this exists

A subscription link gives you a few hundred servers. Most are dead. Some are alive but
slower than your own connection. The client shows you all of them in a list sorted by
nothing in particular, and leaves you tapping through them one at a time, watching each fail.

v2rayV does that work itself. It imports every source you have, throws out what cannot carry
traffic, measures what survives **against your own connection speed**, and connects on the
first server that clears the bar. Then it keeps going in the background, so the next press
is instant.

Observed on a real device: **76 links merged → 609 candidates imported → 39 tunnelled → 4
kept**, line measured at 3.89 MB/s, first accepted server delivering 3.0 MB/s.

---

## Auto Mode

One button. It fetches your subscription sources, imports what it finds, filters, measures,
and keeps the winners as ready-to-use servers.

You do not pick a server. You do not run a ping test and guess what the numbers mean. You
press power.

---

## Iran mode

**Auto Mode → Iran (IR)** turns the whole thing around: instead of getting you out of Iran,
it connects you *into* it. For Iranians living abroad, whose bank, insurer, tax office and
domestic app store all look at where the request came from and refuse a foreign address.

It is one setting reachable from two places — the switch at the top of the Auto Mode screen,
and the **IR** chip in the country list, which is where people look for it. Picking IR there
turns the mode on rather than adding a filter value, because the two cannot mean the same
thing: an ordinary country filter prefers what you asked for and then fills the remaining
slots with the fastest servers found anywhere, and that fallback is exactly what has to not
happen here.

Same pipeline, same measurements, four deliberate differences:

| In Iran mode | Why |
|---|---|
| **Only servers measured coming out inside Iran are kept.** No topping up the list with the fastest found anywhere. | That fallback is what a country filter does, and here it produces a connection that looks like it worked and still cannot reach the bank. If nothing Iranian is found, the run says so. |
| **Country is ranked above protocol**, the reverse of the usual order. | A REALITY server in Frankfurt cannot do the job at any speed. A slow Iranian one can. |
| **Unsafe configs are refused outright**, not ranked low: no SOCKS or HTTP, nothing carrying traffic unencrypted, nothing with certificate checking switched off. | This traffic is somebody's bank, and it is being carried by a machine inside the network they are reaching through. |
| **Iranian sites stop bypassing the tunnel.** The Iran routing preset sends `geoip:ir` and `geosite:category-ir` straight out of the phone; those entries are dropped while an Iranian server is carrying the connection. | Without this the bank would still see the foreign address and nothing would look broken. Your saved ruleset is not touched — switching the mode off restores it. |

Expect it to be slower than a normal connection: Iran's link to the outside world is the
limit, not the server. The acceptance bar drops accordingly, from 70% of your line to 10%.

### How "Iranian" is decided

A measured exit country decides what is kept. When the tunnel's exit lookup answers, that
answer is final in both directions — a server proven to come out in Germany is dropped
however fast it was.

When the lookup returns nothing, and it often does, the address decides. Only the address:
matched against Iran's IPv4 allocations as the regional registry publishes them, regenerated
from RIPE rather than typed by hand. A hostname ending in `.ir` does **not** count. Measured
across this project's own default bundle of 2000 configs, 48 carry a `.ir` name and only 8
of them resolve into Iranian address space — the rest are Cloudflare and Fastly fronts,
which is the whole technique those lists are built on. A name that is right one time in six
earns a place in the test queue and nothing more.

The table this replaced was written by hand and rounded outward, and every rounding went the
same way: it claimed a `/12` where the registry says `/14`, swallowed DigitalOcean's
`46.101.0.0/16` and a German host's `91.98.0.0/16`, and had no entry at all for
`185.143.232.0/22` — which is where most of the genuinely Iranian servers in the bundle
actually live. It invented address space and missed real space at the same time, and neither
failure announces itself.

### How much there is to find

Honest numbers, measured against the default bundle rather than estimated: of 2000 configs,
**27 hosts** land in Iranian address space, **33 configs** point at them, and **12** also
pass the security bar above. That is a thin pool, and it is the real reason to point this
mode at a server of your own — add it under **Auto Mode → Edit links**, or as an ordinary
profile. Public subscription lists are built to get people *out* of Iran, so exits *inside*
it are incidental.

---

## The decisions that carry the whole thing

Most of these were arrived at by measuring, and several of them contradict what everyone
else does.

| Decision | Why |
|---|---|
| **Acceptance is relative, not absolute.** A server is good enough when it delivers ≥ 70% of what your bare connection delivers. | A fixed MB/s target fails everyone on a slow line and under-serves everyone on a fast one. |
| **Your line and each server are measured by the same probe**, deliberately single-stream. | The two numbers get divided by one another, so they must be the same measurement. Measure the line the textbook way with 4–8 parallel streams and nothing ever clears 70%. |
| **TCP reachability drops hosts; it never ranks them.** | Measured on a real pool: ranking by lowest tcping passed **2.1%**, against **7.5%** for a random draw. The fastest-answering hosts are CDN edges sitting in front of dead proxies. |
| **Candidates are ordered by protocol and country read off the config, not by measurement.** Randomness is kept *within* each tier. | Ordering is free; measuring is not. Randomness inside a tier makes a run explore instead of re-confirming yesterday. |
| **Protocol order:** VLESS+REALITY / XTLS-Vision → Hysteria2 / TUIC → the rest → WireGuard last. | Follows 2026 reporting on Iranian DPI. WireGuard is reliably detected. |
| **Country order:** DE → NL → FR → TR. | Turkey has the lowest ping of the four and the least capacity, so it sorts behind the Europeans. |
| **Speed tests run strictly one at a time.** | Two downloads racing over one radio measure the radio, not the servers. |
| **A server that wins again keeps its existing entry.** | The one you selected — and the one the tunnel is running on — is not deleted out from under you. |
| **Bare subscription URLs inside a fetched body are stripped before import.** | A source that is really a list of *other* subscriptions cannot silently add itself to your source list. |
| **The reserve does not wrap.** | Working through all ten and still being unhappy is evidence the batch is bad. Handing back the first one again would hide that. |
| **Source health is [Thompson sampling](https://en.wikipedia.org/wiki/Thompson_sampling) over Beta evidence.** | Sources that keep producing good servers get tried more often, without ever starving a new one. |

Per-source statistics, filters and the source list live under **Auto Mode → Sources**.

---

## Reaching the internet when the internet is blocked

Fetching a subscription is itself censored. On a network that blocks
`raw.githubusercontent.com`, a client that cannot download its list produces nothing at all
— which is most clients, on the exact networks where it matters most.

`ProxiedFetch` walks a ladder and reports which rung worked:

```mermaid
flowchart LR
    A["direct<br/>raw.githubusercontent.com"] -->|blocked| B["one mirror<br/>only if you turned it on"]
    B -->|blocked or off| C["a discovered proxy<br/>from the bundled list"]
    C -->|nothing works| D["snapshot inside the APK<br/>always available"]
    A -->|works| E["configs"]
    B --> E
    C --> E
    D --> E
```

The last rung ships inside the APK, so a **first run on an already-blocked network** still
has something to work with. That is the circular-bootstrap problem: the proxy list you need
in order to reach GitHub lives on GitHub.

### Mirrors are off until you switch them on

The second rung is the only one that talks to somebody new, and it is disabled by default.

Asking GitHub for a subscription list tells GitHub that an address wanted one. Asking a
mirror tells whoever runs that mirror the same thing — and the mirrors are third parties you
never chose. Where this app is most useful, *who requested a subscription list, and from
where* is not a harmless fact, and it is not ours to disclose on your behalf just because it
makes a fetch more likely to succeed.

So the fallback exists, works, and stays off. Turn it on under **Auto Mode → Settings →
Mirrors**, and pick one. Only the mirror you picked is ever contacted — never the whole list,
because trying each in turn would tell every operator on it what you asked for in order to
save a single failed fetch. Each is named by **who runs it**, not by its hostname, since that
is the actual question being answered.

| Mirror | Run by | Survives |
|---|---|---|
| v2rayV mirror | this project | GitHub being blocked **and** GitHub being down |
| jsDelivr | a public CDN | GitHub being blocked |
| raw.githack | a public CDN | GitHub being blocked |

The difference in the last column is the reason the first one exists. The public CDNs read
from GitHub on demand, so they are three front doors to one room: they cover a network that
blocks `raw.githubusercontent.com`, and nothing else. The first-party mirror
([`cdn/`](cdn/)) serves plain static files that cron refreshes every half hour, so the copy
is already warm during exactly the conditions that make fetching it on demand fail. Nothing
answers a request there through PHP — on shared hosting that is the difference between the
plan's process limits sitting between a user and their list, and not.

It is served from `cdn.bineret.com`, under a `v2ray/` namespace because the same CDN carries
other projects. `https://bineret.com/cdn/v2ray/` reaches the same directory and needs no DNS
record of its own, which is the fallback worth knowing about: the previous mirror pointed at
a subdomain whose record had never been created, so the one mirror a user could select had
never answered on any install for as long as it was offered. Everything in that setup looked
right, because the missing piece lived with the DNS provider rather than with the host. The
current host was checked by fetching the files, not by reading settings back.

`https://cdn.bineret.com/status.json` reports every mirrored file's size, digest and when it
last actually changed, so "is the mirror stale" is a GET rather than an SSH session — asked,
as a rule, at the moment nobody wants to need a shell.

Its lists come from **[v2ray-config](https://github.com/morpheusadam/v2ray-config)**, a
companion repository that rebuilds itself daily — every subscription proved to carry configs,
every proxy proved to open a real TLS tunnel to GitHub before it is published.

---

## A run, end to end

```
   power press ──► fetch ──► import ──► filter ──► rank ──► tcping ──► speed test
                   (route     (strip     (dedupe,  (protocol  (drop      (one at a
                    ladder,    nested     region)   country)   the dead)   time)
                    raced)     subs)                    │                    │
                                                        │                    ▼
                              ┌──────────────────┐      │   connect on the first ≥ threshold
                              │  baseline probe  │ ◄────┘                    │
                              │ your line, single │  runs under tcping,      │
                              │ stream, ~6s       │  which moves no bytes    │
                              └────────┬─────────┘                           │
                                       │                                     │
                        threshold = line × 0.70 ──────────────────────────►  │
                                                                             │
                                               keep going in the background  │
                                                                             ▼
                                        reserve of 10 ──► next press is instant
```

The line is measured *during* the liveness stage rather than before everything, because
nothing needs it until the speed test and the probe is a full-throttle download — sharing the
radio with the source fetches would measure the line as slower than it is and quietly lower
the bar every server is then judged against. A cached measurement (six hours, per network)
skips it entirely.

While it runs you get a clock counting up from 0:00 and the name of the current step rather
than a spinner, so a slow step is visible as a slow step instead of as a hang. Each run ends by naming where its own
wall clock went — `line 8.1s · fetch 7.6s · probe 19.8s · …` — which is also how you find out
which rung of the route ladder worked on a network that blocks the first one.

---

## The dashboard

It opens on one large power button, not a server list. The clock sits right under it: how
long the search has been going, then how long you have been connected. While connected you
also see the exit country and IP, live throughput and connection health. The server list is
one swipe away, or the button at the top.

Measured speeds, Auto Mode settings, golden servers and the live pool are folded under "More
details". The screen is always dark and works right to left.

A remote **notice slot** can carry an announcement or an in-app update prompt. Its normal
state is drawing nothing at all: no file, no network, malformed JSON, wrong version and
dismissed all end the same way — an empty slot.

---

## What it does while you are not looking

| | |
|---|---|
| **Connects on the first thing that works, then upgrades** | Measuring honestly takes about eighty seconds, and a user who just pressed a button should not spend them offline. The first server proved to carry a real request connects immediately; the run continues and replaces it once something has been measured. The provisional pick is itself in the speed test, so the usual outcome is that it wins its own slot and nothing moves. |
| **Tests the last server again** | A server that worked yesterday may be blocked or slow today. Pressing power sends it through the same connectivity and speed gate as a new one, with a 4 second head start; the other known-good servers follow, and a full search only starts when none of them pass. |
| **Notices when the line underneath moves** | Wi-Fi to mobile data, or a new address from the same carrier. It rebuilds the core and then asks the tunnel for a real request, because a core that reports itself running is not the same claim as a connection that works. |
| **Says when the clock is the problem** | VMess and VLESS authenticate with a timestamp, so a drifted clock fails against every server and looks exactly like several hundred dead ones. The skew is read from the `Date` header of requests already being made. |
| **Keeps a reserve** | Ten tested servers, refreshed on a schedule and never while the tunnel is up. |

---

## What it does not send

No analytics, no telemetry, no crash reporting, no advertising identifier, no account. There
is no server belonging to this app that collects anything.

**About → What this app sends** lists every host it contacts, why, and when, built from the
constants that govern the behaviour so the page cannot drift from the code. All of it is
checkable in a packet capture.

Android's auto-backup is off, which upstream leaves on. It copies an app's private storage
into the user's Google account, and for this app that storage is the subscription URLs and
the entire server list.

---

## Install

Signed APKs are on the [Releases](https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0) page — one per ABI, plus a `universal`
build if you are unsure which your phone is. Most phones since about 2018 want `arm64-v8a`.
Each APK ships with a detached GPG signature and the public key, so a download that came via
a mirror or a chat app can be checked before it is installed.

Building from source works too, and is covered [below](#building-from-source).

**It installs alongside v2rayNG.** `applicationId` is `com.v2rayv.app`, so it gets its own
data, its own launcher icon and its own notification mark, and does not disturb an existing
v2rayNG install. The Kotlin namespace stays `com.v2ray.ang` because `hev-socks5-tunnel`
registers its JNI methods against that package name.

Android 7.0 (API 24) or newer.

---

## Building from source

Requires **JDK 21**, **Android SDK platform 37** with **build-tools 37.0.0**, and **NDK 29**.

```bash
git clone --recurse-submodules https://github.com/morpheusadam/v2ray-config.git
cd v2ray-config/apps/v2rayV/V2rayNG

./gradlew assemblePlaystoreDebug -PABI_FILTERS=arm64-v8a
./gradlew testPlaystoreDebugUnitTest --tests "com.v2ray.ang.automode.*"
```

Two things are not in the repository and must be fetched first:

1. **`libv2ray.aar`** — 56 MB, from the
   [AndroidLibXrayLite releases](https://github.com/2dust/AndroidLibXrayLite/releases) whose
   tag matches the pinned submodule. Put it in `V2rayNG/app/libs/`.
2. **The `hev-socks5-tunnel` native libraries.** Run `compile-hevtun.ps1` (Windows) or
   `compile-hevtun.sh` (POSIX) to build them into `V2rayNG/app/libs/<abi>/`. On Windows the
   script also materialises the submodule's git-symlink headers as real files — without that
   the compiler reads a path string as C and fails in a way that does not explain itself.

A **release** build additionally needs `V2rayNG/signing.properties` (gitignored) with
`storeFile`, `storePassword`, `keyAlias`, `keyPassword`. Without it the release comes out
unsigned rather than debug-signed, deliberately.

<details>
<summary><b>Notes inherited from upstream</b></summary>

- `geoip.dat` and `geosite.dat` live in `Android/data/com.v2rayv.app/files/assets` (the path
  differs on some devices). The download feature pulls the enhanced build from
  [v2ray-rules-dat](https://github.com/Loyalsoldier/v2ray-rules-dat), which needs a working
  proxy first.
- The aar can be rebuilt from [AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite).
- On WSA, VPN permission needs `appops set com.v2rayv.app ACTIVATE_VPN allow`.
</details>

---

## Project layout

Everything below is added by this fork. The rest of the tree is upstream v2rayNG.

```
V2rayNG/app/src/main/java/com/v2ray/ang/
├── automode/
│   ├── AutoModeEngine.kt        the run: fetch → import → filter → measure → keep
│   ├── AutoModeBaseline.kt      your line, and the 70% acceptance threshold
│   ├── ThroughputProbe.kt       the one measurement used for both sides of that ratio
│   ├── AutoModeRanker.kt        protocol/country ordering, randomised within a tier
│   ├── AutoModeSpeedTester.kt   serialised speed tests over the live tunnel
│   ├── AutoModeReserve.kt       the next-connection queue; does not wrap
│   ├── AutoModeSourceManager.kt sources, filters, per-source statistics
│   ├── BetaSampler.kt           Thompson sampling over source evidence
│   ├── ProxiedFetch.kt          direct → CDN mirror → proxy → bundled snapshot
│   ├── AutoModeProxyFinder.kt   sweeps candidates to refill the ladder
│   ├── IranAddressSpace.kt      Iran's IPv4 allocations, generated from the RIPE registry
│   └── AutoModeScheduler.kt     background top-ups when the reserve runs low
├── notice/                      remote notice slot and in-app update
└── ui/
    ├── dashboard/               the instrument panel, connecting card, notice card
    └── automode/                Auto Mode screens and the source list
cdn/                             the first-party mirror: manifest, sync runner, .htaccess
design/logo/                     logo sources, generator and exported assets
docs/screenshots/                the images in this README, straight off a device
```

---

## Questions

<details>
<summary><b>How is this different from v2rayNG?</b></summary>

It is v2rayNG, plus Auto Mode, plus the route ladder, plus the dashboard. Everything
underneath — the cores, the protocols, the tunnel — is upstream and unchanged. If you are
happy picking servers by hand, upstream is the better choice: it is more widely tested and
has actual releases.
</details>

<details>
<summary><b>Do I need my own subscription?</b></summary>

No. It ships with the [v2ray-config](https://github.com/morpheusadam/v2ray-config) catalog,
which is rebuilt daily from measurement. Add your own under **Auto Mode → Sources** and they
are merged in, never replaced.
</details>

<details>
<summary><b>Why does the first connection take about a minute?</b></summary>

Because it is measuring rather than guessing: your line first, then candidate servers one at
a time over the live tunnel. Serialising those tests is what makes the numbers mean anything.
Every press after the first is instant — the reserve is already full.
</details>

<details>
<summary><b>Does it work in Iran, China or Russia?</b></summary>

That is what the route ladder and the protocol ordering are for, and the ordering follows
2026 reporting on DPI behaviour. Honestly: the censored path is written, unit-tested, and
**not yet proven on a genuinely blocked network**. It is the top item on the roadmap for
exactly that reason.
</details>

<details>
<summary><b>Why do DOWNLOAD and UPLOAD sometimes read zero?</b></summary>

Traffic statistics deliberately report only *proxied* bytes. Anything a routing rule sends
direct is excluded, so a rule set that bypasses the tunnel for local traffic will show zero
while that traffic flows.
</details>

<details>
<summary><b>Is it safe? Is it free?</b></summary>

Free, open source under GPL-3.0, no account, no telemetry, no analytics SDK. The servers are
public configs other people published — assume the operator of any free public server can
see your traffic, and use end-to-end encryption for anything that matters. Read the code, or
build it yourself; that is the point of the licence.
</details>

---

## Roadmap

- [ ] Exercise the censored path on a genuinely blocked network — the single most valuable
      piece of missing evidence. Until then `ProxiedFetch`, `AutoModeProxyFinder` and
      `AutoModeNetwork` are unproven.
- [ ] Confirm live DOWNLOAD/UPLOAD on a real device.
- [ ] Revisit `acceptFraction = 0.70`, currently set on judgement rather than evidence.
- [ ] Refresh the bundled `automode_*.txt` snapshots each release — they go stale.
- [x] First tagged release.
- [x] Connect without waiting for the full measurement.
- [ ] Get listed on IzzyOnDroid, so updates arrive through an F-Droid client rather than by
      remembering to check a Releases page.

---

## Credits and licence

v2rayV is a fork of [v2rayNG](https://github.com/2dust/v2rayNG) by
[2dust](https://github.com/2dust), which does all of the heavy lifting — the cores, the
protocols, the tunnel. Auto Mode, the route ladder and the dashboard are the additions here.

Licensed under **GPL-3.0**, the same as upstream. See [LICENSE](LICENSE).

Cores and components:
[Xray-core](https://github.com/XTLS/Xray-core) ·
[v2fly-core](https://github.com/v2fly/v2ray-core) ·
[AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite) ·
[hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel)

Also in this repository: **[v2rayN-Pro-Max](https://github.com/morpheusadam/v2ray-config/tree/main/apps/v2rayN-Pro-Max)** (the desktop app, where Auto Mode started) and **[v2ray-config](https://github.com/morpheusadam/v2ray-config)** (the verified subscription feed). See [The family](#the-family).

---

<div align="center">

**for the victory**

If this saved you from tapping through two hundred dead servers, a ⭐ helps other people
find it.

<sub>Keywords: v2ray client android · v2rayng alternative · free vpn android open source ·
vless reality android · vmess client · trojan android · shadowsocks android · hysteria2
android · tuic client · xray core android · auto connect vpn · bypass censorship · anti-DPI ·
free v2ray config · کلاینت وی‌تو‌ری اندروید · 安卓 v2ray 客户端 · впн клиент андроид</sub>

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

---

Prebuilt releases: https://github.com/morpheusadam/v2ray-config/releases/tag/v2rayV-2.8.0 (binaries are not stored in this folder).
