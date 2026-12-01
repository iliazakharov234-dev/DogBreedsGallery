package com.example.dogbreeds.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache of a dog breed. [isFavorite] is owned by the app and must survive
 * network refreshes, so the repository copies it from the previous row when it
 * replaces the cached data.
 */
@Entity(tableName = "breeds")
data class BreedEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val temperament: String,
    val origin: String?,
    val lifeSpan: String,
    val description: String?,
    val imageUrl: String,
    val isFavorite: Boolean = false
)
