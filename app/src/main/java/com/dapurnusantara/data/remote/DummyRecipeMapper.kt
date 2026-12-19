package com.dapurnusantara.data.remote

import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.remote.dto.RecipeDto

data class ParsedRecipe(
    val entity: RecipeEntity,
    val ingredients: List<ParsedIngredient>
)

object DummyRecipeMapper {

    private val seafoodRegex = Regex(
        "\\b(shrimp|prawns?|fish|squid|crab|salmon|tuna|anchovy|clams?|mussels?|seafood)\\b"
    )
    private val beefRegex = Regex("\\b(beef|lamb|mutton)\\b")
    private val vegetableKeywords = listOf(
        "saag", "spinach", "tagine", "dosa", "falafel", "patatas", "spanakopita"
    )

    fun toParsedRecipe(
        recipe: RecipeDto,
        now: Long = System.currentTimeMillis()
    ): ParsedRecipe? {
        val id = recipe.id?.toString()?.takeIf { it.isNotBlank() } ?: return null
        val nama = recipe.name?.trim()?.takeIf { it.isNotBlank() } ?: return null

        val ingredients = IngredientParser.parse(recipe.ingredients.orEmpty())
        val steps = recipe.instructions.orEmpty()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n")

        return ParsedRecipe(
            entity = RecipeEntity(
                id = id,
                nama = nama,
                kategori = mapCategory(recipe),
                area = recipe.cuisine?.trim()?.takeIf { it.isNotBlank() },
                instruksi = steps,
                imageUrl = recipe.image?.trim()?.takeIf { it.isNotBlank() },
                imageLocal = null,
                bahanText = IngredientParser.toSearchText(ingredients),
                source = "api",
                updatedAt = now,
                prepTimeMinutes = recipe.prepTimeMinutes,
                cookTimeMinutes = recipe.cookTimeMinutes,
                servings = recipe.servings,
                difficulty = recipe.difficulty?.trim()?.takeIf { it.isNotBlank() },
                rating = recipe.rating,
                photoCredit = null
            ),
            ingredients = ingredients
        )
    }

    private fun mapCategory(recipe: RecipeDto): String {
        val name = recipe.name.orEmpty().lowercase()
        val tags = recipe.tags.orEmpty().joinToString(" ").lowercase()
        val mealTypes = recipe.mealType.orEmpty().joinToString(" ").lowercase()
        val ingredients = recipe.ingredients.orEmpty().joinToString(" ").lowercase()
            .replace("fish sauce", " ")
            .replace("oyster sauce", " ")
        val firstIngredient = recipe.ingredients.orEmpty().firstOrNull().orEmpty().lowercase()
        val text = "$name $tags $ingredients"

        return when {
            "dessert" in mealTypes || "dessert" in tags -> "Dessert"
            "chicken" in name || "chicken" in tags || "chicken" in firstIngredient -> "Ayam"
            seafoodRegex.containsMatchIn(text) -> "Seafood"
            beefRegex.containsMatchIn(text) -> "Sapi"
            "vegetarian" in tags || "vegan" in tags || "salad" in tags ||
                "salad" in name || "side dish" in mealTypes ||
                vegetableKeywords.any { it in name } -> "Sayur"
            else -> "Lainnya"
        }
    }
}
