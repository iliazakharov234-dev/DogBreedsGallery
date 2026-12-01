package com.example.dogbreeds.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * An image returned by `GET /images/search` and also embedded into a breed
 * response as its reference image.
 */
@JsonClass(generateAdapter = true)
data class ImageDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "url") val url: String? = null,
    @Json(name = "width") val width: Int? = null,
    @Json(name = "height") val height: Int? = null
)
