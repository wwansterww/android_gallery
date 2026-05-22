package com.example.afinal.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.afinal.data.db.MediaDao
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.model.MediaType
import com.example.afinal.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class MediaRepositoryImpl(
    private val dao: MediaDao,
    private val context: Context
) : MediaRepository {

    override fun getAllMedia(): Flow<List<MediaItem>> = flow {
        val items = mutableListOf<MediaItem>()

        // Читаем ВСЕ фото с устройства (все папки: DCIM, Pictures, Downloads и т.д.)
        val imageUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        context.contentResolver.query(
            imageUri,
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME),
            null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol)
                val uri = ContentUris.withAppendedId(imageUri, id)
                items.add(
                    MediaItem(
                        id = "img_$id",
                        title = name.substringBeforeLast("."),
                        type = MediaType.IMAGE,
                        contentUri = uri.toString(),
                        isFavorite = dao.isFavorite("img_$id")
                    )
                )
            }
        }

        // Читаем ВСЕ видео с устройства
        val videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        context.contentResolver.query(
            videoUri,
            arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME),
            null, null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol)
                val uri = ContentUris.withAppendedId(videoUri, id)
                items.add(
                    MediaItem(
                        id = "vid_$id",
                        title = name.substringBeforeLast("."),
                        type = MediaType.VIDEO,
                        contentUri = uri.toString(),
                        isFavorite = dao.isFavorite("vid_$id")
                    )
                )
            }
        }

        emit(items)
    }

    override fun getFavorites(): Flow<List<MediaItem>> =
        getAllMedia().map { list -> list.filter { it.isFavorite } }

    override suspend fun toggleFavorite(id: String) {
        if (dao.isFavorite(id)) dao.removeFavorite(id)
        else dao.addFavorite(id)
    }

    override suspend fun getMediaById(id: String): MediaItem? {
        var result: MediaItem? = null
        getAllMedia().collect { list -> result = list.find { it.id == id } }
        return result
    }
}