package com.dotcreations.gamebooster

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.ads.AdRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : AppCompatActivity() {

    private var statsJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        DisplayModeHelper.applyAll(this)

        val adRequest = AdRequest.Builder().build()
        val admobAdaptiveAdContainer: FrameLayout = findViewById(R.id.admob_adaptive_banner)
        AndroidAdsHandler.loadAdMobAdaptiveBannerAd(
            this,
            admobAdaptiveAdContainer,
            60,
            Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID,
            adRequest
        )

        findViewById<Button>(R.id.btn_ultra_boost).setOnClickListener {
            startActivity(Intent(this, UltraBoostActivity::class.java))
        }

        findViewById<Button>(R.id.btn_gfx_tool).setOnClickListener {
            startActivity(Intent(this, GfxToolActivity::class.java))
        }

        findViewById<Button>(R.id.btn_manage_games).setOnClickListener {
            startActivity(Intent(this, ManageGamesActivity::class.java))
        }

        findViewById<ImageView>(R.id.btn_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        DisplayModeHelper.applyAll(this)
        startLiveStats()

        // Auto optimization when enabled (e.g. after returning to dashboard)
        if (AppPreferences.isAutoOptimizationEnabled(this) ||
            AppPreferences.isAutoGameBoosterEnabled(this)
        ) {
            // Soft hint only — full boost is user-triggered via Ultra Boost
        }
    }

    override fun onPause() {
        super.onPause()
        statsJob?.cancel()
        statsJob = null
    }

    private fun startLiveStats() {
        statsJob?.cancel()
        statsJob = lifecycleScope.launch {
            // Prime CPU baseline so the first visible reading isn't always 0
            withContext(Dispatchers.Default) {
                DeviceStatsMonitor.getCpuUsagePercent()
            }
            while (isActive) {
                delay(1500)
                val stats = withContext(Dispatchers.Default) {
                    DeviceStatsMonitor.getStats(this@HomeActivity)
                }
                val ping = withContext(Dispatchers.IO) { measurePing() }
                updateDashboard(stats, ping)
            }
        }
    }

    private fun updateDashboard(stats: DeviceStats, ping: Long) {
        val cpuProgress = findViewById<ProgressBar>(R.id.progress_cpu)
        val cpuText = findViewById<TextView>(R.id.text_cpu_percentage)
        setProgressAnimated(cpuProgress, stats.cpuPercent)
        cpuText.text = "${stats.cpuPercent}%"

        val memoryProgress = findViewById<ProgressBar>(R.id.progress_memory)
        val memoryText = findViewById<TextView>(R.id.text_memory_percentage)
        setProgressAnimated(memoryProgress, stats.ramPercent)
        memoryText.text = "${stats.ramPercent}%"

        // Temperature: progress maps 0–60°C scale; label shows real °C
        val tempProgress = findViewById<ProgressBar>(R.id.progress_temp)
        val tempText = findViewById<TextView>(R.id.text_temp_percentage)
        val tempProgressValue = ((stats.temperatureC / 60f) * 100f).toInt().coerceIn(0, 100)
        setProgressAnimated(tempProgress, tempProgressValue)
        tempText.text = "${stats.temperatureC}°C"

        val storageProgress = findViewById<ProgressBar>(R.id.progress_storage)
        val storageText = findViewById<TextView>(R.id.text_storage_percentage)
        setProgressAnimated(storageProgress, stats.storagePercent)
        storageText.text = "${stats.storagePercent}%"

        // Display refresh rate (real hardware Hz — matches "FPS" gauge intent)
        findViewById<TextView>(R.id.tv_fps).text = "${stats.refreshRateHz} Hz"

        val statusView = findViewById<TextView>(R.id.tv_status)
        statusView.text = stats.statusLabel
        statusView.setTextColor(
            if (stats.statusGood) 0xFF00C896.toInt() else 0xFFFF6B6B.toInt()
        )

        findViewById<TextView>(R.id.tv_ping).text =
            if (ping >= 0) "$ping ms" else "-- ms"
    }

    private fun setProgressAnimated(progressBar: ProgressBar, target: Int) {
        val from = progressBar.progress
        if (from == target) return
        ObjectAnimator.ofInt(progressBar, "progress", from, target).apply {
            duration = 500
            start()
        }
    }

    private fun measurePing(): Long {
        return try {
            val start = System.currentTimeMillis()
            val reachable = java.net.InetAddress.getByName("8.8.8.8").isReachable(2000)
            val end = System.currentTimeMillis()
            if (reachable) end - start else -1L
        } catch (_: Exception) {
            -1L
        }
    }
}
