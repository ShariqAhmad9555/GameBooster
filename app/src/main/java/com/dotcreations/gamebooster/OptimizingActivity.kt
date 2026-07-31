package com.dotcreations.gamebooster

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OptimizingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimizing)

        DisplayModeHelper.applyAll(this)

        val rocketIcon = findViewById<ImageView>(R.id.rocket_icon)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)
        val progressPercentage = findViewById<TextView>(R.id.progress_percentage)
        val progressMessage = findViewById<TextView>(R.id.progress_message)
        val memoryStats = findViewById<TextView>(R.id.memory_stats)

        val rotationAnimator = ObjectAnimator.ofFloat(rocketIcon, "rotation", 0f, 360f).apply {
            duration = 1500
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        rotationAnimator.start()

        val ramBefore = DeviceStatsMonitor.getRamInfo(this)

        lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) {
                GameOptimizer.optimizeGame(this@OptimizingActivity) { message, percentage ->
                    runOnUiThread {
                        progressBar.progress = percentage
                        progressPercentage.text = "$percentage%"
                        progressMessage.text = message

                        // Live freed estimate from real available-RAM delta
                        val now = DeviceStatsMonitor.getRamInfo(this@OptimizingActivity)
                        val freedSoFar = (now.available - ramBefore.available).coerceAtLeast(0L)
                        memoryStats.text = "Freed: ${GameOptimizer.formatBytes(freedSoFar)}"
                    }
                }
            }

            rotationAnimator.cancel()
            memoryStats.text = "Freed: ${GameOptimizer.formatBytes(result.memoryFreed)}"

            kotlinx.coroutines.delay(800)

            val intent = Intent(this@OptimizingActivity, OptimizationDoneActivity::class.java).apply {
                putExtra("memoryFreed", result.memoryFreed)
                putExtra("appsKilled", result.appsKilled)
                putExtra("cacheCleared", result.cacheCleared)
                putExtra("duration", result.duration)
            }
            startActivity(intent)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}
