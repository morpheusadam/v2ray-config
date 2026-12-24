package com.v2ray.ang.notice

import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.handler.UpdateCheckerManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Turns "a newer release exists in the app repo" into the red, non-dismissable dashboard card.
 *
 * The check is the existing [UpdateCheckerManager] (APP_REPO releases/latest, tags like v2.7.0), run
 * at most every [TTL_MILLIS] and never in a way that can fail loudly: no network, no release or a
 * bad answer just keeps whatever was cached. The cached version is compared with the installed
 * version on every read, so the card disappears by itself once the app has been updated.
 */
object UpdateNotice {
    private const val ID = "UPDATE_NOTICE"
    private const val KEY_VERSION = "VERSION"
    private const val KEY_URL = "URL"
    private const val KEY_AT = "AT"
    private const val TTL_MILLIS = 6L * 60 * 60 * 1000

    private val storage by lazy { MMKV.mmkvWithID(ID, MMKV.MULTI_PROCESS_MODE) }

    /** Pure: the card for [latestVersion] / [downloadUrl] if it is newer than [installed], else null. */
    internal fun build(latestVersion: String?, downloadUrl: String?, installed: String): Notice? {
        val v = latestVersion?.takeIf { it.isNotBlank() } ?: return null
        val url = downloadUrl?.takeIf { it.startsWith("https://") } ?: return null
        if (UpdateCheckerManager.compareVersions(v, installed) <= 0) return null
        return Notice(
            id = "update-$v",
            title = "نسخه جدید $v آماده است",
            body = "برای پایداری و سرعت بهتر، برنامه را به‌روز کنید.",
            accent = "red",
            action = NoticeAction(label = "به‌روزرسانی", type = "install", url = url),
            dismissible = false,
        )
    }

    /** From the cache only, no network. */
    fun current(): Notice? = try {
        build(storage.decodeString(KEY_VERSION), storage.decodeString(KEY_URL), BuildConfig.VERSION_NAME)
    } catch (_: Throwable) { null }

    suspend fun refresh(force: Boolean = false) = withContext(Dispatchers.IO) {
        try {
            if (!force && System.currentTimeMillis() - storage.decodeLong(KEY_AT, 0) < TTL_MILLIS) return@withContext
            val r = UpdateCheckerManager.checkForUpdate(false)
            storage.encode(KEY_AT, System.currentTimeMillis())
            if (r.hasUpdate && !r.downloadUrl.isNullOrBlank() && !r.latestVersion.isNullOrBlank()) {
                storage.encode(KEY_VERSION, r.latestVersion)
                storage.encode(KEY_URL, r.downloadUrl)
            } else if (!r.hasUpdate) {
                storage.remove(KEY_VERSION); storage.remove(KEY_URL)
            }
        } catch (e: Throwable) {
            LogUtil.d(AppConfig.TAG, "UpdateNotice: check failed, keeping cache (${e.javaClass.simpleName})")
        }
    }
}
