package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

/** Fiche complète d'une série. Les champs nullables peuvent être absents ou null dans le JSON. */
data class ShowDetails(
    val id: Int,
    val name: String,
    val permalink: String,
    val description: String?,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("end_date") val endDate: String?,
    val country: String?,
    val status: String?,
    val runtime: Int?,
    val network: String?,
    @SerializedName("youtube_link") val youtubeLink: String?,
    @SerializedName("image_path") val imagePath: String?,
    // Le rating arrive sous forme de chaîne ("9.1052")
    val rating: String?,
    val countdown: Countdown?,
    val genres: List<String>?,
    val pictures: List<String>?,
    val episodes: List<Episode>?
)

data class Episode(
    val season: Int,
    val episode: Int,
    val name: String?,
    @SerializedName("air_date") val airDate: String?
)

/** Prochain épisode à venir (même forme qu'un épisode). */
data class Countdown(
    val season: Int,
    val episode: Int,
    val name: String?,
    @SerializedName("air_date") val airDate: String?
)
