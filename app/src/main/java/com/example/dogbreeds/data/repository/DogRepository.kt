package com.example.dogbreeds.data.repository

import android.util.Log
import com.example.dogbreeds.data.local.BreedDao
import com.example.dogbreeds.data.local.BreedEntity
import com.example.dogbreeds.data.remote.BreedDto
import com.example.dogbreeds.data.remote.DogApiService
import com.example.dogbreeds.domain.toEntity
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Single entry point for breed data.
 *
 * Offline-first contract:
 *  - [observeBreeds] always reads Room, so cached data is shown immediately and
 *    favourite changes are reflected reactively.
 *  - [refreshBreeds] tries the network, enriches every breed with photos and
 *    replaces the cache. On a network failure the old cache is left untouched.
 */
class DogRepository(
    private val api: DogApiService,
    private val dao: BreedDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /** Photos are transient; only the first URL is persisted in Room as the cover. */
    private val galleryCache = ConcurrentHashMap<Int, List<String>>()
    private val refreshMutex = Mutex()

    fun observeBreeds(): Flow<List<BreedEntity>> = dao.getAll()

    fun galleryFor(breedId: Int): List<String> = galleryCache[breedId].orEmpty()

    suspend fun cachedCount(): Int = withContext(ioDispatcher) { dao.count() }

    suspend fun refreshBreeds(): Result<Unit> = withContext(ioDispatcher) {
        refreshMutex.withLock {
            try {
                val remoteBreeds = api.getBreeds()
                val existing = dao.getAllOnce().associateBy(BreedEntity::id)

                // First write: breed metadata and the reference cover from /breeds.
                // This makes the catalogue visible as soon as the list request
                // finishes instead of waiting for every gallery request.
                dao.insertAll(
                    remoteBreeds.mapNotNull { dto ->
                        val breedId = dto.id.toIntOrNull() ?: return@mapNotNull null
                        dto.toEntity(existing = existing[breedId])
                    }
                )

                // Second write: enrich each row with the first photo from
                // /images/search. Gallery URLs stay in memory for the pager and
                // all covers are applied in one transaction to avoid 600+ UI
                // invalidations while the catalogue is on screen.
                val covers = loadGalleryImages(remoteBreeds)
                    .mapNotNull { (breedId, images) ->
                        images.firstOrNull()?.let { cover -> breedId to cover }
                    }
                    .toMap()
                if (covers.isNotEmpty()) {
                    dao.updateCovers(covers)
                }

                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Breed refresh failed", e)
                Result.failure(e)
            }
        }
    }

    /**
     * Loads gallery images concurrently, but with a bounded number of in-flight
     * requests so the API is not flooded with one call per breed. The returned
     * map keeps the API response order, so its first URL becomes the cover.
     */
    private suspend fun loadGalleryImages(
        remoteBreeds: List<BreedDto>
    ): Map<Int, List<String>> = coroutineScope {
        val permits = Semaphore(MAX_PARALLEL_IMAGE_REQUESTS)
        remoteBreeds
            .mapNotNull { dto ->
                val breedId = dto.id.toIntOrNull() ?: return@mapNotNull null
                async {
                    val images = permits.withPermit { fetchImages(breedId) }
                    if (images.isNotEmpty()) {
                        galleryCache[breedId] = images
                    }
                    breedId to images
                }
            }
            .awaitAll()
            .toMap()
    }

    private suspend fun fetchImages(breedId: Int): List<String> = try {
        api.getBreedImages(breedId = breedId, limit = GALLERY_SIZE)
            .mapNotNull { it.url?.takeIf(String::isNotBlank) }
            .distinct()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // A missing photo must not fail the whole refresh; the DTO usually has a
        // reference image and the previous cover is kept as a last resort.
        Log.w(TAG, "Could not load images for breed $breedId", e)
        emptyList()
    }

    suspend fun setFavorite(id: Int, isFavorite: Boolean): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                dao.updateFavorite(id = id, isFavorite = isFavorite)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not update favourite for breed $id", e)
                Result.failure(e)
            }
        }

    private companion object {
        const val TAG = "DogRepository"
        const val GALLERY_SIZE = 6
        const val MAX_PARALLEL_IMAGE_REQUESTS = 6
    }
}
