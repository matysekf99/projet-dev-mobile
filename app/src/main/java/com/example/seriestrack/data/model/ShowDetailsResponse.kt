package com.example.seriestrack.data.model

/**
 * Enveloppe de show-details.
 * Si la série n'existe pas, l'API renvoie "tvShow": [] (un tableau) : Gson lève alors
 * une exception, gérée par le Repository comme une erreur.
 */
data class ShowDetailsResponse(
    val tvShow: ShowDetails
)
