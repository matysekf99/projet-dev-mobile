package com.example.seriestrack.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowListViewModel : ViewModel() {

    private val repository = ShowRepository()

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    // Texte en cours de saisie (conservé dans le ViewModel)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Recherche validée : vide = séries populaires
    private var activeQuery = ""

    // Pagination
    private var currentPage = 0
    private var totalPages = 1
    private var shows: List<TvShow> = emptyList()
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun onQueryChange(text: String) {
        _query.value = text
        // Vider le champ en tapant ramène aussi aux séries populaires
        if (text.isEmpty() && activeQuery.isNotEmpty()) {
            activeQuery = ""
            loadFirstPage()
        }
    }

    fun onSearch() {
        val text = _query.value.trim()
        if (text == activeQuery) return
        activeQuery = text
        loadFirstPage()
    }

    fun onClear() {
        _query.value = ""
        if (activeQuery.isNotEmpty()) {
            activeQuery = ""
            loadFirstPage()
        }
    }

    /** Bouton « Réessayer » après l'échec de la première page. */
    fun retry() {
        loadFirstPage()
    }

    /** Bouton « Réessayer » après l'échec d'une page suivante. */
    fun retryLoadMore() {
        val state = _uiState.value
        if (state is ShowListUiState.Success) {
            _uiState.value = state.copy(loadMoreError = false)
            loadNextPage()
        }
    }

    /** Appelé quand l'utilisateur atteint le bas de la liste. */
    fun loadNextPage() {
        val state = _uiState.value
        if (state !is ShowListUiState.Success) return
        if (loadJob?.isActive == true) return          // pas d'appel en double
        if (state.loadMoreError || !state.canLoadMore) return  // dernière page atteinte
        _uiState.value = state.copy(isLoadingMore = true)
        fetch(currentPage + 1)
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        currentPage = 0
        totalPages = 1
        shows = emptyList()
        _uiState.value = ShowListUiState.Loading
        fetch(1)
    }

    private fun fetch(page: Int) {
        val query = activeQuery
        loadJob = viewModelScope.launch {
            val result = if (query.isEmpty()) {
                repository.getPopular(page)
            } else {
                repository.search(query, page)
            }
            result
                .onSuccess { response ->
                    val newShows = response.tvShows.orEmpty()
                    currentPage = page
                    totalPages = response.pages
                    shows = (shows + newShows).distinctBy { it.id }
                    _uiState.value = ShowListUiState.Success(
                        shows = shows,
                        canLoadMore = newShows.isNotEmpty() && currentPage < totalPages
                    )
                }
                .onFailure {
                    _uiState.value = if (page == 1) {
                        ShowListUiState.Error
                    } else {
                        ShowListUiState.Success(
                            shows = shows,
                            canLoadMore = true,
                            loadMoreError = true
                        )
                    }
                }
        }
    }
}
