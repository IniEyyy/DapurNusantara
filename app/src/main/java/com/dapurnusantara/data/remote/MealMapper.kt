package com.dapurnusantara.data.remote

import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.remote.dto.MealDto

data class ParsedRecipe(
    val entity: RecipeEntity,
    val ingredients: List<ParsedIngredient>
)

object MealMapper {

    fun toParsedRecipe(
        meal: MealDto,
        now: Long = System.currentTimeMillis()
    ): ParsedRecipe? {
        val id = (meal["idMeal"] as? String)?.trim().orEmpty()
        val nama = (meal["strMeal"] as? String)?.trim().orEmpty()
        if (id.isBlank() || nama.isBlank()) return null

        val ingredients = IngredientParser.parse(meal)

        return ParsedRecipe(
            entity = RecipeEntity(
                id = id,
                nama = nama,
                kategori = mapCategory(meal["strCategory"] as? String),
                area = (meal["strArea"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                instruksi = (meal["strInstructions"] as? String).orEmpty(),
                imageUrl = (meal["strMealThumb"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                imageLocal = null,
                bahanText = IngredientParser.toSearchText(ingredients),
                source = "api",
                updatedAt = now
            ),
            ingredients = ingredients
        )
    }

    private fun mapCategory(raw: String?): String? = when (raw?.trim()?.lowercase()) {
        "chicken" -> "Ayam"
        "beef" -> "Sapi"
        "seafood" -> "Seafood"
        "vegetarian", "vegan", "side" -> "Sayur"
        "dessert" -> "Dessert"
        else -> raw?.trim()?.takeIf { it.isNotBlank() }
    }
}
