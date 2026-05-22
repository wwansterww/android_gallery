package com.example.afinal.presentation.screens.images

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.afinal.presentation.screens.MediaGrid
import com.example.afinal.presentation.viewmodel.ImagesViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagesScreen(
    onOpenDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ImagesViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Открывает галерею телефона для выбора фото
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addPhoto(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { picker.launch("image/*") }) {
                        Icon(Icons.Default.Add, contentDescription = "Add photo")
                    }
                }
            )
        }
    ) { inner ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            MediaGrid(
                items = state.items,
                onItemClick = onOpenDetail,
                onToggleFavorite = viewModel::onToggleFavorite,
                modifier = Modifier.padding(inner)
            )
        }
    }
}