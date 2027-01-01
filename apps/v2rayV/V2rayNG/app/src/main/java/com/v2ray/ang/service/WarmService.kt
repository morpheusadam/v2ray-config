package com.v2ray.ang.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.v2ray.ang.automode.AutoModeSourceManager
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.automode.RemoteFeed
import com.v2ray.ang.core.CoreNativeManager
import kotlin.concurrent.thread

/** Bound while the main screen is open, so the core's process is already up (1-2 s saved) when Connect is tapped. */
class WarmService : Service() {
    override fun onCreate() {
        super.onCreate()
        // Everything a run reads before its first packet, so the tap does not wait for megabytes of JSON.
        thread(name = "warm") {
            runCatching {
                CoreNativeManager.initCoreEnv(this)
                AutoModeSourceManager.latest()
                RemoteFeed.useCached(this)
                LastGoodPool.refs()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = Binder()
}
