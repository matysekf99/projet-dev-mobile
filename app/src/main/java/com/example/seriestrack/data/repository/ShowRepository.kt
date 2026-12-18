package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.remote.RetrofitInstance
import kotlinx.coroutines.CancellationException

/** Seul point d'accès à l'API. Chaque appel renvoie un Result : succès ou échec (réseau, JSON, HTTP). */
class ShowRepository(
    private val api: EpisodateApi = RetrofitInstance.api
) {

    suspend fun getPopular(page: Int): Result<ShowListResponse> =
        safeCall { api.getPopular(page) }

    suspend fun search(query: String, page: Int): Result<ShowListResponse> =
        safeCall { api.search(query, page) }

    suspend fun getDetails(permalink: String): Result<ShowDetails> =
        safeCall { api.getDetails(permalink).tvShow }

    // On ne capture pas CancellationException pour ne pas casser l'annulation des coroutines.
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
