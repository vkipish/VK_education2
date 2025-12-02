package com.example.vk_general_2


import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class ImageItem(
    val id: String,
    val url: String,
    val previewUrl: String,
    val title: String,
    val width: Int,
    val height: Int
) : Parcelable