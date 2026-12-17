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
        brightness.isChecked = AppPreferences.isBrightnessBoostEnabled(this)
        brightness.setOnCheckedChangeListener { _, checked ->
            AppPreferences.setBrightnessBoostEnabled(this, checked)
            DisplayModeHelper.applyBrightnessBoost(this)
        }
    }
}
