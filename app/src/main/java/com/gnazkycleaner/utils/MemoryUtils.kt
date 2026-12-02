package com.gnazkycleaner.utils

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
import com.gnazkycleaner.model.MemoryInfo

object MemoryUtils {

    fun getMemoryInfo(context: Context): MemoryInfo {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return MemoryInfo(0, 0, 0, 0f)
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalBytes = memoryInfo.totalMem
        val availableBytes = memoryInfo.availMem
        val usedBytes = totalBytes - availableBytes
        val usedPercent = if (totalBytes > 0) (usedBytes.toFloat() / totalBytes) * 100f else 0f
        return MemoryInfo(totalBytes, availableBytes, usedBytes, usedPercent)
    }

    fun optimizeMemory(context: Context) {
        // Safe memory optimization: suggest system trim and run GC
        System.gc()
        Runtime.getRuntime().gc()
        Debug.startMethodTracing(null)
    }
}
