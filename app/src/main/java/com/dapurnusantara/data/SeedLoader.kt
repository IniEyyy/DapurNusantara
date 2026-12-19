package com.dapurnusantara.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

data class SeedIngredient(
    val nama: String,
    val measure: String?
)

data class SeedRecipe(
    val id: String,
    val nama: String,
    val kategori: String,
    val area: String,
    val instruksi: String,
    val imageLocal: String?,
    val photoCredit: String? = null,
    val ingredients: List<SeedIngredient>
)

class SeedLoader(private val context: Context, moshi: Moshi) {

    private val adapter = moshi.adapter<List<SeedRecipe>>(
        Types.newParameterizedType(List::class.java, SeedRecipe::class.java)
    )

    fun load(): List<SeedRecipe> {
        val json = context.assets.open("seed/recipes.json")
            .bufferedReader()
            .use { it.readText() }
        return adapter.fromJson(json).orEmpty()
    }
}
