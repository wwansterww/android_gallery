package com.example.afinal.presentation.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.afinal.domain.model.MediaItem
import com.example.afinal.domain.model.MediaType

@Composable
fun MediaGrid(
    items: List<MediaItem>,
    onItemClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No media found", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items, key = { it.id }) { item ->
            MediaGridItem(
                item = item,
                onClick = { onItemClick(item.id) },
                onToggleFavorite = { onToggleFavorite(item.id) }
            )
        }
    }
}

@Composable
private fun MediaGridItem(
    item: MediaItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val imageModel = when {
        item.contentUri.isNotBlank() -> item.contentUri
        item.resId != 0 -> item.resId
        else -> null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(shape)
    ) {
        // Фото — занимает весь Box, кликабельно
        AsyncImage(
            model = imageModel,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
        )

        // Невидимый слой для клика по фото (всё кроме кнопки)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 52.dp) // оставляем правый верхний угол для favourite
        ) {
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxSize(),
                onClick = onClick
            ) {}
        }

        // Play icon для видео
        if (item.type == MediaType.VIDEO) {
            Icon(
                Icons.Default.PlayCircleFilled,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center),
                tint = Color.White.copy(alpha = 0.9f)
            )
        }

        // Favourite кнопка — отдельный Surface с onClick
        Surface(
            onClick = onToggleFavorite,
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(40.dp)
        ) {
            Icon(
                imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (item.isFavorite) Color(0xFFFF4D6D) else Color.White,
                modifier = Modifier.padding(8.dp)
            )
        }

        // Title overlay внизу
        Surface(
            color = Color.Black.copy(0.5f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.padding(8.dp, 5.dp)
            )
        }
    }
}