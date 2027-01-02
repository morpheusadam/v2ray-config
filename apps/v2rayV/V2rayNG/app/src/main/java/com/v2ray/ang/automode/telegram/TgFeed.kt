package com.v2ray.ang.automode.telegram

import android.content.Context
import com.google.gson.JsonParser
import com.v2ray.ang.automode.AutoModeCache
import com.v2ray.ang.automode.national.NationalFeed

/** The published list of Telegram proxies (`app/telegram.json`), newest first, and the ones that worked here last. */
object TgFeed {
    private const val CACHE = "telegram.json"
    private const val GOOD = "telegram_good.txt"
    private const val ASSET = "automode_telegram.json"

    internal class Parsed(val updatedAt: String, val list: List<TgProxy>)

    /** What is on the phone already: last time's working ones first, then the newest list. */
    fun local(context: Context): List<TgProxy> =
        (good(context) + newest(context)?.list.orEmpty()).distinct()

    /** A newer list from the net, or null when there is none to be had. */
    suspend fun refresh(context: Context): List<TgProxy>? {
        val have = newest(context)?.updatedAt.orEmpty()
        val body = NationalFeed.fetch(CACHE, null, NationalFeed.mirrors(context)) { (parse(it)?.updatedAt ?: "") > have }
            ?: return null
        AutoModeCache.put(context, CACHE, body)
        return parse(body)?.list
    }

    fun saveGood(context: Context, list: List<TgProxy>) =
        AutoModeCache.put(context, GOOD, list.joinToString("\n") { it.link })

    private fun good(context: Context) =
        AutoModeCache.get(context, GOOD).orEmpty().lines().mapNotNull(TgProxy::parse)

    private fun newest(context: Context): Parsed? = listOfNotNull(
        parse(AutoModeCache.get(context, CACHE)),
        parse(runCatching { context.assets.open(ASSET).bufferedReader().use { it.readText() } }.getOrNull()),
    ).maxByOrNull { it.updatedAt }

    /** `{"v":1,"updatedAt":"2027-01-02T03:04:05Z","top":["tg://proxy?…"]}`; the UTC stamps sort as text. */
    internal fun parse(json: String?): Parsed? = runCatching {
        val o = JsonParser.parseString(json.orEmpty()).asJsonObject
        val list = o.getAsJsonArray("top").mapNotNull { TgProxy.parse(it.asString) }.distinct()
        Parsed(o.get("updatedAt").asString, list).takeIf { list.isNotEmpty() }
    }.getOrNull()
}
