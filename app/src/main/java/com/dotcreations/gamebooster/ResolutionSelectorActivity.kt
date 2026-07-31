package com.dotcreations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback

class ResolutionSelectorActivity : AppCompatActivity() {

    private lateinit var res960: TextView
    private lateinit var res1280: TextView
    private lateinit var res1440: TextView
    private lateinit var res1600: TextView
    private lateinit var res1920: TextView
    private lateinit var res2560: TextView

    private var selectedResView: TextView? = null
    private var selectedResValue: Int = 1440

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resolution_selector)

        DisplayModeHelper.applyAll(this)

        res960 = findViewById(R.id.res_960)
        res1280 = findViewById(R.id.res_1280)
        res1440 = findViewById(R.id.res_1440)
        res1600 = findViewById(R.id.res_1600)
        res1920 = findViewById(R.id.res_1920)
        res2560 = findViewById(R.id.res_2560)

        selectedResValue = AppPreferences.getSelectedResolution(this)
        val resMap = mapOf(
            960 to res960,
            1280 to res1280,
            1440 to res1440,
            1600 to res1600,
            1920 to res1920,
            2560 to res2560
        )
        selectResolution(resMap[selectedResValue] ?: res1440, selectedResValue)

        Utils.Load_AdmobInters(
            this@ResolutionSelectorActivity,
            Constants.ADMOB_MAIN_INTERSTITIAL_AD_ID,
            null as Runnable?
        )

        findViewById<ImageView>(R.id.btn_back).setOnClickListener { finish() }

        findViewById<Button>(R.id.btn_next).setOnClickListener {
            AppPreferences.setSelectedResolution(this, selectedResValue)
            proceedToOptimize()
        }

        listOf(
            res960 to 960, res1280 to 1280, res1440 to 1440,
            res1600 to 1600, res1920 to 1920, res2560 to 2560
        ).forEach { (tv, value) ->
            tv.setOnClickListener { selectResolution(tv, value) }
        }
    }

    private fun proceedToOptimize() {
        if (Utils.mInterstitialAd != null) {
            Utils.mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d("TAG", "The ad was dismissed.")
                    Utils.mInterstitialAd = null
                    startOptimizing()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.d("TAG", "The ad failed to show.")
                    startOptimizing()
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d("TAG", "The ad was shown.")
                    Utils.mInterstitialAd = null
                }
            }
            Utils.mInterstitialAd?.show(this)
        } else {
            startOptimizing()
        }
    }

    private fun startOptimizing() {
        startActivity(Intent(this, OptimizingActivity::class.java))
        finish()
    }

    private fun selectResolution(tv: TextView, value: Int) {
        selectedResView?.let { unselect(it) }
        select(tv)
        selectedResView = tv
        selectedResValue = value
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
