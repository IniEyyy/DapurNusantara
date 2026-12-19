package com.dapurnusantara.data.local.model

import androidx.room.ColumnInfo

data class RecipeCard(
    val id: String,
    val nama: String,
    val kategori: String?,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "image_local") val imageLocal: String?,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean,
    val source: String
)
