package com.example.vk_general_2

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class ImageRepository {
    private val cache = mutableMapOf<String, List<ImageItem>>()
    private val giphyApiKey = "2BjC98BNsUceV9WNrHdBvMm5E6XLcYKA"

    suspend fun getImages(page: Int = 1): List<ImageItem> {
        val cacheKey = "images_page_$page"
        cache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            giphyApiCall(page)
        }.also {
            cache[cacheKey] = it
        }
    }

    private suspend fun giphyApiCall(page: Int): List<ImageItem> {
        val offset = (page - 1) * 20
        val url = "https://api.giphy.com/v1/gifs/trending" +
                "?api_key=$giphyApiKey" +
                "&limit=20" +
                "&offset=$offset" +
                "&rating=g"

        val response = withContext(Dispatchers.IO) {
            val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.requestMethod = "GET"

            if (connection.responseCode == 200) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                throw Exception("HTTP error: ${connection.responseCode}")
            }
        }

        val json = Json { ignoreUnknownKeys = true }
        val giphyResponse = json.decodeFromString<GiphyResponse>(response)

        return giphyResponse.data.mapIndexed { index, gif ->
            ImageItem(
                id = gif.id,
                url = gif.images.original.url,
                previewUrl = gif.images.fixed_width.url,
                title = gif.title ?: "GIF ${(page - 1) * 20 + index + 1}",
                width = gif.images.original.width.toIntOrNull() ?: 200,
                height = gif.images.original.height.toIntOrNull() ?: 200
            )
        }
    }
}

@Serializable
data class GiphyResponse(val data: List<GiphyGif> = emptyList())

@Serializable
data class GiphyGif(
    val id: String = "",
    val title: String? = null,
    val images: GiphyImages = GiphyImages()
)

@Serializable
data class GiphyImages(
    val original: GiphyImage = GiphyImage(),
    val fixed_width: GiphyImage = GiphyImage()
)

@Serializable
data class GiphyImage(
    val url: String = "",
    val width: String = "0",
    val height: String = "0"
)