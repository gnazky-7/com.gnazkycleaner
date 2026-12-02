package com.gnazkycleaner.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.MemoryRepository
import com.gnazkycleaner.data.repository.StorageRepository
import com.gnazkycleaner.model.MemoryInfo
import com.gnazkycleaner.model.StorageInfo
import kotlinx.coroutines.launch

class HomeViewModel(
    private val storageRepository: StorageRepository,
    private val memoryRepository: MemoryRepository
) : ViewModel() {

    private val _storageInfo = mutableStateOf<StorageInfo?>(null)
    val storageInfo: StorageInfo? get() = _storageInfo.value

    private val _memoryInfo = mutableStateOf<MemoryInfo?>(null)
    val memoryInfo: MemoryInfo? get() = _memoryInfo.value

    private val _error = mutableStateOf<String?>(null)
    val error: String? get() = _error.value

    private val _loading = mutableStateOf(false)
    val loading: Boolean get() = _loading.value

    fun loadData() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _storageInfo.value = storageRepository.getStorageInfo()
                _memoryInfo.value = memoryRepository.getMemoryInfo()
            } catch (e: Exception) {
                _error.value = "Failed to load data: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun refresh() {
        loadData()
    }
}
