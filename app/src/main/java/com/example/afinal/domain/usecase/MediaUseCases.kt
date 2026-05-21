package com.example.afinal.domain.usecase

import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// SOLID: Single Responsibility — each use case does one thing

class GetAllMediaUseCase(private val repository: MediaRepository) {
    operator fun invoke(): Flow<List<MediaItem>> = repository.getAllMedia()
}

class GetImagesUseCase(private val repository: MediaRepository) {
    operator fun invoke(): Flow<List<MediaItem>> =
        repository.getAllMedia().map { list ->
            list.filter { it.type == com.example.afinal.domain.model.MediaType.IMAGE }
        }
}

class GetVideosUseCase(private val repository: MediaRepository) {
    operator fun invoke(): Flow<List<MediaItem>> =
        repository.getAllMedia().map { list ->
            list.filter { it.type == com.example.afinal.domain.model.MediaType.VIDEO }
        }
}

class GetFavoritesUseCase(private val repository: MediaRepository) {
    operator fun invoke(): Flow<List<MediaItem>> = repository.getFavorites()
}

class ToggleFavoriteUseCase(private val repository: MediaRepository) {
    suspend operator fun invoke(id: String) = repository.toggleFavorite(id)
}

class GetMediaByIdUseCase(private val repository: MediaRepository) {
    suspend operator fun invoke(id: String): MediaItem? = repository.getMediaById(id)
}
