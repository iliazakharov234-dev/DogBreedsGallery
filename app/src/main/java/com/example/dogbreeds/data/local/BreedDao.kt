package com.example.dogbreeds.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {

    /** The single source of truth for the UI: Room emits a new list on every change. */
    @Query("SELECT * FROM breeds ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): Flow<List<BreedEntity>>

    /** Snapshot used by the repository to preserve user-owned fields during a refresh. */
    @Query("SELECT * FROM breeds")
    suspend fun getAllOnce(): List<BreedEntity>

    @Query("SELECT COUNT(*) FROM breeds")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(breeds: List<BreedEntity>)

    @Query("UPDATE breeds SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    /**
     * Targeted update for the enriched cover. It deliberately does not replace
     * the whole row, so a favourite toggled while gallery requests are running
     * cannot be overwritten by the refresh.
     */
    @Query("UPDATE breeds SET imageUrl = :imageUrl WHERE id = :id")
    suspend fun updateImageUrl(id: Int, imageUrl: String)

    /**
     * Applies all enriched covers in one transaction. Room then emits a single
     * new list instead of one emission per breed.
     */
    @Transaction
    suspend fun updateCovers(covers: Map<Int, String>) {
        covers.forEach { (id, imageUrl) -> updateImageUrl(id, imageUrl) }
    }
}
