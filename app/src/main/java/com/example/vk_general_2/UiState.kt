package com.example.vk_general_2

sealed class UiState {
    object Loading : UiState()

    data class Success(
        val images: List<ImageItem>,
        val isLoadingMore: Boolean = false
    ) : UiState()

    data class Error(
        val message: String,
        val retry: () -> Unit
    ) : UiState()
}