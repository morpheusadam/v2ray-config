package com.v2ray.ang.ui.telegram

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.v2ray.ang.automode.telegram.TgFeed
import com.v2ray.ang.automode.telegram.TgProbe
import com.v2ray.ang.automode.telegram.TgProxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetAddress
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class TelegramProxyViewModel(app: Application) : AndroidViewModel(app) {
    data class Row(val proxy: TgProxy, val ms: Int)
    data class State(val rows: List<Row> = emptyList(), val tested: Int = 0, val total: Int = 0, val running: Boolean = false)

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()
    private var job: Job? = null

    // Name lookups cannot be interrupted, and on a cut they hang: they wait here, not in the test itself.
    private val names = Executors.newCachedThreadPool { Thread(it, "tg-dns").apply { isDaemon = true } }

    init { start() }

    /** Nothing from an earlier run stays on the screen: a row means "answered just now, from this phone". */
    fun start() {
        job?.cancel()
        _state.value = State(running = true)
        job = viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val queue = Channel<TgProxy>(Channel.UNLIMITED)
            coroutineScope {
                launch {
                    val seen = HashSet<TgProxy>()
                    fun add(list: List<TgProxy>) = list.filter(seen::add).let { fresh ->
                        _state.update { it.copy(total = it.total + fresh.size) }
                        fresh.forEach { queue.trySend(it) }
                    }
                    add(TgFeed.local(app))
                    withTimeoutOrNull(REFRESH_MS) { TgFeed.refresh(app) }?.let { add(it) }
                    queue.close()
                }
                repeat(AT_ONCE) {
                    launch {
                        for (p in queue) {
                            if (_state.value.rows.size >= ENOUGH) break
                            val ms = test(p)
                            if (!isActive) break
                            _state.update { s ->
                                s.copy(
                                    tested = s.tested + 1,
                                    rows = if (ms == null) s.rows else (s.rows + Row(p, ms)).sortedBy { it.ms },
                                )
                            }
                        }
                    }
                }
            }
            val rows = _state.value.rows
            if (rows.isNotEmpty()) TgFeed.saveGood(app, rows.map { it.proxy })
            _state.update { it.copy(running = false) }
        }
    }

    private fun test(p: TgProxy): Int? {
        val lookup = names.submit<InetAddress> { InetAddress.getByName(p.host) }
        val address = runCatching { lookup.get(DNS_MS, TimeUnit.MILLISECONDS) }.getOrNull() ?: return null
        return if (TgProxy.isPublic(address)) TgProbe.ping(p, address, TEST_MS) else null
    }

    override fun onCleared() {
        names.shutdownNow()
    }

    private companion object {
        const val AT_ONCE = 12
        const val ENOUGH = 40
        const val TEST_MS = 8_000
        const val DNS_MS = 5_000L
        const val REFRESH_MS = 25_000L
    }
}
