# Contributing

Thanks for helping. Everything in `subs/` and `proxies/` (except `proxies/sources.txt`) is rebuilt by the daily workflow, so please do not edit those files by hand: a pull request that changes them will be overwritten the next day.

## The useful contributions

**A new source of subscription links.** Add one line to [`rapo.txt`](rapo.txt) in the form `https://github.com/owner/repo` and open a pull request, or use the *Suggest a source* issue form. The next run fetches it, tests it and ranks it with everything else. A repository that has carried no working configs for 12 days is retired automatically, so there is no harm in trying.

**A new proxy list.** Add one raw URL per line to [`proxies/sources.txt`](proxies/sources.txt). Very large lists (hundreds of thousands of lines) go in as a commented line with a note, so they stay opt-in.

**A bug in `harvest.py`.** Open an issue with the command you ran, the Python version and the log lines around the failure. Pull requests are welcome; keep the script dependency-free (standard library only, Python 3.10+).

**Translations.** `README.fa.md`, `README.ru.md` and `README.zh.md` exist. Fixes and new languages are welcome; leave the `<!-- NAME:START -->` / `<!-- NAME:END -->` markers in place, the workflow writes live numbers between them.

## Before you open a pull request

```bash
python harvest.py subs run --limit 20     # quick local run on the first 20 sources
python -m py_compile harvest.py
```

Please do not submit configs of servers you run yourself as a way to advertise a paid service, or sources that require login, payment or a Telegram bot to get the configs.

## Reporting a dead link

Free public servers die all the time; that is normal and the next rebuild handles it. Open an issue only if a whole bundle returns nothing or the daily workflow badge is red.
