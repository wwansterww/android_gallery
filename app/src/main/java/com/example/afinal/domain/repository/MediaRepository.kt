package com.example.afinal.domain.repository

import com.example.afinal.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getAllMedia(): Flow<List<MediaItem>>
    fun getFavorites(): Flow<List<MediaItem>>
    suspend fun toggleFavorite(id: String)
    suspend fun getMediaById(id: String): MediaItem?
}
