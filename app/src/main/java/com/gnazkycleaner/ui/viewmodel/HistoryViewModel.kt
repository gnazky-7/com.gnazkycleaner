package com.gnazkycleaner.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gnazkycleaner.data.repository.HistoryRepository
import com.gnazkycleaner.model.CleaningHistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: HistoryRepository) : ViewModel() {

    data class UiState(
        val items: List<CleaningHistoryItem> = emptyList(),
        val loading: Boolean = false,
        val error: String? = null
    )

    val uiState = MutableStateFlow(UiState())

    fun load() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(loading = true, error = null)
            try {
                uiState.value = uiState.value.copy(items = repository.loadHistory(), loading = false)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun addRecord(type: String, bytesFreed: Long, filesCount: Int) {
        viewModelScope.launch {
            repository.addRecord(type, bytesFreed, filesCount)
            load()
        }
    }

    fun clear() {
        viewModelScope.launch {
            repository.clearHistory()
            uiState.value = uiState.value.copy(items = emptyList())
        }
    }
}
