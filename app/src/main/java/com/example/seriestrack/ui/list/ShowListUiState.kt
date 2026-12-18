package com.example.seriestrack.ui.list

import com.example.seriestrack.data.model.TvShow

sealed interface ShowListUiState {

    /** Chargement de la première page (ou nouvelle recherche). */
    data object Loading : ShowListUiState

    /**
     * Séries déjà chargées (liste cumulée). Une liste vide signifie "aucun résultat".
     * [isLoadingMore] : la page suivante est en cours de chargement.
     * [canLoadMore] : il reste des pages à charger.
     * [loadMoreError] : le chargement de la page suivante a échoué.
     */
    data class Success(
        val shows: List<TvShow>,
        val isLoadingMore: Boolean = false,
        val canLoadMore: Boolean = false,
        val loadMoreError: Boolean = false
    ) : ShowListUiState

    /** Échec du chargement de la première page. */
    data object Error : ShowListUiState
}
