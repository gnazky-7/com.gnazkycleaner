package com.gnazkycleaner.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.CleanRepository
import com.gnazkycleaner.model.CleaningResult
import com.gnazkycleaner.model.DuplicateFile
import com.gnazkycleaner.model.LargeFileInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LargeDuplicateViewModel(
    private val cleanRepository: CleanRepository
) : ViewModel() {

    private val _selectedTab = mutableStateOf(0)
    val selectedTab: Int get() = _selectedTab.value
    fun selectTab(tab: Int) { _selectedTab.value = tab }

    private val _largeFiles = mutableStateOf<List<LargeFileInfo>>(emptyList())
    val largeFiles: List<LargeFileInfo> get() = _largeFiles.value

    private val _duplicateFiles = mutableStateOf<List<DuplicateFile>>(emptyList())
    val duplicateFiles: List<DuplicateFile> get() = _duplicateFiles.value

    private val _selectedPaths = mutableStateOf<Set<String>>(emptySet())
    val selectedPaths: Set<String> get() = _selectedPaths.value

    private val _isScanning = mutableStateOf(false)
    val isScanning: Boolean get() = _isScanning.value

    private val _scanProgress = mutableStateOf(0f)
    val scanProgress: Float get() = _scanProgress.value

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: String? get() = _errorMessage.value

    private val _lastCleanResult = mutableStateOf<CleaningResult?>(null)
    var lastCleanResult: CleaningResult?
        get() = _lastCleanResult.value
        set(value) { _lastCleanResult.value = value }

    fun clearLastResult() { _lastCleanResult.value = null }
    fun setLastResult(result: CleaningResult) { _lastCleanResult.value = result }

    fun startScan() {
        viewModelScope.launch {
            _isScanning.value = true
            _scanProgress.value = 0f
            _errorMessage.value = null
            _largeFiles.value = emptyList()
            _duplicateFiles.value = emptyList()
            _selectedPaths.value = emptySet()
            try {
                for (i in 1..100) {
                    _scanProgress.value = i / 100f
                    delay(20)
                }
                val large = cleanRepository.scanLargeFiles()
                val duplicate = cleanRepository.scanDuplicateFiles()
                _largeFiles.value = large
                _duplicateFiles.value = duplicate
                _scanProgress.value = 1f
            } catch (e: Exception) {
                _errorMessage.value = "Scan failed: ${e.message}"
                _scanProgress.value = 1f
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun toggleSelection(path: String) {
        _selectedPaths.value = if (_selectedPaths.value.contains(path))
            _selectedPaths.value - path
        else
            _selectedPaths.value + path
    }

    fun isSelected(path: String): Boolean = _selectedPaths.value.contains(path)

    val selectedCount: Int get() = _selectedPaths.value.size

    val selectedSize: Long get() = _largeFiles.value
        .filter { _selectedPaths.value.contains(it.path) }
        .sumOf { it.size } +
        _duplicateFiles.value
            .flatMap { it.files }
            .filter { _selectedPaths.value.contains(it) }
            .sumOf { java.io.File(it).length() }

    fun getSelectedFiles(): List<LargeFileInfo> {
        val largeSelected = _largeFiles.value.filter { _selectedPaths.value.contains(it.path) }
        val duplicateSelected = _duplicateFiles.value
            .flatMap { it.files }
            .filter { _selectedPaths.value.contains(it) }
            .map { LargeFileInfo(it, java.io.File(it).length()) }
        return largeSelected + duplicateSelected
    }

    suspend fun deleteSelectedFiles(files: List<LargeFileInfo>): CleaningResult {
        return cleanRepository.deleteFiles(files, true)
    }
}