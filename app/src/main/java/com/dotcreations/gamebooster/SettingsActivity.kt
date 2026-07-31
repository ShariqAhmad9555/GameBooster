package com.dotcreations.gamebooster

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        DisplayModeHelper.applyAll(this)

        val brightness = findViewById<SwitchCompat>(R.id.switch_brightness_boost)
        val highPerf = findViewById<SwitchCompat>(R.id.switch_high_performance)
        val autoOpt = findViewById<SwitchCompat>(R.id.switch_auto_optimization)

        brightness.isChecked = AppPreferences.isBrightnessBoostEnabled(this)
        highPerf.isChecked = AppPreferences.isHighPerformanceEnabled(this)
        autoOpt.isChecked = AppPreferences.isAutoOptimizationEnabled(this)

        brightness.setOnCheckedChangeListener { _, checked ->
            AppPreferences.setBrightnessBoostEnabled(this, checked)
            DisplayModeHelper.applyBrightnessBoost(this)
        }

        highPerf.setOnCheckedChangeListener { _, checked ->
            AppPreferences.setHighPerformanceEnabled(this, checked)
            DisplayModeHelper.applyHighPerformanceWindowFlags(this)
            if (checked) {
                AppPreferences.setHigherPriorityEnabled(this, true)
            }
        }

        autoOpt.setOnCheckedChangeListener { _, checked ->
            AppPreferences.setAutoOptimizationEnabled(this, checked)
            AppPreferences.setAutoGameBoosterEnabled(this, checked)
        }
    }
}
