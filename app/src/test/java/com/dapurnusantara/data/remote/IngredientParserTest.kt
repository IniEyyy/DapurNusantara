package com.dapurnusantara.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientParserTest {

    @Test
    fun parsesIngredientLinesAndSkipsBlank() {
        val result = IngredientParser.parse(
            listOf(
                "Chicken, 1 kg",
                "   ",
                "Eggs, 3",
                "Salt and pepper to taste"
            )
        )

        assertEquals(listOf("chicken", "eggs", "salt and pepper to taste"), result.map { it.nama })
        assertEquals("1 kg", result.first().measure)
        assertNull(result.last().measure)
    }

    @Test
    fun searchTextAddsIndonesianTranslation() {
        val ingredients = IngredientParser.parse(listOf("Chicken thighs, boneless"))

        val text = IngredientParser.toSearchText(ingredients)

        assertTrue(text.contains("ayam"))
    }

    @Test
    fun searchTextMatchesPluralIngredientNames() {
        val ingredients = IngredientParser.parse(
            listOf("Cherry tomatoes, halved", "Eggs")
        )

        val text = IngredientParser.toSearchText(ingredients)

        assertTrue(text.contains("tomat"))
        assertTrue(text.contains("telur"))
    }
}
