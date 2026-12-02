package com.gnazkycleaner.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.MemoryRepository
import com.gnazkycleaner.model.MemoryInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RamOptimizerViewModel(
    private val memoryRepository: MemoryRepository
) : ViewModel() {

    private val _memoryInfo = mutableStateOf<MemoryInfo?>(null)
    val memoryInfo: MemoryInfo? get() = _memoryInfo.value

    private val _isOptimizing = mutableStateOf(false)
    val isOptimizing: Boolean get() = _isOptimizing.value

    private val _progress = mutableStateOf(0f)
    val progress: Float get() = _progress.value

    private val _freed = mutableStateOf(0L)
    val freed: Long get() = _freed.value

    private val _error = mutableStateOf<String?>(null)
    val error: String? get() = _error.value

    fun loadData() {
        viewModelScope.launch {
            try {
                _error.value = null
                _memoryInfo.value = memoryRepository.getMemoryInfo()
            } catch (e: Exception) {
                _error.value = "فشل في تحميل معلومات الذاكرة: ${e.message}"
            }
        }
    }

    fun optimize() {
        viewModelScope.launch {
            _isOptimizing.value = true
            _progress.value = 0f
            _freed.value = 0L
            _error.value = null
            try {
                for (i in 1..100) {
                    _progress.value = i / 100f
                    delay(20)
                }
                val before = _memoryInfo.value
                memoryRepository.optimizeMemory()
                val after = memoryRepository.getMemoryInfo()
                _freed.value = (after.availableBytes) - (before?.availableBytes ?: 0L)
                if (_freed.value < 0) _freed.value = 0L
                _memoryInfo.value = after
                _progress.value = 1f
            } catch (e: Exception) {
                _error.value = "فشل التحسين: ${e.message}"
            } finally {
                _isOptimizing.value = false
            }
        }
    }
}
