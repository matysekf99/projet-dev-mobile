package com.example.seriestrack.navigation

import kotlinx.serialization.Serializable

/** Écran liste (destination de départ). */
@Serializable
data object ShowList

/** Fiche d'une série, identifiée par son permalink. */
@Serializable
data class ShowDetail(val permalink: String)
