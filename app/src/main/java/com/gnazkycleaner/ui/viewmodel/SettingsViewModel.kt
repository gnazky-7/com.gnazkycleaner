package com.gnazkycleaner.ui.viewmodel

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.LocaleRepository
import com.gnazkycleaner.utils.LocaleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val localeRepository: LocaleRepository
) : ViewModel() {

    private val _currentLocale = MutableStateFlow("en")
    val currentLocale: StateFlow<String> = _currentLocale

    private val _isRtl = MutableStateFlow(false)
    val isRtl: StateFlow<Boolean> = _isRtl

    fun changeLocale(locale: String, context: Context) {
        viewModelScope.launch {
            // Persist the locale
            localeRepository.setLocale(locale, context)
            // Apply to system configuration
            LocaleManager.applyLocale(context, locale)
            // Update in-memory state (triggers Compose recomposition via collectAsState)
            _currentLocale.value = locale
            _isRtl.value = locale == "ar" || locale == "he"
            // Recreate activity so all Compose screens pick up the new locale
            (context as? Activity)?.recreate()
        }
    }
}
