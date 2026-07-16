package com.creations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class ResolutionSelectorActivity : AppCompatActivity() {

    // Resolution TextViews — matched to XML IDs
    private lateinit var res960: TextView
    private lateinit var res1280: TextView
    private lateinit var res1440: TextView
    private lateinit var res1600: TextView
    private lateinit var res1920: TextView
    private lateinit var res2560: TextView

    // Track currently selected
    private var selectedResView: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resolution_selector)

        // --- Find all views directly by XML ID ---
        res960  = findViewById(R.id.res_960)
        res1280 = findViewById(R.id.res_1280)
        res1440 = findViewById(R.id.res_1440)
        res1600 = findViewById(R.id.res_1600)
        res1920 = findViewById(R.id.res_1920)
        res2560 = findViewById(R.id.res_2560)

        // Default selected = 1440 (matches screenshot)
        selectResolution(res1440)

        // Back button
        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // Next button
        findViewById<Button>(R.id.btn_next).setOnClickListener {
            // Navigate to Optimizing screen
            startActivity(Intent(this, OptimizingActivity::class.java))
            finish()
        }

        // Resolution click listeners
        val resList = listOf(res960, res1280, res1440, res1600, res1920, res2560)
        resList.forEach { tv ->
            tv.setOnClickListener { selectResolution(tv) }
        }
    }

    private fun selectResolution(tv: TextView) {
        // Unselect previous
        selectedResView?.let { unselect(it) }
        // Select new
        select(tv)
        selectedResView = tv
    }

    private fun select(tv: TextView) {
        tv.setBackgroundResource(R.drawable.selector_item_selected)
        tv.setTextColor(ContextCompat.getColor(this, R.color.white))
    }

    private fun unselect(tv: TextView) {
        tv.setBackgroundResource(R.drawable.selector_border)
        tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
    }
}