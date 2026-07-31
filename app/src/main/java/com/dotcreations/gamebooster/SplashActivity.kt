package com.dotcreations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        DisplayModeHelper.applyAll(this)

        // Auto optimization on launch when enabled
        if (AppPreferences.isAutoOptimizationEnabled(this) ||
            AppPreferences.isAutoGameBoosterEnabled(this)
        ) {
            Thread {
                try {
                    GameOptimizer.optimizeGame(this) { _, _ -> }
                } catch (_: Exception) { }
            }.start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }, 2500)
    }
}
