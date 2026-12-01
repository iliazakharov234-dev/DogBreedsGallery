package com.example.dogbreeds.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * TheDogAPI endpoints used by the app.
 *
 * The `x-api-key` header is added by an OkHttp interceptor in
 * [com.example.dogbreeds.AppDependencies], so it is not part of this contract.
 */
interface DogApiService {

    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    /**
     * Returns photos for a single breed. The first URL is persisted as the
     * breed cover; the rest are kept in memory for the details gallery.
     */
    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int
    ): List<ImageDto>
}
