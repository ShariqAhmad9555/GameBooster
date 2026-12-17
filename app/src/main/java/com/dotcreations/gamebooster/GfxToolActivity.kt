package com.dotcreations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdRequest

class GfxToolActivity : AppCompatActivity() {

    private lateinit var fps30: TextView
    private lateinit var fps40: TextView
    private lateinit var fps90: TextView
    private lateinit var fps120: TextView
    private lateinit var fps144: TextView

    private lateinit var graphicsSmooth: TextView
    private lateinit var graphicsHD: TextView
    private lateinit var graphicsUltraHD: TextView

    private var selectedFpsView: TextView? = null
    private var selectedGraphicsView: TextView? = null
    private var selectedFpsValue: Int = 90
    private var selectedGraphicsValue: String = "HD"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gfx_tool)

        DisplayModeHelper.applyAll(this)

        fps30 = findViewById(R.id.fps_30)
        fps40 = findViewById(R.id.fps_40)
        fps90 = findViewById(R.id.fps_90)
        fps120 = findViewById(R.id.fps_120)
        fps144 = findViewById(R.id.fps_144)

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

        graphicsSmooth = findViewById(R.id.graphics_smooth)
        graphicsHD = findViewById(R.id.graphics_hd)
        graphicsUltraHD = findViewById(R.id.graphics_ultrahd)

        // Restore saved selections
        selectedFpsValue = AppPreferences.getSelectedFps(this)
        selectedGraphicsValue = AppPreferences.getSelectedGraphics(this)

        val fpsMap = mapOf(
            30 to fps30,
            40 to fps40,
            90 to fps90,
            120 to fps120,
            144 to fps144
        )
        selectFps(fpsMap[selectedFpsValue] ?: fps90, selectedFpsValue)

        when (selectedGraphicsValue) {
            "Smooth" -> selectGraphics(graphicsSmooth, "Smooth")
            "Ultra HD" -> selectGraphics(graphicsUltraHD, "Ultra HD")
            else -> selectGraphics(graphicsHD, "HD")
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener { finish() }

        findViewById<android.widget.Button>(R.id.btn_next).setOnClickListener {
            AppPreferences.setSelectedFps(this, selectedFpsValue)
            AppPreferences.setSelectedGraphics(this, selectedGraphicsValue)
            // Apply preferred display refresh rate to this app immediately
            DisplayModeHelper.applyPreferredRefreshRate(this)
            startActivity(Intent(this, ResolutionSelectorActivity::class.java))
            finish()
        }

        fps30.setOnClickListener { selectFps(fps30, 30) }
        fps40.setOnClickListener { selectFps(fps40, 40) }
        fps90.setOnClickListener { selectFps(fps90, 90) }
        fps120.setOnClickListener { selectFps(fps120, 120) }
        fps144.setOnClickListener { selectFps(fps144, 144) }

        graphicsSmooth.setOnClickListener { selectGraphics(graphicsSmooth, "Smooth") }
        graphicsHD.setOnClickListener { selectGraphics(graphicsHD, "HD") }
        graphicsUltraHD.setOnClickListener { selectGraphics(graphicsUltraHD, "Ultra HD") }
    }

    private fun selectFps(tv: TextView, value: Int) {
        selectedFpsView?.let { unselect(it) }
        select(tv)
        selectedFpsView = tv
        selectedFpsValue = value
    }

    private fun selectGraphics(tv: TextView, value: String) {
        selectedGraphicsView?.let { unselect(it) }
        select(tv)
        selectedGraphicsView = tv
        selectedGraphicsValue = value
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
