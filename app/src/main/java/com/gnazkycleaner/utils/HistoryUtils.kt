package com.gnazkycleaner.utils

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.gnazkycleaner.model.CleaningHistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.util.*

object HistoryUtils {

    private const val PREFS_NAME = "gnazky_history_prefs"
    private const val KEY_HISTORY = "history_list"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHistory(context: Context): List<CleaningHistoryItem> {
        val json = prefs(context).getString(KEY_HISTORY, null) ?: return emptyList()
        val type: Type = object : TypeToken<List<CleaningHistoryItem>>() {}.type
        return Gson().fromJson(json, type) ?: emptyList()
    }

    fun saveHistory(context: Context, history: List<CleaningHistoryItem>) {
        prefs(context).edit().putString(KEY_HISTORY, Gson().toJson(history)).apply()
    }

    fun addRecord(context: Context, type: String, bytesFreed: Long, filesCount: Int) {
        val current = loadHistory(context)
        val record = CleaningHistoryItem(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            type = type,
            bytesFreed = bytesFreed,
            filesCount = filesCount
        )
        val updated = listOf(record) + current.take(49)
        saveHistory(context, updated)
    }

    fun clearHistory(context: Context) {
        prefs(context).edit().remove(KEY_HISTORY).apply()
    }
}
