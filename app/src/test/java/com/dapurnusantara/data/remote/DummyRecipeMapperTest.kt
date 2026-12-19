package com.dapurnusantara.data.remote

import com.dapurnusantara.data.remote.dto.RecipeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DummyRecipeMapperTest {

    @Test
    fun mapsRecipeToEntityWithMetadata() {
        val recipe = RecipeDto(
            id = 20,
            name = "Butter Chicken (Murgh Makhani)",
            ingredients = listOf(
                "Chicken thighs, boneless and skinless",
                "Butter",
                "Salt and pepper to taste"
            ),
            instructions = listOf("Marinate the chicken.", "Simmer in tomato butter sauce."),
            prepTimeMinutes = 15,
            cookTimeMinutes = 30,
            servings = 4,
            difficulty = "Medium",
            cuisine = "Pakistani",
            tags = listOf("Butter chicken", "Curry", "Indian"),
            image = "https://cdn.dummyjson.com/recipe-images/20.webp",
            rating = 4.6,
            mealType = listOf("Dinner")
        )

        val parsed = DummyRecipeMapper.toParsedRecipe(recipe, now = 99L)!!

        assertEquals("20", parsed.entity.id)
        assertEquals("Butter Chicken (Murgh Makhani)", parsed.entity.nama)
        assertEquals("Ayam", parsed.entity.kategori)
        assertEquals("Pakistani", parsed.entity.area)
        assertEquals("api", parsed.entity.source)
        assertEquals(99L, parsed.entity.updatedAt)
        assertEquals("https://cdn.dummyjson.com/recipe-images/20.webp", parsed.entity.imageUrl)
        assertEquals(15, parsed.entity.prepTimeMinutes)
        assertEquals(30, parsed.entity.cookTimeMinutes)
        assertEquals(4, parsed.entity.servings)
        assertEquals("Medium", parsed.entity.difficulty)
        assertEquals(4.6, parsed.entity.rating!!, 0.001)
        assertEquals(
            "Marinate the chicken.\nSimmer in tomato butter sauce.",
            parsed.entity.instruksi
        )
        assertEquals(3, parsed.ingredients.size)
        assertEquals("chicken thighs", parsed.ingredients[0].nama)
        assertEquals("boneless and skinless", parsed.ingredients[0].measure)
        assertNull(parsed.ingredients[1].measure)
        assertTrue(parsed.entity.bahanText.contains("ayam"))
        assertTrue(parsed.entity.bahanText.contains("mentega"))
    }

    @Test
    fun mapsCategoriesFromIngredientsAndTags() {
        assertEquals(
            "Seafood",
            DummyRecipeMapper.toParsedRecipe(
                RecipeDto(
                    id = 10,
                    name = "Shrimp Scampi Pasta",
                    ingredients = listOf("Linguine pasta", "Shrimp, peeled and deveined"),
                    tags = listOf("Pasta", "Shrimp")
                )
            )!!.entity.kategori
        )
        assertEquals(
            "Sapi",
            DummyRecipeMapper.toParsedRecipe(
                RecipeDto(
                    id = 13,
                    name = "Aloo Keema",
                    ingredients = listOf("Ground beef", "Potatoes, peeled and diced")
                )
            )!!.entity.kategori
        )
        assertEquals(
            "Dessert",
            DummyRecipeMapper.toParsedRecipe(
                RecipeDto(
                    id = 23,
                    name = "Italian Tiramisu",
                    ingredients = listOf("Mascarpone cheese"),
                    mealType = listOf("Dessert")
                )
            )!!.entity.kategori
        )
        assertEquals(
            "Sayur",
            DummyRecipeMapper.toParsedRecipe(
                RecipeDto(
                    id = 6,
                    name = "Quinoa Salad with Avocado",
                    ingredients = listOf("Quinoa, cooked", "Avocado, diced"),
                    tags = listOf("Salad", "Quinoa")
                )
            )!!.entity.kategori
        )
        assertEquals(
            "Lainnya",
            DummyRecipeMapper.toParsedRecipe(
                RecipeDto(
                    id = 1,
                    name = "Classic Margherita Pizza",
                    ingredients = listOf("Pizza dough", "Fresh mozzarella cheese")
                )
            )!!.entity.kategori
        )
    }

    @Test
    fun returnsNullWhenIdOrNameMissing() {
        assertNull(DummyRecipeMapper.toParsedRecipe(RecipeDto(name = "Curry")))
        assertNull(DummyRecipeMapper.toParsedRecipe(RecipeDto(id = 1)))
    }
}
