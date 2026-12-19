package com.dapurnusantara.data.local.model

import androidx.room.ColumnInfo

data class PlannedRecipe(
    @ColumnInfo(name = "day") val day: Int,
    val id: String,
    val nama: String,
    val kategori: String?,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "image_local") val imageLocal: String?
)

data class ShoppingItem(
    @ColumnInfo(name = "day") val day: Int,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    @ColumnInfo(name = "recipe_name") val recipeName: String,
    @ColumnInfo(name = "ingredient_name") val ingredientName: String,
    val measure: String?
) {
    val key: String get() = "$recipeId|$ingredientName"
}
