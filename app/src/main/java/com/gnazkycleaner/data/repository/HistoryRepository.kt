package com.gnazkycleaner.data.repository

import android.content.Context
import com.gnazkycleaner.data.local.AppDatabase
import com.gnazkycleaner.data.local.HistoryDao
import com.gnazkycleaner.data.local.HistoryEntity
import com.gnazkycleaner.model.CleaningHistoryItem
import java.util.UUID

interface HistoryRepository {
    suspend fun loadHistory(): List<CleaningHistoryItem>
    suspend fun addRecord(type: String, bytesFreed: Long, filesCount: Int)
    suspend fun clearHistory()
}

class DefaultHistoryRepository(private val context: Context) : HistoryRepository {
    private val dao: HistoryDao = AppDatabase.getDatabase(context).historyDao()

    override suspend fun loadHistory(): List<CleaningHistoryItem> =
        dao.getAll().map { entity ->
            CleaningHistoryItem(
                id = entity.id.toString(),
                timestamp = entity.timestamp,
                type = entity.operationType,
                bytesFreed = entity.bytesFreed,
                filesCount = entity.filesCount
            )
        }

    override suspend fun addRecord(type: String, bytesFreed: Long, filesCount: Int) {
        dao.insert(
            HistoryEntity(
                operationType = type,
                timestamp = System.currentTimeMillis(),
                bytesFreed = bytesFreed,
                filesCount = filesCount,
                status = "completed"
            )
        )
    }

    override suspend fun clearHistory() = dao.deleteAll()
}
