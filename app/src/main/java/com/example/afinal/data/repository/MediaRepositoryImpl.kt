package com.example.afinal.data.repository

import com.example.afinal.data.db.MediaDao
import com.example.afinal.data.db.MediaEntity
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.model.MediaType
import com.example.afinal.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// SOLID: Dependency Inversion — depends on abstraction (MediaRepository interface)
class MediaRepositoryImpl(
    private val dao: MediaDao,
    private val seedData: List<MediaItem>
) : MediaRepository {

    override fun getAllMedia(): Flow<List<MediaItem>> =
        dao.getAllMedia().map { entities -> entities.map { it.toDomain() } }

    override fun getFavorites(): Flow<List<MediaItem>> =
        dao.getFavorites().map { entities -> entities.map { it.toDomain() } }

    override suspend fun toggleFavorite(id: String) = dao.toggleFavorite(id)

    override suspend fun getMediaById(id: String): MediaItem? =
        dao.getById(id)?.toDomain()

    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(seedData.map { it.toEntity() })
        }
    }
}

// SOLID: Single Responsibility — mapper functions are separate concerns
private fun MediaEntity.toDomain() = MediaItem(
    id = id,
    title = title,
    type = if (type == "IMAGE") MediaType.IMAGE else MediaType.VIDEO,
    resId = resId,
    description = description,
    isFavorite = isFavorite
)

private fun MediaItem.toEntity() = MediaEntity(
    id = id,
    title = title,
    type = type.name,
    resId = resId,
    description = description,
    isFavorite = isFavorite
)
