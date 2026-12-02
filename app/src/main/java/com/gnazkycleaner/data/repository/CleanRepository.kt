package com.gnazkycleaner.data.repository

import android.content.Context
import com.gnazkycleaner.data.local.AppDatabase
import com.gnazkycleaner.data.local.HistoryDao
import com.gnazkycleaner.data.local.HistoryEntity
import com.gnazkycleaner.model.CleaningHistoryItem
import com.gnazkycleaner.model.CleaningResult
import com.gnazkycleaner.model.DuplicateFile
import com.gnazkycleaner.model.JunkFile
import com.gnazkycleaner.model.LargeFileInfo
import com.gnazkycleaner.utils.StorageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

interface CleanRepository {
    suspend fun scanJunkFiles(): List<JunkFile>
    suspend fun scanLargeFiles(): List<LargeFileInfo>
    suspend fun scanDuplicateFiles(): List<DuplicateFile>

    /**
     * Deletes [files] only when [confirmed] is true.
     * When not confirmed, returns an empty [CleaningResult] and deletes nothing.
     */
    suspend fun deleteFiles(files: List<LargeFileInfo>, confirmed: Boolean): CleaningResult
    suspend fun deleteJunkFiles(files: List<JunkFile>, confirmed: Boolean): CleaningResult
}

class DefaultCleanRepository(private val context: Context) : CleanRepository {
    override suspend fun scanJunkFiles(): List<JunkFile> =
        withContext(Dispatchers.IO) { StorageUtils.scanJunkFiles(context) }

    override suspend fun scanLargeFiles(): List<LargeFileInfo> =
        withContext(Dispatchers.IO) { StorageUtils.scanLargeFiles() }

    override suspend fun scanDuplicateFiles(): List<DuplicateFile> =
        withContext(Dispatchers.IO) { StorageUtils.scanDuplicateFiles() }

    override suspend fun deleteFiles(files: List<LargeFileInfo>, confirmed: Boolean): CleaningResult =
        withContext(Dispatchers.IO) {
            if (!confirmed) CleaningResult(0, 0, 0)
            else StorageUtils.deleteFiles(files)
        }

    override suspend fun deleteJunkFiles(files: List<JunkFile>, confirmed: Boolean): CleaningResult =
        withContext(Dispatchers.IO) {
            if (!confirmed) CleaningResult(0, 0, 0)
            else StorageUtils.deleteFiles(files.map { LargeFileInfo(it.path, it.sizeBytes) })
        }
}
