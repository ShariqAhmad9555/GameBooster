package com.creations.gamebooster

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

data class GameInfo(
    val packageName: String,
    val appName: String,
    val size: String,
    val isOptimized: Boolean
)

class ManageGamesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_games)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        loadInstalledGames()
    }

    private fun loadInstalledGames() {
        val games = getInstalledGames()
        val containerLayout = findViewById<LinearLayout>(R.id.games_container)
        containerLayout.removeAllViews()

        if (games.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No games found"
                textSize = 16f
                setTextColor(ContextCompat.getColor(this@ManageGamesActivity, R.color.text_secondary))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(16, 16, 16, 16) }
            }
            containerLayout.addView(emptyText)
            return
        }

        for (game in games) {
            val gameView = createGameItemView(game)
            containerLayout.addView(gameView)
        }
    }

    private fun getInstalledGames(): List<GameInfo> {
        val games = mutableListOf<GameInfo>()
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        // Filter games - apps that are not system apps
        for (appInfo in packages) {
            if ((appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0) {
                val appName = pm.getApplicationLabel(appInfo).toString()
                val packageName = appInfo.packageName

                // Skip booster app itself
                if (packageName != packageName) {
                    val size = formatFileSize((appInfo.sourceDir?.let { java.io.File(it).length() } ?: 0L))
                    games.add(GameInfo(packageName, appName, size, false))
                }
            }
        }

        return games.take(5)  // Show top 5 games
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 * 1024 -> "%.1f GB".format(bytes / (1024f * 1024 * 1024))
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024f * 1024))
            bytes >= 1024 -> "%.1f KB".format(bytes / 1024f)
            else -> "$bytes B"
        }
    }

    private fun createGameItemView(game: GameInfo): LinearLayout {
        val itemView = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                80
            ).apply { bottomMargin = 12 }
            orientation = LinearLayout.HORIZONTAL
            background = ContextCompat.getDrawable(this@ManageGamesActivity, R.drawable.card_background)
            setPadding(12, 12, 12, 12)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        // Game Icon
        val icon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(56, 56)
            setImageDrawable(packageManager.getApplicationIcon(game.packageName))
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        itemView.addView(icon)

        // Game Info Container
        val infoContainer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply { marginStart = 12 }
            orientation = LinearLayout.VERTICAL
        }

        val gameName = TextView(this).apply {
            text = game.appName
            textSize = 16f
            setTextColor(ContextCompat.getColor(this@ManageGamesActivity, R.color.text_primary))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        infoContainer.addView(gameName)

        val gameSize = TextView(this).apply {
            text = "${if (game.isOptimized) "Optimized" else "Not Optimized"} • ${game.size}"
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@ManageGamesActivity, R.color.text_secondary))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 4 }
        }
        infoContainer.addView(gameSize)
        itemView.addView(infoContainer)

        // Status Icon
        val statusIcon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(24, 24)
            setImageDrawable(ContextCompat.getDrawable(this@ManageGamesActivity,
                if (game.isOptimized) R.drawable.ic_checkmark else R.drawable.ic_plus))
            setColorFilter(ContextCompat.getColor(this@ManageGamesActivity,
                if (game.isOptimized) R.color.success else R.color.primary))
        }
        itemView.addView(statusIcon)

        return itemView
    }
}
