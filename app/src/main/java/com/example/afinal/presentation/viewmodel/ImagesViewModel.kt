package com.example.afinal.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.model.MediaType
import com.example.afinal.domain.usecase.GetImagesUseCase
import com.example.afinal.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ImagesViewModel(
    private val getImages: GetImagesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _extraItems = MutableStateFlow<List<MediaItem>>(emptyList())

    private val _uiState = MutableStateFlow(MediaListUiState())
    val uiState: StateFlow<MediaListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(getImages(), _extraItems) { dbItems, extra ->
                (extra + dbItems)
            }.collect { items ->
                _uiState.value = MediaListUiState(items = items, isLoading = false)
            }
        }
    }

    // Добавляет фото выбранное из галереи телефона
    fun addPhoto(uri: Uri) {
        val newItem = MediaItem(
            id = UUID.randomUUID().toString(),
            title = uri.lastPathSegment?.substringAfterLast("/") ?: "Photo",
            type = MediaType.IMAGE,
            contentUri = uri.toString()
        )
        _extraItems.update { it + newItem }
    }

    fun onToggleFavorite(id: String) {
        viewModelScope.launch { toggleFavorite(id) }
    }
}