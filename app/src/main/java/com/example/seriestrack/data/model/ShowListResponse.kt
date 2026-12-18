package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/** Réponse paginée de most-popular et search. */
data class ShowListResponse(
    val total: Int,
    val page: Int,
    val pages: Int,
    @SerializedName("tv_shows") val tvShows: List<TvShow>?
)
