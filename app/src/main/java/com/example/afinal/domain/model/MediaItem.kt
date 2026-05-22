package com.example.afinal.domain.model

data class MediaItem(
    val id: String,
    val title: String,
    val type: MediaType,
    val resId: Int = 0,
    val contentUri: String = "",
    val description: String = "",
    val isFavorite: Boolean = false
)

enum class MediaType { IMAGE, VIDEO }