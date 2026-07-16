package com.creations.gamebooster

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.creations.gamebooster.models.OptimizationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OptimizingActivity : AppCompatActivity() {

    private var optimizationResult: OptimizationResult? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimizing)

        val rocketIcon = findViewById<ImageView>(R.id.rocket_icon)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)
        val progressPercentage = findViewById<TextView>(R.id.progress_percentage)
        val progressMessage = findViewById<TextView>(R.id.progress_message)
        val memoryStats = findViewById<TextView>(R.id.memory_stats)

        // Start rotation animation
        val rotationAnimator = ObjectAnimator.ofFloat(rocketIcon, "rotation", 0f, 360f).apply {
            duration = 1500
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        rotationAnimator.start()

        // Start optimization on background thread
        lifecycleScope.launch(Dispatchers.Default) {
            val result = GameOptimizer.optimizeGame(this@OptimizingActivity, "com.creations.game") { message, percentage ->
                // Update UI on main thread
                runOnUiThread {
                    progressBar.progress = percentage
                    progressPercentage.text = "$percentage%"
                    progressMessage.text = message

                    // Update memory freed estimate
                    val estimatedFreed = (percentage / 100f * 500).toInt() // Rough estimate
                    memoryStats.text = "Freed: ~$estimatedFreed MB"
                }
            }

            optimizationResult = result

            // Auto-transition to OptimizationDoneActivity after 1 second
            Thread.sleep(1000)
            runOnUiThread {
                rotationAnimator.cancel()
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
}
