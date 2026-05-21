package com.example.afinal.presentation.screens.videos

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.afinal.presentation.screens.MediaGrid
import com.example.afinal.presentation.viewmodel.VideosViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosScreen(
    onOpenDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: VideosViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Videos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
