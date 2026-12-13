package com.dapurnusantara.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientParserTest {

    @Test
    fun parsesIngredientsAndSkipsBlank() {
        val meal = mapOf(
            "strIngredient1" to "Chicken",
            "strMeasure1" to "1 kg",
            "strIngredient2" to "   ",
            "strMeasure2" to "2",
            "strIngredient3" to "Eggs",
            "strMeasure3" to "3"
        )

        val result = IngredientParser.parse(meal)

        assertEquals(listOf("chicken", "eggs"), result.map { it.nama })
        assertEquals("1 kg", result.first().measure)
    }

    @Test
    fun searchTextAddsIndonesianTranslation() {
        val ingredients = IngredientParser.parse(
            mapOf("strIngredient1" to "Chicken", "strMeasure1" to "1 kg")
        )

        val text = IngredientParser.toSearchText(ingredients)

        assertTrue(text.contains("ayam"))
    }
}
