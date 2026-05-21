package com.example.afinal.domain.model

data class MediaItem(
    val id: String,
    val title: String,
    val type: MediaType,
    val resId: Int,
    val description: String = "",
    val isFavorite: Boolean = false
)

enum class MediaType { IMAGE, VIDEO }
