package com.dotcreations.gamebooster

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

data class GameInfo(
    val packageName: String,
    val appName: String,
    val size: String,
    val isOptimized: Boolean
)

class ManageGamesActivity : AppCompatActivity() {

    private val optimizedPrefs by lazy {
        getSharedPreferences("optimized_games", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_games)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener { finish() }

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
            containerLayout.addView(createGameItemView(game))
        }
    }

    private fun getInstalledGames(): List<GameInfo> {
        val games = mutableListOf<GameInfo>()
        val pm = packageManager
        val self = packageName

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val seen = HashSet<String>()
        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == self || !seen.add(pkg)) continue

            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) continue

                val isGame = try {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        appInfo.category == ApplicationInfo.CATEGORY_GAME
                    } else false
                } catch (_: Exception) {
                    false
                } || looksLikeGame(pkg, pm.getApplicationLabel(appInfo).toString())

                // Include games primarily; if few games, also show top user apps later
                if (!isGame) continue

                val appName = pm.getApplicationLabel(appInfo).toString()
                val size = formatFileSize(appInfo.sourceDir?.let { java.io.File(it).length() } ?: 0L)
                val optimized = optimizedPrefs.getBoolean(pkg, false)
                games.add(GameInfo(pkg, appName, size, optimized))
            } catch (_: Exception) {
                // skip
            }
        }

        // Fallback: if no categorized games, show recent user-installed launchable apps
        if (games.isEmpty()) {
            for (info in resolveInfos.take(40)) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == self) continue
                try {
                    val appInfo = pm.getApplicationInfo(pkg, 0)
                    if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) continue
                    val appName = pm.getApplicationLabel(appInfo).toString()
                    val size = formatFileSize(appInfo.sourceDir?.let { java.io.File(it).length() } ?: 0L)
                    games.add(GameInfo(pkg, appName, size, optimizedPrefs.getBoolean(pkg, false)))
                } catch (_: Exception) { }
            }
        }

        return games.sortedBy { it.appName.lowercase() }.distinctBy { it.packageName }.take(30)
    }

    private fun looksLikeGame(packageName: String, label: String): Boolean {
        val p = packageName.lowercase()
        val n = label.lowercase()
        val keywords = listOf(
            "game", "play", "pubg", "freefire", "cod", "mlbb", "genshin",
            "roblox", "minecraft", "fortnite", "clash", "brawl", "asphalt",
            "honor", "mobilelegends", "garena", "tencent"
        )
        return keywords.any { p.contains(it) || n.contains(it) }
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
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 }
            orientation = LinearLayout.HORIZONTAL
            background = ContextCompat.getDrawable(this@ManageGamesActivity, R.drawable.card_background)
            setPadding(12, 12, 12, 12)
            gravity = android.view.Gravity.CENTER_VERTICAL
            minimumHeight = 80
        }

        val icon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(56, 56)
            try {
                setImageDrawable(packageManager.getApplicationIcon(game.packageName))
            } catch (_: Exception) { }
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        itemView.addView(icon)

        val infoContainer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                .apply { marginStart = 12 }
            orientation = LinearLayout.VERTICAL
        }

        infoContainer.addView(TextView(this).apply {
            text = game.appName
            textSize = 16f
            setTextColor(ContextCompat.getColor(this@ManageGamesActivity, R.color.text_primary))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        infoContainer.addView(TextView(this).apply {
            text = "${if (game.isOptimized) "Optimized" else "Not Optimized"} • ${game.size}"
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@ManageGamesActivity, R.color.text_secondary))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 4 }
        })
        itemView.addView(infoContainer)

        itemView.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(24, 24)
            setImageDrawable(
                ContextCompat.getDrawable(
                    this@ManageGamesActivity,
                    if (game.isOptimized) R.drawable.ic_checkmark else R.drawable.ic_plus
                )
            )
            setColorFilter(
                ContextCompat.getColor(
                    this@ManageGamesActivity,
                    if (game.isOptimized) R.color.success else R.color.primary
                )
            )
        })

        itemView.setOnClickListener {
            optimizedPrefs.edit().putBoolean(game.packageName, true).apply()
            startActivity(Intent(this, OptimizingActivity::class.java))
        }

        return itemView
    }
}
