package com.gnazkycleaner.data.repository

import android.content.Context
import com.gnazkycleaner.utils.LocaleManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface LocaleRepository {
    suspend fun getLocale(): String
    suspend fun setLocale(locale: String, context: Context)
    fun isRtl(locale: String): Boolean
}

class DefaultLocaleRepository(private val context: Context) : LocaleRepository {
    override suspend fun getLocale(): String =
        withContext(Dispatchers.IO) { LocaleManager.currentLocale() }

    override suspend fun setLocale(locale: String, context: Context) =
        withContext(Dispatchers.IO) { LocaleManager.setLocale(locale, context) }

    override fun isRtl(locale: String): Boolean =
        locale == "ar" || locale == "he"
}
