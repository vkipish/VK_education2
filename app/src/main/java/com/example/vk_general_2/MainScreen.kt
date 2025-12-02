package com.example.vk_general_2

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is UiState.Loading -> {
            LoadingIndicator()
        }
        is UiState.Success -> {
            ImageGrid(
                images = state.images,
                onImageClick = { image, position ->
                    val message = "${position + 1}"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                },
                onLoadMore = {
                    viewModel.loadMoreImages()
                },
                isLoadingMore = state.isLoadingMore,
                modifier = Modifier.fillMaxSize()
            )
        }
        is UiState.Error -> {
            ErrorScreen(
                message = state.message,
                onRetry = state.retry
            )
        }
    }
}