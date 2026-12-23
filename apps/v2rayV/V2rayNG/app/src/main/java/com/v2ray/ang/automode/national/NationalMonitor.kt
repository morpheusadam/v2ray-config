package com.v2ray.ang.automode.national

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Keeps the dashboard's "what is this network" label current. Detection ([NetworkStateProbe.detect])
 * runs on the real line (non-VPN, 3 s deadline), on app open, on the toggle and whenever the
 * non-VPN network changes, debounced so a flapping radio costs one probe, not ten.
 * It never switches the mode on: the UI only shows a hint.
 */
object NationalMonitor {
    const val DEBOUNCE_MS = 2_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<NetworkState?>(null)
    val state: StateFlow<NetworkState?> = _state

    private val _detecting = MutableStateFlow(false)
    val detecting: StateFlow<Boolean> = _detecting

    @Volatile private var started = false
    private var pending: Job? = null

    @Synchronized
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        // Whatever the core process saw last is a better first label than nothing.
        NationalEnv.freshState()?.let { _state.value = it }
        runCatching {
            val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                .build()
            cm.registerNetworkCallback(req, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = refresh(app)
                override fun onLost(network: Network) = refresh(app)
            })
        }.onFailure { LogUtil.e(AppConfig.TAG, "National: network callback failed", it) }
        refresh(app)
    }

    /** Debounced; safe to call from any thread, as often as wanted. */
    @Synchronized
    fun refresh(context: Context) {
        val app = context.applicationContext
        pending?.cancel()
        pending = scope.launch {
            delay(DEBOUNCE_MS)
            _detecting.value = true
            try {
                val v = runCatching { NetworkStateProbe.detect(app) }.getOrNull()
                if (v != null) {
                    NationalEnv.saveState(v.state)
                    _state.value = v.state
                }
            } finally {
                _detecting.value = false
            }
        }
    }
}
