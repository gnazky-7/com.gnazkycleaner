package com.gnazkycleaner.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.CleanRepository
import com.gnazkycleaner.model.CleaningResult
import com.gnazkycleaner.model.JunkFile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SmartCleanViewModel(
    private val cleanRepository: CleanRepository
) : ViewModel() {

    private val _junkFiles = mutableStateOf<List<JunkFile>>(emptyList())
    val junkFiles: List<JunkFile> get() = _junkFiles.value

    private val _isScanning = mutableStateOf(false)
    val isScanning: Boolean get() = _isScanning.value

    private val _scanProgress = mutableStateOf(0f)
    val scanProgress: Float get() = _scanProgress.value

    private val _error = mutableStateOf<String?>(null)
    val error: String? get() = _error.value

    private val _totalSize = mutableStateOf(0L)
    val totalSize: Long get() = _totalSize.value

    private val _selectedPaths = mutableStateOf<Set<String>>(emptySet())
    val selectedPaths: Set<String> get() = _selectedPaths.value

    private val _lastCleanResult = mutableStateOf<CleaningResult?>(null)
    var lastCleanResult: CleaningResult?
        get() = _lastCleanResult.value
        set(value) { _lastCleanResult.value = value }

    fun startScan() {
        viewModelScope.launch {
            _isScanning.value = true
            _error.value = null
            _junkFiles.value = emptyList()
            _selectedPaths.value = emptySet()
            _totalSize.value = 0L
            _lastCleanResult.value = null
            try {
                for (i in 1..100) {
                    _scanProgress.value = i / 100f
                    delay(20)
                }
                val found = cleanRepository.scanJunkFiles()
                _junkFiles.value = found
                _totalSize.value = found.sumOf { it.sizeBytes }
                _scanProgress.value = 1f
            } catch (e: Exception) {
                _error.value = "فشل المسح: ${e.message}"
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun toggleSelection(path: String, selected: Boolean) {
        _selectedPaths.value = if (selected) _selectedPaths.value + path else _selectedPaths.value - path
    }

    fun selectAll() {
        _selectedPaths.value = _junkFiles.value.map { it.path }.toSet()
    }

    fun selectNone() {
        _selectedPaths.value = emptySet()
    }

    fun cleanSelected(confirmed: Boolean): CleaningResult? {
        val toDelete = _junkFiles.value.filter { _selectedPaths.value.contains(it.path) }
        if (toDelete.isEmpty()) return null
        viewModelScope.launch {
            _lastCleanResult.value = cleanRepository.deleteJunkFiles(toDelete, confirmed)
            if (confirmed) {
                _junkFiles.value = _junkFiles.value.filterNot { _selectedPaths.value.contains(it.path) }
                _selectedPaths.value = emptySet()
                _totalSize.value = _junkFiles.value.sumOf { it.sizeBytes }
            }
        }
        return _lastCleanResult.value
    }

    val selectedCount: Int get() = _selectedPaths.value.size
    val selectedSize: Long get() = _junkFiles.value.filter { _selectedPaths.value.contains(it.path) }.sumOf { it.sizeBytes }
}
