package com.dapurnusantara.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4

@Fts4
@Entity(tableName = "recipes_fts")
data class RecipeFtsEntity(
    val nama: String,
    val kategori: String?,
    @ColumnInfo(name = "bahan_text") val bahanText: String
)
