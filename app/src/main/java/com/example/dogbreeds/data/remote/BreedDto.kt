package com.example.dogbreeds.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * A breed as returned by `GET /breeds`.
 *
 * The live API serialises breed ids as JSON strings (for example `"id": "1"`),
 * so [id] is a String here and is converted to the numeric Room key while
 * mapping. Other optional fields (`temperament`, `origin`, `life_span`,
 * `description`, `bred_for`) can be missing or `null`, and are normalised while
 * mapping to [com.example.dogbreeds.data.local.BreedEntity].
 */
@JsonClass(generateAdapter = true)
data class BreedDto(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "temperament") val temperament: String? = null,
    @Json(name = "origin") val origin: String? = null,
    @Json(name = "life_span") val lifeSpan: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "bred_for") val bredFor: String? = null,
    @Json(name = "reference_image_id") val referenceImageId: String? = null,
    @Json(name = "image") val image: ImageDto? = null
)
