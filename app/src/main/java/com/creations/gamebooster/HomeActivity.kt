package com.creations.gamebooster

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetAddress


class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        startPingMonitor() // add this line
//
        // Animate CPU usage
        val cpuProgress = findViewById<ProgressBar>(R.id.progress_cpu)
        val cpuText = findViewById<TextView>(R.id.text_cpu_percentage)
        animateProgress(cpuProgress, cpuText, 28)

        // Animate Memory usage
        val memoryProgress = findViewById<ProgressBar>(R.id.progress_memory)
        val memoryText = findViewById<TextView>(R.id.text_memory_percentage)
        animateProgress(memoryProgress, memoryText, 62)

        // Animate Temperature
        val tempProgress = findViewById<ProgressBar>(R.id.progress_temp)
        val tempText = findViewById<TextView>(R.id.text_temp_percentage)
        animateProgress(tempProgress, tempText, 45)

        // Animate Storage
        val storageProgress = findViewById<ProgressBar>(R.id.progress_storage)
        val storageText = findViewById<TextView>(R.id.text_storage_percentage)
        val btn_settings = findViewById<ImageView>(R.id.btn_settings)
        animateProgress(storageProgress, storageText, 78)

        // Button listeners
        /*findViewById<Button>(R.id.btn_optimize).setOnClickListener {
            startActivity(Intent(this, OptimizeActivity::class.java))
        }*/

        findViewById<Button>(R.id.btn_ultra_boost).setOnClickListener {
            startActivity(Intent(this, UltraBoostActivity::class.java))
        }

        findViewById<Button>(R.id.btn_gfx_tool).setOnClickListener {
            startActivity(Intent(this, GfxToolActivity::class.java))
        }

        findViewById<Button>(R.id.btn_manage_games).setOnClickListener {
            startActivity(Intent(this, ManageGamesActivity::class.java))
        }
        // ImageView settings listeners
        btn_settings.setOnClickListener(View.OnClickListener { // Action here
            startActivity(Intent(this, SettingsActivity::class.java))        })

       /* findViewById<Button>(R.id.btn_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }*/
    }
    private fun startPingMonitor() {
        CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                val ping = measurePing()
                withContext(Dispatchers.Main) {
                    findViewById<TextView>(R.id.tv_ping).text = if (ping >= 0) "${ping} ms" else "-- ms"
                }
                delay(3000) // update every 3 seconds
            }
        }
    }

    private fun measurePing(): Long {
        return try {
            val start = System.currentTimeMillis()
            val reachable = InetAddress.getByName("8.8.8.8").isReachable(2000)
            val end = System.currentTimeMillis()
            if (reachable) end - start else -1L
        } catch (e: Exception) {
            -1L
        }
    }
    private fun animateProgress(progressBar: ProgressBar, textView: TextView, targetProgress: Int) {
        val animator = ObjectAnimator.ofInt(progressBar, "progress", 0, targetProgress)
        animator.duration = 1500
        animator.start()

        Handler(Looper.getMainLooper()).post(object : Runnable {
            var currentValue = 0
            override fun run() {
                if (currentValue < targetProgress) {
                    currentValue++
                    textView.text = "$currentValue%"
                    Handler(Looper.getMainLooper()).postDelayed(this, 15)
                }
            }
        })
    }
}
