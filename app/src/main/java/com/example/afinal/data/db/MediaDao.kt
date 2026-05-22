package com.example.afinal.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Хранит только избранное — реальные медиа читаются из MediaStore
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val mediaId: String
)

@Dao
interface MediaDao {
    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE mediaId = :id")
    suspend fun isFavorite(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE mediaId = :id")
    suspend fun removeFavorite(id: String)

    @Query("SELECT mediaId FROM favorites")
    fun getAllFavoriteIds(): Flow<List<String>>

    // Convenience
    suspend fun addFavorite(id: String) = addFavorite(FavoriteEntity(id))
}