package com.gnazkycleaner.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.StorageRepository
import com.gnazkycleaner.model.StorageInfo
import kotlinx.coroutines.launch

class StorageAnalyzerViewModel(
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _storageInfo = mutableStateOf<StorageInfo?>(null)
    val storageInfo: StorageInfo? get() = _storageInfo.value

    private val _isLoading = mutableStateOf(false)
    val isLoading: Boolean get() = _isLoading.value

    private val _error = mutableStateOf<String?>(null)
    val error: String? get() = _error.value

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _storageInfo.value = storageRepository.getStorageInfo()
            } catch (e: Exception) {
                _error.value = "فشل في تحميل معلومات التخزين: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        loadData()
    }
}
