package com.dapurnusantara.data.remote

import com.dapurnusantara.data.remote.dto.MealDto

data class ParsedIngredient(
    val nama: String,
    val measure: String?
)

object IngredientParser {

    fun parse(meal: MealDto): List<ParsedIngredient> = (1..20).mapNotNull { index ->
        val nama = (meal["strIngredient$index"] as? String)?.trim().orEmpty()
        if (nama.isBlank()) {
            null
        } else {
            ParsedIngredient(
                nama = nama.lowercase(),
                measure = (meal["strMeasure$index"] as? String)
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
            )
        }
    }.distinctBy { it.nama }

    fun toSearchText(ingredients: List<ParsedIngredient>): String =
        ingredients.joinToString(" ") { ingredient ->
            val padanan = IngredientTranslations.EN_TO_ID[ingredient.nama]
            if (padanan == null) ingredient.nama else "${ingredient.nama} $padanan"
        }.lowercase()
}
