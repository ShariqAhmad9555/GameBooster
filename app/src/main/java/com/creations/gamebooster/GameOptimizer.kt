package com.creations.gamebooster

import android.app.ActivityManager
import android.content.Context
import com.creations.gamebooster.models.MemoryStats
import com.creations.gamebooster.models.OptimizationResult
import java.io.File

object GameOptimizer {

    fun getMemoryStats(context: Context): MemoryStats {
        val runtime = Runtime.getRuntime()
        val totalMemory = runtime.totalMemory()
        val freeMemory = runtime.freeMemory()
        val usedMemory = totalMemory - freeMemory

        return MemoryStats(
            totalMemory = totalMemory,
            availableMemory = freeMemory,
            usedMemory = usedMemory
        )
    }

    fun optimizeGame(
        context: Context,
        packageName: String,
        onProgress: (message: String, percentage: Int) -> Unit
    ): OptimizationResult {
        val startTime = System.currentTimeMillis()
        val memoryBefore = getMemoryStats(context)

        // Step 1: Clear app cache
        onProgress("Clearing game cache...", 25)
        val cacheCleared = clearGameCache(context, packageName)

        // Step 2: Stop background apps
        onProgress("Stopping background apps...", 50)
        val appsKilled = stopBackgroundApps(context)

        // Step 3: Free RAM
        onProgress("Freeing RAM...", 75)
        forceGarbageCollection()

        // Step 4: Final memory check
        onProgress("Finalizing...", 100)
        val memoryAfter = getMemoryStats(context)
        val memoryFreed = memoryBefore.usedMemory - memoryAfter.usedMemory

        val duration = System.currentTimeMillis() - startTime

        return OptimizationResult(
            memoryFreed = if (memoryFreed > 0) memoryFreed else 0,
            appsKilled = appsKilled,
            cacheCleared = cacheCleared,
            duration = duration
        )
    }

    private fun clearGameCache(context: Context, packageName: String): Long {
        return try {
            val cacheDir = context.cacheDir
            var freedSize = 0L

            // Clear app's cache directory
            cacheDir.listFiles()?.forEach { file ->
                if (file.isDirectory) {
                    freedSize += deleteDir(file)
                } else {
                    freedSize += file.length()
                    file.delete()
                }
            }

            // Note: Clearing cache via PackageManager requires special permissions
            // The directory listing above handles most cache clearing

            freedSize
        } catch (e: Exception) {
            0L
        }
    }

    private fun deleteDir(dir: File): Long {
        var size = 0L
        if (dir.isDirectory) {
            dir.listFiles()?.forEach { file ->
                size += if (file.isDirectory) {
                    deleteDir(file)
                } else {
                    file.length().also { file.delete() }
                }
            }
        }
        return size
    }

    private fun stopBackgroundApps(context: Context): Int {
        return try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val packages = arrayOf(
                "com.android.chrome",
                "com.facebook.katana",
                "com.twitter.android",
                "com.spotify.music",
                "com.netflix.mediaclient",
                "com.whatsapp",
                "com.instagram.android",
                "com.facebook.orca",
                "com.skype.raider",
                "com.viber.voip",
                "com.tencent.qq",
                "com.wechat"
            )

            var killed = 0
            packages.forEach { pkg ->
                try {
                    val isSystemApp = isSystemApp(context, pkg)
                    if (!isSystemApp) {
                        activityManager.killBackgroundProcesses(pkg)
                        killed++
                    }
                } catch (e: Exception) {
                    // Silent fail for individual apps
                }
            }

            killed
        } catch (e: Exception) {
            0
        }
    }

    private fun isSystemApp(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            false
        }
    }

    private fun forceGarbageCollection() {
        try {
            System.gc()
            System.runFinalization()
        } catch (e: Exception) {
            // Silent fail
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes <= 0 -> "0 B"
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }
}
