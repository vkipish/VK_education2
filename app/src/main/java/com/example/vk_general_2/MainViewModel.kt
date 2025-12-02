package com.example.vk_general_2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val repository = ImageRepository()
    private var currentPage = 1
    private var isLoading = false
    private var isLoadingMore = false
    private var allImages = mutableListOf<ImageItem>()

    init {
        loadImages()
    }

    fun loadImages() {

        viewModelScope.launch {
            isLoading = true

            try {
                val newImages = repository.getImages(currentPage)

                allImages.addAll(newImages)

                _uiState.value = UiState.Success(
                    images = allImages.toList(),
                    isLoadingMore = false
                )

            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    message = "Ошибка загрузки: ${e.message ?: "Неизвестная ошибка"}",
                    retry = { loadImages() }
                )
            } finally {
                isLoading = false
            }
        }
    }

    fun loadMoreImages() {
        if (isLoadingMore) {
            return
        }

        viewModelScope.launch {
            isLoadingMore = true
            val nextPage = currentPage + 1

            val currentState = _uiState.value as? UiState.Success
            currentState?.let {
                _uiState.value = it.copy(isLoadingMore = true)
            }

            try {
                val newImages = repository.getImages(nextPage)

                currentPage = nextPage
                allImages.addAll(newImages)

                _uiState.value = UiState.Success(
                    images = allImages.toList(),
                    isLoadingMore = false
                )

            } catch (e: Exception) {
                currentState?.let {
                    _uiState.value = it.copy(isLoadingMore = false)
                }
            } finally {
                isLoadingMore = false
            }
        }
    }
}