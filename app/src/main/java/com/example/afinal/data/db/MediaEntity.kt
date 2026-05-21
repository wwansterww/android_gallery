package com.example.afinal.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String,          // "IMAGE" or "VIDEO"
    val resId: Int,
    val description: String,
    val isFavorite: Boolean,
    // Migration v2: added tags column
    val tags: String = ""      // comma-separated tags, added in migration
)
