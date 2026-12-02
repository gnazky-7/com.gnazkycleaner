package com.gnazkycleaner.data.repository

import android.content.Context
import com.gnazkycleaner.model.StorageInfo
import com.gnazkycleaner.utils.StorageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface StorageRepository {
    suspend fun getStorageInfo(): StorageInfo
}

class DefaultStorageRepository(private val context: Context) : StorageRepository {
    override suspend fun getStorageInfo(): StorageInfo =
        withContext(Dispatchers.IO) { StorageUtils.getStorageInfo() }
}
