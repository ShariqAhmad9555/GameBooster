package com.dotcreations.gamebooster.models

data class MemoryStats(
    val totalMemory: Long,
    val availableMemory: Long,
    val usedMemory: Long
)

data class OptimizationResult(
    val memoryFreed: Long,
    val appsKilled: Int,
    val cacheCleared: Long,
    val duration: Long
)

data class OptimizationProgress(
    val step: String,
    val percentage: Int,
    val message: String
)
