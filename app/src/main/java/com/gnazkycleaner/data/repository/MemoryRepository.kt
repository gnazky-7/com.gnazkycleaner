package com.gnazkycleaner.data.repository

import android.content.Context
import com.gnazkycleaner.model.MemoryInfo
import com.gnazkycleaner.utils.MemoryUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface MemoryRepository {
    suspend fun getMemoryInfo(): MemoryInfo
    suspend fun optimizeMemory()
}

class DefaultMemoryRepository(private val context: Context) : MemoryRepository {
    override suspend fun getMemoryInfo(): MemoryInfo =
        withContext(Dispatchers.IO) { MemoryUtils.getMemoryInfo(context) }

    override suspend fun optimizeMemory() =
        withContext(Dispatchers.IO) { MemoryUtils.optimizeMemory(context) }
}
