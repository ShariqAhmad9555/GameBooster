package com.dotcreations.gamebooster

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dotcreations.gamebooster.databinding.ActivitySplashBinding
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())
    private val startedAt = SystemClock.elapsedRealtime()
    private var navigated = false
    private var leaving = false
    private var adsFailed = false
    private var adsGiveUp = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DisplayModeHelper.applyAll(this)
        styleBrandTitle()
        playEnterAnimation()
        fetchRemoteConfig()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun fetchRemoteConfig() {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60)
                .build()
        )
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    applyRemoteConfig(remoteConfig)
                } else {
                    Log.e(TAG, "Remote config fetch failed: ", task.exception)
                    // Still apply cached/default values so ads can use fallback IDs.
                    applyRemoteConfig(remoteConfig)
                }
            }
    }

    private fun applyRemoteConfig(remoteConfig: FirebaseRemoteConfig) {
        Constants.ADMOB_AD_ID = remoteConfig.getString("ADMOB_AD_ID")

        try {
            val applicationInfo = packageManager.getApplicationInfo(
                packageName,
                PackageManager.GET_META_DATA
            )
            val currentAdId =
                applicationInfo.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")
            Log.d(TAG, "Original AdMob ID in manifest: $currentAdId")
            Log.d(TAG, "New AdMob ID from Remote Config: ${Constants.ADMOB_AD_ID}")
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e(TAG, "Error loading meta-data: ${e.message}")
        } catch (e: NullPointerException) {
            Log.e(TAG, "Error loading meta-data: ${e.message}")
        }

        Constants.ADS_SHOW_ADS = remoteConfig.getBoolean("ADS_SHOW_ADS")
        Constants.ADS_ADMOB_ONLY = remoteConfig.getBoolean("ADS_ADMOB_ONLY")
        Constants.ADMOB_APP_OPEN_AD_ID = remoteConfig.getString("ADMOB_APP_OPEN_AD_ID")
        Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID =
            remoteConfig.getString("ADMOB_MAIN_ADAPTIVE_BANNER_ID")
        Constants.ADMOB_MAIN_INTERSTITIAL_AD_ID =
            remoteConfig.getString("ADMOB_MAIN_INTERSTITIAL_AD_ID")

        Log.d(
            TAG,
            "ADS_SHOW_ADS=${Constants.ADS_SHOW_ADS}, ADS_ADMOB_ONLY=${Constants.ADS_ADMOB_ONLY}"
        )

        beginSplashExit()
    }

    private fun beginSplashExit() {
        if (!Constants.ADS_SHOW_ADS || !Constants.ADS_ADMOB_ONLY) {
            runAfterMinSplash { leaveToHome() }
            return
        }

        AdsManager.prepareSplashAds(
            this,
            {
                tryShowSplashAd()
            },
            {
                adsFailed = true
                tryShowSplashAd()
            }
        )
        runAfterMinSplash { tryShowSplashAd() }
        handler.postDelayed({
            adsGiveUp = true
            tryShowSplashAd()
        }, MAX_SPLASH_WAIT_MS)
    }

    private fun tryShowSplashAd() {
        if (navigated || isFinishing) return
        val elapsed = SystemClock.elapsedRealtime() - startedAt
        if (elapsed < MIN_SPLASH_MS) {
            handler.postDelayed({ tryShowSplashAd() }, MIN_SPLASH_MS - elapsed)
            return
        }

        val app = application as App
        when {
            app.isAppOpenAdReady -> {
                navigated = true
                handler.removeCallbacksAndMessages(null)
                app.showSplashAppOpen(this) { leaveToHome() }
            }
            AdsManager.isInterstitialReady() -> {
                navigated = true
                handler.removeCallbacksAndMessages(null)
                AdsManager.showInterstitial(this) { leaveToHome() }
            }
            adsFailed || adsGiveUp -> leaveToHome()
        }
    }

    private fun runAfterMinSplash(block: () -> Unit) {
        val wait = (MIN_SPLASH_MS - (SystemClock.elapsedRealtime() - startedAt)).coerceAtLeast(0L)
        handler.postDelayed(block, wait)
    }

    private fun leaveToHome() {
        if (leaving || isFinishing) return
        leaving = true
        navigated = true
        handler.removeCallbacksAndMessages(null)
        playExitAnimation {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }

    private fun styleBrandTitle() {
        val full = getString(R.string.splash_brand)
        val spannable = SpannableString(full)
        val boosterStart = full.indexOf("BOOSTER")
        if (boosterStart >= 0) {
            spannable.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary)),
                boosterStart,
                full.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.splashTitle.text = spannable
    }

    private fun playEnterAnimation() {
        binding.splashContent.alpha = 0f
        binding.splashContent.scaleX = 0.92f
        binding.splashContent.scaleY = 0.92f
        binding.splashContent.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(450)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun playExitAnimation(onEnd: () -> Unit) {
        binding.splashRoot.animate()
            .alpha(0f)
            .setDuration(280)
            .withEndAction(onEnd)
            .start()
    }

    companion object {
        private const val TAG = "App"
        private const val MIN_SPLASH_MS = 1500L
        private const val MAX_SPLASH_WAIT_MS = 12000L
    }
}
