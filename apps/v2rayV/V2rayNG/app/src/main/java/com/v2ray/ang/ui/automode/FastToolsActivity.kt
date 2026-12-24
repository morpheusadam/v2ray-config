package com.v2ray.ang.ui.automode

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.tencent.mmkv.MMKV
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.automode.FastSettings
import com.v2ray.ang.automode.LineBaseline
import com.v2ray.ang.automode.ScoreWeights
import com.v2ray.ang.automode.SpeedProbe
import com.v2ray.ang.automode.SpeedTargets
import com.v2ray.ang.automode.ZombieGuard
import com.v2ray.ang.automode.ai.ShareData
import com.v2ray.ang.automode.ai.StabilityLearner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One plain screen for the fast-connect tools: speed test, speed range, Trash, learning, data share. */
class FastToolsActivity : AppCompatActivity() {
    private lateinit var box: LinearLayout
    private val prefs by lazy { MMKV.mmkvWithID("AUTO_MODE_SHARE", MMKV.MULTI_PROCESS_MODE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Fast connect tools"
        box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        setContentView(ScrollView(this).apply { addView(box, ViewGroup.LayoutParams(-1, -2)) })
        if (prefs.decodeLong("firstUse", 0) == 0L) prefs.encode("firstUse", System.currentTimeMillis())
        render()
        if (intent.getBooleanExtra(EXTRA_PREVIEW_SHARE, false)) preview() else maybeAskShare()
    }

    private fun btn(text: String, onClick: () -> Unit) = Button(this).apply { this.text = text; setOnClickListener { onClick() } }

    private fun render() {
        box.removeAllViews()
        box.addView(TextView(this).apply { text = "Speed range (config speed band)" })
        val labels = FastSettings.levelLabels
        box.addView(btn("Level: ${labels.getOrElse(FastSettings.level) { "?" }} (tap to change)") {
            AlertDialog.Builder(this).setItems(labels.toTypedArray()) { _, i ->
                FastSettings.level = i
                if (i == 3) customDialog() else render()
            }.show()
        })
        box.addView(btn("Pool target: ${FastSettings.poolTarget} configs (3-10)") {
            val et = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; setText(FastSettings.poolTarget.toString()) }
            AlertDialog.Builder(this).setView(et).setPositiveButton("OK") { _, _ ->
                FastSettings.poolTarget = (et.text.toString().toIntOrNull() ?: 6).coerceIn(3, 10); render()
            }.show()
        })
        box.addView(btn("Speed test") {
            lifecycleScope.launch {
                val msg = withContext(Dispatchers.IO) {
                    try {
                        val line = LineBaseline.cached(AutoModeHistory.networkKey)
                        SpeedProbe.runFull().summary() + " (line $line KB/s)"
                    } catch (e: Exception) { "speed test failed" }
                }
                android.util.Log.i(SpeedTargets.TAG, msg)
                Toast.makeText(this@FastToolsActivity, msg, Toast.LENGTH_LONG).show()
            }
        })
        box.addView(TextView(this).apply { text = "\nTrash: " + ZombieGuard.trashSummary() })
        ZombieGuard.trash().take(30).forEach { t ->
            box.addView(btn("Restore ${t.label} (${t.reason}, ${t.msLeft / 3600_000} h left)") { ZombieGuard.restore(t.fp); render() })
        }
        box.addView(btn("Empty Trash") { ZombieGuard.emptyTrash(); render() })
        box.addView(btn("Reset learning") {
            ScoreWeights.reset(); StabilityLearner.global.reset(); com.v2ray.ang.automode.ai.StableRoster.clear()
            Toast.makeText(this, "Learning reset", Toast.LENGTH_SHORT).show()
        })
        box.addView(btn("Share stable data (preview)") { preview() })
    }

    private fun customDialog() {
        val pct = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; hint = "percent of line 10-90"; setText(FastSettings.customPercent.toString()) }
        val floor = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; hint = "floor KB/s"; setText(FastSettings.customFloorKBps.toString()) }
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(pct); addView(floor) }
        AlertDialog.Builder(this).setView(l).setPositiveButton("OK") { _, _ ->
            FastSettings.customPercent = (pct.text.toString().toIntOrNull() ?: 35).coerceIn(10, 90)
            FastSettings.customFloorKBps = (floor.text.toString().toIntOrNull() ?: 250).coerceAtLeast(50)
            render()
        }.show()
    }

    private fun buildPayload(): String {
        val sl = StabilityLearner.global
        val top = com.v2ray.ang.automode.ai.StableRoster.top(20) { fp -> sl.mean("c:$fp") }
        return ShareData.build(
            appVersion = packageManager.getPackageInfo(packageName, 0).versionName ?: "?",
            coreVersion = "xray-core 1.260327.1",
            networkType = if (AutoModeHistory.networkKey.startsWith("wifi")) "wifi" else "cellular",
            mncName = AutoModeHistory.networkKey.removePrefix("op:").takeIf { !AutoModeHistory.networkKey.startsWith("wifi") } ?: "",
            lineKBps = LineBaseline.cached(AutoModeHistory.networkKey),
            weights = ScoreWeights.current(),
            subStats = sl.stats("s:"), bucketStats = sl.stats("b:"), top = top,
            keyStats = com.v2ray.ang.automode.ai.KeyOutcomes.snapshot(),
        )
    }

    private fun preview() {
        val json = buildPayload()
        val tv = TextView(this).apply { text = json; setTextIsSelectable(true); setPadding(24, 24, 24, 24) }
        AlertDialog.Builder(this).setTitle("This exact data will be attached").setView(ScrollView(this).apply { addView(tv) })
            .setPositiveButton("Open mail") { _, _ -> send(json) }.setNegativeButton("Cancel", null).show()
    }

    private fun send(json: String) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = android.net.Uri.parse("mailto:hello@bineret.com")
            putExtra(Intent.EXTRA_SUBJECT, "v2rayV stable data $date")
        }
        try {
            if (json.length > 100_000) {
                val gz = java.io.ByteArrayOutputStream().also { o -> java.util.zip.GZIPOutputStream(o).use { it.write(json.toByteArray()) } }
                intent.putExtra(Intent.EXTRA_TEXT, android.util.Base64.encodeToString(gz.toByteArray(), android.util.Base64.NO_WRAP))
            } else {
                val dir = File(cacheDir, "share").apply { mkdirs() }
                val f = File(dir, "v2rayv-stable-$date.json").apply { writeText(json) }
                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", f)
                intent.putExtra(Intent.EXTRA_STREAM, uri).putExtra(Intent.EXTRA_TEXT, "Attached: stable config data (no credentials).")
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
            prefs.encode("lastShare", System.currentTimeMillis())
        } catch (e: Exception) {
            intent.putExtra(Intent.EXTRA_TEXT, json); runCatching { startActivity(intent) }
        }
    }

    private fun maybeAskShare() {
        val now = System.currentTimeMillis()
        if (!com.v2ray.ang.automode.ai.SharePrompt.due(prefs.decodeLong("firstUse", 0), prefs.decodeLong("lastAsk", 0), prefs.decodeBool("never", false), false, now)) return
        prefs.encode("lastAsk", now)
        AlertDialog.Builder(this)
            .setMessage("با زدن این دکمه اطلاعات کانفیگ‌های پایدار رو با ما به اشتراک می‌ذارید تا برنامه رو سریع‌تر کنیم")
            .setPositiveButton("اشتراک‌گذاری") { _, _ -> preview() }
            .setNeutralButton("بعداً", null)
            .setNegativeButton("دیگه نپرس") { _, _ -> prefs.encode("never", true) }.show()
    }
    companion object { const val EXTRA_PREVIEW_SHARE = "preview_share" }
}
