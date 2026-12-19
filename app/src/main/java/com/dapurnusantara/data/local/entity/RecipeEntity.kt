package com.dapurnusantara.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val kategori: String?,
    val area: String?,
    val instruksi: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "image_local") val imageLocal: String?,
    @ColumnInfo(name = "bahan_text") val bahanText: String,
    val source: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "prep_time_minutes") val prepTimeMinutes: Int? = null,
    @ColumnInfo(name = "cook_time_minutes") val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    val difficulty: String? = null,
    val rating: Double? = null,
    @ColumnInfo(name = "photo_credit") val photoCredit: String? = null
)
