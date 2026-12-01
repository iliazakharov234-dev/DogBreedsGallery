package com.example.dogbreeds.domain

import com.example.dogbreeds.data.local.BreedEntity
import com.example.dogbreeds.data.remote.BreedDto

/**
 * UI-facing breed model. It is built from the Room entity, so it is available
 * offline, and optionally carries extra photo URLs fetched from the network.
 */
data class Breed(
    val id: Int,
    val name: String,
    val temperament: String,
    val origin: String?,
    val lifeSpan: String,
    val description: String?,
    val imageUrl: String,
    val isFavorite: Boolean,
    val imageUrls: List<String> = emptyList()
) {
    /** Cover image plus any additional gallery images, without blanks or duplicates. */
    val gallery: List<String>
        get() = (imageUrls + imageUrl)
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty { listOf("") }
}

fun BreedEntity.toDomain(galleryImages: List<String> = emptyList()): Breed = Breed(
    id = id,
    name = name,
    temperament = temperament,
    origin = origin,
    lifeSpan = lifeSpan,
    description = description,
    imageUrl = imageUrl,
    isFavorite = isFavorite,
    imageUrls = galleryImages
)

/**
 * Maps a network response to the cache entity. Local-only state ([BreedEntity.isFavorite])
 * and previously downloaded values are kept when the API omits a field.
 */
fun BreedDto.toEntity(
    existing: BreedEntity? = null,
    galleryImages: List<String> = emptyList()
): BreedEntity? {
    // GET /breeds currently returns ids as strings; the UI and Room use Int.
    val breedId = id.toIntOrNull() ?: return null

    val resolvedImage = galleryImages.firstOrNull { it.isNotBlank() }
        ?: image?.url?.takeIf { it.isNotBlank() }
        ?: referenceImageId?.takeIf { it.isNotBlank() }
            ?.let { "https://cdn2.thedogapi.com/images/$it.jpg" }
        ?: existing?.imageUrl.orEmpty()

    return BreedEntity(
        id = breedId,
        name = name.trim().ifBlank { existing?.name.orEmpty() },
        temperament = temperament?.trim()?.takeIf { it.isNotBlank() }
            ?: existing?.temperament.orEmpty(),
        origin = origin?.trim()?.takeIf { it.isNotBlank() } ?: existing?.origin,
        lifeSpan = lifeSpan?.trim()?.takeIf { it.isNotBlank() }
            ?: existing?.lifeSpan
            ?: "—",
        // Current API responses include a real description; older ones only have
        // `bred_for`, which is still a useful fallback.
        description = description?.trim()?.takeIf { it.isNotBlank() }
            ?: bredFor?.trim()?.takeIf { it.isNotBlank() }
            ?: existing?.description,
        imageUrl = resolvedImage,
        isFavorite = existing?.isFavorite ?: false
    )
}
