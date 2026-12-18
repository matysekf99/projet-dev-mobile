package com.example.seriestrack.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.navigation.ShowDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository = ShowRepository()

    // Le permalink vient de la route de navigation
    private val permalink: String = savedStateHandle.toRoute<ShowDetail>().permalink

    private val _uiState = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val uiState: StateFlow<ShowDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        _uiState.value = ShowDetailUiState.Loading
        viewModelScope.launch {
            repository.getDetails(permalink)
                .onSuccess { _uiState.value = ShowDetailUiState.Success(it) }
                .onFailure { _uiState.value = ShowDetailUiState.Error }
        }
    }
}
