package com.dapurnusantara.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MealMapperTest {

    @Test
    fun mapsMealToEntity() {
        val meal = mapOf(
            "idMeal" to "1",
            "strMeal" to "Chicken Curry",
            "strCategory" to "Chicken",
            "strArea" to "Indian",
            "strInstructions" to "Cook it",
            "strMealThumb" to "https://example.com/curry.jpg",
            "strIngredient1" to "Chicken",
            "strMeasure1" to "1 kg"
        )

        val parsed = MealMapper.toParsedRecipe(meal, now = 99L)!!

        assertEquals("1", parsed.entity.id)
        assertEquals("Chicken Curry", parsed.entity.nama)
        assertEquals("Ayam", parsed.entity.kategori)
        assertEquals("api", parsed.entity.source)
        assertEquals(99L, parsed.entity.updatedAt)
        assertEquals("https://example.com/curry.jpg", parsed.entity.imageUrl)
        assertEquals(1, parsed.ingredients.size)
        assertTrue(parsed.entity.bahanText.contains("ayam"))
    }

    @Test
    fun returnsNullWhenIdOrNameMissing() {
        assertNull(MealMapper.toParsedRecipe(mapOf("strMeal" to "Curry")))
        assertNull(MealMapper.toParsedRecipe(mapOf("idMeal" to "1")))
    }
}
