package com.dotcreations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class UltraBoostActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ultra_boost)

        DisplayModeHelper.applyAll(this)

        val tvPercent = findViewById<TextView>(R.id.tv_memory_freed_percent)
        val tvBytes = findViewById<TextView>(R.id.tv_memory_freed_bytes)
        refreshMemoryCard(tvPercent, tvBytes)

        findViewById<TextView>(R.id.btn_reset_memory).setOnClickListener {
            AppPreferences.setLastMemoryFreed(this, 0, 0L)
            refreshMemoryCard(tvPercent, tvBytes)
        }

        findViewById<Button>(R.id.btnBoostNow).setOnClickListener {
            startActivity(Intent(this, OptimizingActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshMemoryCard(
            findViewById(R.id.tv_memory_freed_percent),
            findViewById(R.id.tv_memory_freed_bytes)
        )
    }

    private fun refreshMemoryCard(tvPercent: TextView, tvBytes: TextView) {
        val percent = AppPreferences.getLastMemoryFreedPercent(this)
        val bytes = AppPreferences.getLastMemoryFreedBytes(this)
        tvPercent.text = "$percent%"
        tvBytes.text = if (bytes > 0) GameOptimizer.formatBytes(bytes) else "Tap Run Cleanup"
    }
}
