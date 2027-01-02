package com.v2ray.ang.automode.national

import android.content.Context
import com.google.gson.JsonParser
import com.v2ray.ang.AppConfig
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.automode.AutoModeCache
import com.v2ray.ang.automode.AutoModeNetwork
import com.v2ray.ang.automode.AutoModeProxy
import com.v2ray.ang.automode.ProxiedFetch
import com.v2ray.ang.automode.RemoteFeed
import com.v2ray.ang.automode.RouteRace
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

/**
 * The published national pool (`app/national.json`): Starlink servers first, then CDN-fronted and
 * Reality ones. Fetched while the line is open and kept on the phone, because on the day it is
 * needed GitHub is the first thing to go. Under a cut it is refreshed from mirrors inside Iran.
 */
object NationalFeed {
    private const val RAW = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/app/"
    private const val CACHE = "national.json"
    private const val MIRRORS_CACHE = "national_mirrors.json"
    private const val ASSET = "automode_national.json"
    const val STARLINK_TIER = 1

    private val job = AtomicReference<Job?>(null)

    /** The newest copy on the phone: the last download, or the one shipped in the APK. */
    fun load(context: Context): RemoteFeed.Parsed? {
        val cached = RemoteFeed.parse(AutoModeCache.get(context, CACHE))
        val shipped = RemoteFeed.parse(
            runCatching { context.assets.open(ASSET).bufferedReader().use { it.readText() } }.getOrNull()
        )
        return listOfNotNull(cached, shipped).maxByOrNull { it.updatedMs }
    }

    /** Refreshes in the background when the copy is due; [restricted] also asks the mirrors inside Iran. */
    fun refreshAsync(context: Context, restricted: Boolean = false): Job {
        val app = context.applicationContext
        job.get()?.takeIf { it.isActive }?.let { return it }
        // Detached: a blocked socket read must never hold a connect run open.
        return CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { refresh(app, restricted) }
                .onFailure { LogUtil.w(AppConfig.TAG, "National: feed refresh failed: ${it.message}") }
        }.also { job.set(it) }
    }

    private suspend fun refresh(context: Context, restricted: Boolean) {
        val have = load(context)
        if (!RemoteFeed.shouldRefetch(have, System.currentTimeMillis())) return
        val listed = if (restricted) mirrors(context) else emptyList()
        val body = fetch(CACHE, null, listed) { newer(it, have) }
        if (body != null && newer(body, have)) {
            AutoModeCache.put(context, CACHE, body)
            LogUtil.i(AppConfig.TAG, "National: feed updated")
        }
        if (!restricted) {
            AutoModeNetwork.fetchText(RAW + "mirrors.json")
                ?.takeIf { parseMirrors(it).isNotEmpty() }
                ?.let { AutoModeCache.put(context, MIRRORS_CACHE, it) }
        }
    }

    /**
     * One of the published files: GitHub first, the mirror inside Iran right behind it, whichever answers with a
     * [good] copy wins. With [listed] mirrors (a cut) those go first.
     */
    internal suspend fun fetch(
        name: String, proxy: AutoModeProxy?, listed: List<String> = emptyList(), good: (String) -> Boolean,
    ): String? {
        val routes = (listed.map { it + name } + (RAW + name) + mirrorUrl(name)).filterNotNull().distinct()
        return RouteRace.first(routes) { url -> ProxiedFetch.get(url)?.takeIf { it.isSuccess }?.text()?.takeIf(good) }
            ?: proxy?.let { AutoModeNetwork.fetchText(RAW + name, it)?.takeIf(good) }
    }

    /** The mirrors inside Iran this phone has heard of. */
    internal fun mirrors(context: Context): List<String> = parseMirrors(AutoModeCache.get(context, MIRRORS_CACHE))

    /** Built in at release time and kept out of the public repo; empty in a plain build. */
    private fun mirrorUrl(name: String): String? =
        BuildConfig.NATIONAL_MIRROR.takeIf { it.startsWith("https://") }?.let { it.trimEnd('/') + "/" + name }

    /** A mirror that stopped updating must not replace a newer copy. */
    internal fun newer(body: String?, have: RemoteFeed.Parsed?): Boolean {
        val f = RemoteFeed.parse(body) ?: return false
        return f.top.isNotEmpty() && f.updatedMs > (have?.updatedMs ?: 0L)
    }

    /** `{"v":1,"national":["https://host/dir/"]}`; https only. */
    internal fun parseMirrors(json: String?): List<String> = runCatching {
        JsonParser.parseString(json.orEmpty()).asJsonObject.getAsJsonArray("national")
            .map { it.asString.trim() }
            .filter { it.startsWith("https://") }
            .map { it.trimEnd('/') + "/" }
            .distinct()
    }.getOrDefault(emptyList())

    /** Parsed profiles split into (Starlink, the rest), feed order kept. */
    internal fun split(feed: RemoteFeed.Parsed?): Pair<List<ProfileItem>, List<ProfileItem>> {
        val (star, rest) = feed?.top.orEmpty().partition { it.tier == STARLINK_TIER }
        fun parse(l: List<RemoteFeed.Entry>) = l.mapNotNull { NationalRunner.parseInner(it.uri) }
        return parse(star) to parse(rest)
    }
}
