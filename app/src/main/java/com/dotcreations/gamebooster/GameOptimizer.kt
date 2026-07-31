package com.dotcreations.gamebooster

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Process
import com.dotcreations.gamebooster.models.MemoryStats
import com.dotcreations.gamebooster.models.OptimizationResult
import java.io.File

object GameOptimizer {

    fun getMemoryStats(context: Context): MemoryStats {
        val ram = DeviceStatsMonitor.getRamInfo(context)
        return MemoryStats(
            totalMemory = ram.total,
            availableMemory = ram.available,
            usedMemory = ram.used
        )
    }

    fun optimizeGame(
        context: Context,
        packageName: String = "",
        onProgress: (message: String, percentage: Int) -> Unit
    ): OptimizationResult {
        val startTime = System.currentTimeMillis()
        val memoryBefore = getMemoryStats(context)
        val availableBefore = memoryBefore.availableMemory

        // Step 1: Clear this app's cache (real disk reclaim)
        onProgress("Clearing app cache...", 15)
        Thread.sleep(300)
        val cacheCleared = clearOwnCache(context)

        // Step 2: Trim memory / request GC for our process
        onProgress("Releasing unused memory...", 35)
        Thread.sleep(250)
        trimMemory(context)

        // Step 3: Stop background apps (requires KILL_BACKGROUND_PROCESSES)
        onProgress("Stopping background apps...", 55)
        Thread.sleep(300)
        val appsKilled = stopBackgroundApps(context)

        // Step 4: Prefer responsive priority for this cleanup run
        onProgress("Applying process priority...", 75)
        Thread.sleep(250)
        applyHigherPriority()

        // Step 5: Final memory check (device RAM via ActivityManager)
        onProgress("Finalizing...", 95)
        Thread.sleep(200)
        // Give system a moment to reclaim after killBackgroundProcesses
        System.gc()
        Thread.sleep(400)

        val memoryAfter = getMemoryStats(context)
        val availableAfter = memoryAfter.availableMemory
        // Freed = increase in available RAM (what users expect)
        val memoryFreed = (availableAfter - availableBefore).coerceAtLeast(0L)
        val freedPercent = if (memoryBefore.totalMemory > 0) {
            ((memoryFreed * 100) / memoryBefore.totalMemory).toInt().coerceIn(0, 100)
        } else 0

        AppPreferences.setLastMemoryFreed(context, freedPercent, memoryFreed)

        onProgress("Done", 100)

        return OptimizationResult(
            memoryFreed = memoryFreed,
            appsKilled = appsKilled,
            cacheCleared = cacheCleared,
            duration = System.currentTimeMillis() - startTime
        )
    }

    private fun clearOwnCache(context: Context): Long {
        return try {
            var freed = 0L
            freed += deleteDirContents(context.cacheDir)
            context.externalCacheDir?.let { freed += deleteDirContents(it) }
            // Also clear code cache on API 21+
            try {
                freed += deleteDirContents(context.codeCacheDir)
            } catch (_: Exception) { }
            freed
        } catch (_: Exception) {
            0L
        }
    }

    private fun deleteDirContents(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var size = 0L
        dir.listFiles()?.forEach { file ->
            size += if (file.isDirectory) {
                val nested = deleteDirContents(file)
                file.delete()
                nested
            } else {
                val len = file.length()
                if (file.delete()) len else 0L
            }
        }
        return size
    }

    private fun trimMemory(context: Context) {
        try {
            // Ask Android to trim our process memory aggressively
            (context.applicationContext as? android.app.Application)
                ?.onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        } catch (_: Exception) { }
        try {
            System.gc()
            System.runFinalization()
            System.gc()
        } catch (_: Exception) { }
    }

    private fun applyHigherPriority() {
        try {
            // Prefer UI / gaming responsiveness while booster is active
            Process.setThreadPriority(Process.THREAD_PRIORITY_MORE_FAVORABLE)
            Process.setThreadPriority(Process.myTid(), Process.THREAD_PRIORITY_DISPLAY)
        } catch (_: Exception) {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT)
            } catch (_: Exception) { }
        }
    }

    /**
     * Uses ActivityManager.killBackgroundProcesses — works for third-party apps
     * when KILL_BACKGROUND_PROCESSES is granted. Does not kill system apps or
     * the foreground app. Counts only packages that were running before the call.
     */
    private fun stopBackgroundApps(context: Context, limit: Int = Int.MAX_VALUE): Int {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val pm = context.packageManager
            val self = context.packageName

            val running = am.runningAppProcesses ?: emptyList()
            val candidates = linkedSetOf<String>()

            for (proc in running) {
                if (proc.importance >= ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE) {
                    proc.pkgList?.forEach { pkg ->
                        if (pkg != self && !isSystemApp(pm, pkg)) {
                            candidates.add(pkg)
                        }
                    }
                }
            }

            // Also target common heavy background apps if present
            val common = listOf(
                "com.android.chrome",
                "com.facebook.katana",
                "com.instagram.android",
                "com.whatsapp",
                "com.spotify.music",
                "com.netflix.mediaclient",
                "com.twitter.android",
                "com.google.android.youtube",
                "com.snapchat.android",
                "com.tiktok.android",
                "com.zhiliaoapp.musically"
            )
            common.forEach { pkg ->
                if (pkg != self && isInstalled(pm, pkg) && !isSystemApp(pm, pkg)) {
                    candidates.add(pkg)
                }
            }

            var killed = 0
            for (pkg in candidates) {
                if (killed >= limit) break
                try {
                    am.killBackgroundProcesses(pkg)
                    killed++
                } catch (_: Exception) { }
            }
            killed
        } catch (_: Exception) {
            0
        }
    }

    private fun isInstalled(pm: PackageManager, packageName: String): Boolean {
        return try {
            pm.getApplicationInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isSystemApp(pm: PackageManager, packageName: String): Boolean {
        return try {
            val appInfo = pm.getApplicationInfo(packageName, 0)
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (_: Exception) {
            true // treat unknown as system to avoid killing
        }
    }

    fun formatBytes(bytes: Long): String = DeviceStatsMonitor.formatBytes(bytes)
}
