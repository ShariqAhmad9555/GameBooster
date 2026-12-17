package com.dotcreations.gamebooster

import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest

class OptimizationDoneActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimization_done)

        DisplayModeHelper.applyAll(this)

        val adRequest = AdRequest.Builder().build()
        val admobAdaptiveAdContainer: FrameLayout = findViewById(R.id.admob_adaptive_banner)
        if (Constants.ADS_SHOW_ADS && Constants.ADS_ADMOB_ONLY
            && Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID.isNotEmpty()
        ) {
            AndroidAdsHandler.loadAdMobAdaptiveBannerAd(
                this,
                admobAdaptiveAdContainer,
                60,
                Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID,
                adRequest
            )
        }

        val memoryFreed = intent.getLongExtra("memoryFreed", 0L)
        val cacheCleared = intent.getLongExtra("cacheCleared", 0L)
        val duration = intent.getLongExtra("duration", 0L)
        val memoryInUse = GameOptimizer.getMemoryStats(this).usedMemory

        findViewById<TextView>(R.id.tv_freed).text = GameOptimizer.formatBytes(memoryFreed)
        findViewById<TextView>(R.id.tv_cache).text =
            if (cacheCleared > 0) GameOptimizer.formatBytes(cacheCleared) else "Done"
        findViewById<TextView>(R.id.tv_apps_stopped).text = GameOptimizer.formatBytes(memoryInUse)
        findViewById<TextView>(R.id.tv_time).text = "${(duration / 1000.0).coerceAtLeast(0.1).let {
            if (it < 10) String.format("%.1fs", it) else "${it.toInt()}s"
        }}"
        Utils.showReviewDialog(this)

        findViewById<Button>(R.id.btn_done).setOnClickListener {
            val prefs = getSharedPreferences("review", MODE_PRIVATE)
            val count = prefs.getInt("optimization_count", 0) + 1
            prefs.edit().putInt("optimization_count", count).apply()
            finish()
           /* if (count % 5 == 0) {
                Utils.showReviewDialog(this)
            } else {
                finish()
            }*/
        }
    }
}
