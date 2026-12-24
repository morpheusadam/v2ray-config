package com.v2ray.ang.automode.national

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Network
import android.telephony.TelephonyManager
import com.tencent.mmkv.MMKV
import com.v2ray.ang.AngApplication
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.automode.ZombieGuard
import com.v2ray.ang.automode.store.BookBackend
import com.v2ray.ang.automode.store.MmkvBook
import com.v2ray.ang.dto.entities.ProfileItem

/** Android-side glue of the national mode: shared MMKV book, carrier, networks and the last detected state. */
object NationalEnv {
    /** A detected state older than this is not trusted for recording or for choosing the ladder. */
    const val STATE_FRESH_MS = 30L * 60 * 1000

    private val mm by lazy { MMKV.mmkvWithID("AUTO_MODE_NATIONAL", MMKV.MULTI_PROCESS_MODE) }

    val store: NationalStore by lazy {
        NationalStore(
            MmkvBook(object : BookBackend {
                override fun lock() = mm.lock()
                override fun unlock() = mm.unlock()
                override fun get(): String? = mm.decodeString("B")
                override fun put(s: String) { mm.encode("B", s) }
            })
        )
    }

    /** Clean-IP scanner cache (one string, see CleanIpCache); same multi-process file as the book. */
    fun cleanIpRaw(): String? = runCatching { mm.decodeString("CIP") }.getOrNull()
    fun putCleanIpRaw(s: String) { runCatching { mm.encode("CIP", s) } }

    // ---- detected state, shared by the UI process (monitor) and the core process (engine) ----

    fun saveState(state: NetworkState) {
        runCatching {
            mm.encode("STATE", state.name)
            mm.encode("STATE_AT", System.currentTimeMillis())
        }
    }

    /** The last detected state, or null when none was seen recently. */
    fun freshState(now: Long = System.currentTimeMillis()): NetworkState? = runCatching {
        val at = mm.decodeLong("STATE_AT", 0L)
        if (now - at > STATE_FRESH_MS) return null
        mm.decodeString("STATE")?.let { NetworkState.valueOf(it) }
    }.getOrNull()

    // ---- carrier / network ----

    @Suppress("DEPRECATION")
    fun carrier(context: Context): String = runCatching {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        Carrier.normalize(tm?.simOperator)
    }.getOrDefault("")

    fun networkId(context: Context): String {
        runCatching { AutoModeHistory.refreshNetworkKey(context) }
        return AutoModeHistory.networkKey.let { if (it == "unknown") "" else it }
    }

    /** The active non-VPN network, i.e. the real line even while the tunnel is up. */
    fun underlying(context: Context): Network? = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.allNetworks.firstOrNull {
            val c = cm.getNetworkCapabilities(it) ?: return@firstOrNull false
            c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                !c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }
    }.getOrNull()

    /** DNS servers of the real line: (carrier-provided when cellular, system otherwise). */
    fun dnsServers(context: Context): Pair<List<String>, List<String>> = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = underlying(context) ?: return@runCatching emptyList<String>() to emptyList()
        val servers = cm.getLinkProperties(net)?.dnsServers.orEmpty().mapNotNull { it.hostAddress }
            .filter { !it.contains(':') }
        val cellular = cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        if (cellular) servers to emptyList() else emptyList<String>() to servers
    }.getOrDefault(emptyList<String>() to emptyList())

    // ---- archive recording ----

    fun keyOf(p: ProfileItem): String = ZombieGuard.fingerprint(p)

    /**
     * Records a config that just passed a live check, only while the line is tiered, national-only
     * or total (see [NationalArchive.shouldRecord]). Called from the normal pipeline's learn step.
     */
    fun recordIfRestricted(p: ProfileItem, liveCheckPassed: Boolean) {
        runCatching {
            val state = freshState() ?: return
            if (!NationalArchive.shouldRecord(state, liveCheckPassed)) return
            val ctx = AngApplication.application
            val key = keyOf(p)
            val now = System.currentTimeMillis()
            val net = networkId(ctx)
            val car = carrier(ctx)
            store.mutate { NationalBook.record(it, key, key, p, net, state, car, now) }
        }
    }
}
