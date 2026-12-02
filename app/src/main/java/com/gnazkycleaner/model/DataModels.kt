package com.gnazkycleaner.model

data class StorageInfo(
    val totalBytes: Long,
    val freeBytes: Long,
    val usedBytes: Long,
    val usedPercent: Float
) {
    val totalGB: Float get() = totalBytes / 1024f / 1024f / 1024f
    val freeGB: Float get() = freeBytes / 1024f / 1024f / 1024f
    val usedGB: Float get() = usedBytes / 1024f / 1024f / 1024f
}

data class MemoryInfo(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val usedPercent: Float
) {
    val totalMB: Float get() = totalBytes / 1024f / 1024f
    val availableMB: Float get() = availableBytes / 1024f / 1024f
    val usedMB: Float get() = usedBytes / 1024f / 1024f
}

data class JunkFile(
    val path: String,
    val sizeBytes: Long,
    val type: String,
    val isSelected: Boolean = false
) {
    val sizeKB: Float get() = sizeBytes / 1024f
    val sizeMB: Float get() = sizeBytes / 1024f / 1024f
}

data class DuplicateFile(
    val hash: String,
    val files: List<String>
)

data class LargeFileInfo(
    val path: String,
    val size: Long
) {
    val sizeMB: Float get() = size / 1024f / 1024f
}

data class CleaningResult(
    val filesDeleted: Int,
    val bytesFreed: Long,
    val durationMs: Long
) {
    val mbFreed: Float get() = bytesFreed / 1024f / 1024f
}

data class CleaningHistoryItem(
    val id: String,
    val timestamp: Long,
    val type: String,
    val bytesFreed: Long,
    val filesCount: Int
)

data class DeviceInfo(
    val model: String,
    val androidVersion: String,
    val batteryPercent: Int,
    val isCharging: Boolean
)
