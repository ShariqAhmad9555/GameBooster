package com.creations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class GfxToolActivity : AppCompatActivity() {

    // FPS TextViews — matched to XML IDs
    private lateinit var fps30: TextView
    private lateinit var fps40: TextView
    private lateinit var fps90: TextView
    private lateinit var fps120: TextView
    private lateinit var fps144: TextView

    // Graphics TextViews — matched to XML IDs
    private lateinit var graphicsSmooth: TextView
    private lateinit var graphicsHD: TextView
    private lateinit var graphicsUltraHD: TextView

    // Track currently selected
    private var selectedFpsView: TextView? = null
    private var selectedGraphicsView: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gfx_tool)

        // --- Find all views directly by XML ID ---
        fps30       = findViewById(R.id.fps_30)
        fps40       = findViewById(R.id.fps_40)
        fps90       = findViewById(R.id.fps_90)
        fps120      = findViewById(R.id.fps_120)
        fps144      = findViewById(R.id.fps_144)

        graphicsSmooth  = findViewById(R.id.graphics_smooth)
        graphicsHD      = findViewById(R.id.graphics_hd)
        graphicsUltraHD = findViewById(R.id.graphics_ultrahd)

        // Set defaults
        selectFps(fps90)
        selectGraphics(graphicsHD)

        // Back button
        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // Next button
        findViewById<android.widget.Button>(R.id.btn_next).setOnClickListener {
            startActivity(Intent(this, ResolutionSelectorActivity::class.java))
            finish()
        }

        // FPS click listeners
        val fpsList = listOf(fps30, fps40, fps90, fps120, fps144)
        fpsList.forEach { tv ->
            tv.setOnClickListener { selectFps(tv) }
        }

        // Graphics click listeners
        val graphicsList = listOf(graphicsSmooth, graphicsHD, graphicsUltraHD)
        graphicsList.forEach { tv ->
            tv.setOnClickListener { selectGraphics(tv) }
        }
    }

    private fun selectFps(tv: TextView) {
        // Reset previous
        selectedFpsView?.let { unselect(it) }
        // Select new
        select(tv)
        selectedFpsView = tv
    }

    private fun selectGraphics(tv: TextView) {
        // Reset previous
        selectedGraphicsView?.let { unselect(it) }
        // Select new
        select(tv)
        selectedGraphicsView = tv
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