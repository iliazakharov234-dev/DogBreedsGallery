package com.example.dogbreeds.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ListScreen : NavKey

@Serializable
data class DetailsScreen(val breedId: Int) : NavKey

@Serializable
data object FavoritesScreen : NavKey
