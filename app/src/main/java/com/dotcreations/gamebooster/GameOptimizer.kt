package com.dotcreations.gamebooster

import android.content.Context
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

        // Step 3: Read current device memory usage
        onProgress("Checking memory usage...", 55)
        Thread.sleep(300)
        getMemoryStats(context)

        // Step 4: Prefer responsive priority for this cleanup run
        onProgress("Applying process priority...", 75)
        Thread.sleep(250)
        applyHigherPriority()

        // Step 5: Final memory check (device RAM via ActivityManager)
        onProgress("Finalizing...", 95)
        Thread.sleep(200)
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
            appsKilled = 0,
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

    fun formatBytes(bytes: Long): String = DeviceStatsMonitor.formatBytes(bytes)
}
