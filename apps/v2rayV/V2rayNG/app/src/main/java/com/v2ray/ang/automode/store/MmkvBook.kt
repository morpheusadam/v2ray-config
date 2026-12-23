package com.v2ray.ang.automode.store

/** Storage seam for [MmkvBook]: an MMKV file in production, a fake in unit tests. */
interface BookBackend {
    fun lock()
    fun unlock()
    fun get(): String?
    fun put(s: String)
}

/**
 * One string book shared by several Android processes. Writes are read-merge-write under the
 * backend's inter-process lock on a FRESH decode, never on a per-process copy, so a write in
 * the core process cannot erase one from the UI process. Reads may be [readTtlMs] stale.
 */
class MmkvBook(
    private val backend: BookBackend,
    private val now: () -> Long = { System.currentTimeMillis() },
    private val readTtlMs: Long = 5_000,
) {
    private var cached: String = ""
    private var cachedAt = Long.MIN_VALUE

    @Synchronized
    fun read(): String {
        val t = now()
        if (cachedAt != Long.MIN_VALUE && t - cachedAt in 0 until readTtlMs) return cached
        cached = backend.get().orEmpty()
        cachedAt = t
        return cached
    }

    /** [f] maps the freshest stored text to the new text. */
    @Synchronized
    fun update(f: (String) -> String) {
        backend.lock()
        try {
            val fresh = backend.get().orEmpty()
            val out = f(fresh)
            if (out != fresh) backend.put(out)
            cached = out
            cachedAt = now()
        } finally {
            backend.unlock()
        }
    }
}
