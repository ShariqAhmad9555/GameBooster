package com.dotcreations.gamebooster

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.dotcreations.gamebooster.databinding.ActivityHomeBinding
import com.dotcreations.gamebooster.databinding.ItemToolCardBinding
import com.dotcreations.gamebooster.feature.analysis.AiAnalysisActivity
import com.dotcreations.gamebooster.feature.boost.UltraBoostActivity
import com.dotcreations.gamebooster.feature.dashboard.DashboardGameAdapter
import com.dotcreations.gamebooster.feature.dashboard.DashboardUiState
import com.dotcreations.gamebooster.feature.dashboard.DashboardViewModel
import com.dotcreations.gamebooster.feature.gamelauncher.GameLauncherActivity
import com.dotcreations.gamebooster.feature.gfx.GfxToolActivity
import com.dotcreations.gamebooster.model.LauncherGame
import com.dotcreations.gamebooster.utils.InstalledAppsHelper
import com.google.android.gms.ads.AdRequest

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var gamesAdapter: DashboardGameAdapter
    private lateinit var inAppUpdateHelper: InAppUpdateHelper

    private val updateLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            inAppUpdateHelper.handleUpdateResult(result.resultCode)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DisplayModeHelper.applyAll(this)
        styleTitle()
        setupTools()
        setupGamesList()
        setupClicks()
        loadBannerAd()
        // Longest dwell screen (~56s) — ensure interstitial + app-open stay warm.
        AdsManager.preloadAll(this)

        inAppUpdateHelper = InAppUpdateHelper(this, updateLauncher)
        inAppUpdateHelper.checkForUpdate()

        viewModel.uiState.observe(this, ::renderState)
    }

    override fun onResume() {
        super.onResume()
        DisplayModeHelper.applyAll(this)
        viewModel.startMonitoring()
        viewModel.refreshGames()
        // Re-warm ads if a previous screen consumed the preloaded interstitial.
        AdsManager.preloadAll(this)
        if (::inAppUpdateHelper.isInitialized) {
            inAppUpdateHelper.onResume()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopMonitoring()
    }

    override fun onDestroy() {
        if (::inAppUpdateHelper.isInitialized) {
            inAppUpdateHelper.unregister()
        }
        super.onDestroy()
    }

    private fun styleTitle() {
        binding.tvTitle.text = getString(R.string.home_title)
    }

    private fun setupTools() {
        bindTool(
            binding.cardAiAnalysis,
            R.drawable.ic_brain,
            R.drawable.bg_icon_circle_purple,
            R.string.ai_analysis,
            R.string.ai_analysis_sub
        ) { startActivity(Intent(this, AiAnalysisActivity::class.java)) }

        bindTool(
            binding.cardGfxTools,
            R.drawable.ic_gamepad,
            R.drawable.bg_icon_circle_blue,
            R.string.gfx_tools,
            R.string.gfx_tools_sub
        ) { startActivity(Intent(this, GfxToolActivity::class.java)) }

        bindTool(
            binding.cardUltraBoost,
            R.drawable.ic_booster,
            R.drawable.bg_icon_circle_green,
            R.string.ultra_boost,
            R.string.ultra_boost_sub
        ) { startActivity(Intent(this, UltraBoostActivity::class.java)) }

        bindTool(
            binding.cardGameLauncher,
            R.drawable.ic_gamepad_orange,
            R.drawable.bg_icon_circle_orange,
            R.string.game_launcher,
            R.string.game_launcher_sub
        ) { startActivity(Intent(this, GameLauncherActivity::class.java)) }
    }

    private fun bindTool(
        card: ItemToolCardBinding,
        icon: Int,
        bg: Int,
        title: Int,
        subtitle: Int,
        onClick: () -> Unit
    ) {
        card.imgToolIcon.setImageResource(icon)
        card.iconBg.setBackgroundResource(bg)
        card.tvToolTitle.setText(title)
        card.tvToolSubtitle.setText(subtitle)
        card.rootToolCard.setOnClickListener {
            it.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                onClick()
            }.start()
        }
    }

    private fun setupGamesList() {
        gamesAdapter = DashboardGameAdapter(
            onGameClick = { game ->
                if (!InstalledAppsHelper.launchApp(this, game.packageName)) {
                    Toast.makeText(this, "Game unavailable", Toast.LENGTH_SHORT).show()
                }
            },
            onAddClick = {
                startActivity(
                    Intent(this, GameLauncherActivity::class.java)
                        .putExtra(GameLauncherActivity.EXTRA_OPEN_ADD, true)
                )
            }
        )
        binding.rvGames.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvGames.adapter = gamesAdapter
    }

    private fun setupClicks() {
        binding.btnMenu.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnNotifications.setOnClickListener {
            Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        }
        binding.btnAiAnalysisHero.setOnClickListener {
            startActivity(Intent(this, AiAnalysisActivity::class.java))
        }
        binding.btnViewAllGames.setOnClickListener {
            startActivity(Intent(this, GameLauncherActivity::class.java))
        }
    }

    private fun loadBannerAd() {
        if (!Constants.ADS_SHOW_ADS || !Constants.ADS_ADMOB_ONLY) return
        if (Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID.isEmpty()) return

        val adRequest = AdRequest.Builder().build()
        AndroidAdsHandler.loadAdMobAdaptiveBannerAd(
            this,
            binding.admobAdaptiveBanner,
            60,
            Constants.ADMOB_MAIN_ADAPTIVE_BANNER_ID,
            adRequest
        )
    }

    private fun renderState(state: DashboardUiState) {
        val stats = state.stats ?: return

        ObjectAnimator.ofInt(
            binding.progressPerformance,
            "progress",
            binding.progressPerformance.progress,
            stats.performancePercent
        ).apply {
            duration = 500
            start()
        }
        binding.tvPerformancePercent.text = "${stats.performancePercent}%"
        binding.tvPerformanceStatus.text = stats.statusLabel
        binding.tvPerformanceStatus.setTextColor(
            if (stats.statusGood) ContextCompat.getColor(this, R.color.primary)
            else ContextCompat.getColor(this, R.color.warning)
        )
        binding.tvPerformanceMessage.text = getString(R.string.device_status_ai_message)

        binding.tvPingValue.text =
            if (state.ping.latencyMs >= 0) "${state.ping.latencyMs} ms" else "-- ms"
        binding.tvPingStatus.text = state.ping.label
        binding.tvPingStatus.setTextColor(state.ping.color)

        binding.tvRamValue.text = "${stats.ramPercent}%"
        binding.tvRamDetail.text =
            "${DeviceStatsMonitor.formatGb(stats.ramUsedBytes)} / ${DeviceStatsMonitor.formatGb(stats.ramTotalBytes)}"

        binding.tvBatteryValue.text = "${stats.batteryPercent}%"
        binding.tvBatteryStatus.text = stats.batteryStatus
        binding.tvBatteryStatus.setTextColor(stats.batteryStatusColor)

        binding.tvTempValue.text = "${stats.temperatureC}°C"
        binding.tvTempStatus.text = stats.tempStatus
        binding.tvTempStatus.setTextColor(stats.tempStatusColor)

        val displayGames = state.games.take(8).toMutableList()
        displayGames.add(LauncherGame("__add__", "Add Game", isPlaceholder = true))
        gamesAdapter.submitList(displayGames)
    }
}
