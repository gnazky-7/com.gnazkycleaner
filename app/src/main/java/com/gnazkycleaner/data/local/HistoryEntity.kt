package com.gnazkycleaner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "cleaning_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "operation_type") val operationType: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "bytes_freed") val bytesFreed: Long,
    @ColumnInfo(name = "files_count") val filesCount: Int,
    @ColumnInfo(name = "status") val status: String = "completed"
)
