package com.dapurnusantara.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.PlanEntryEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: RecipeDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addCallback(FtsTriggerCallback())
            .allowMainThreadQueries()
            .build()
        dao = db.recipeDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun recipe(id: String, nama: String, kategori: String, bahan: String) =
        RecipeEntity(
            id = id,
            nama = nama,
            kategori = kategori,
            area = "Indonesia",
            instruksi = "Langkah memasak",
            imageUrl = null,
            imageLocal = null,
            bahanText = bahan,
            source = "seed",
            updatedAt = 1L
        )

    @Test
    fun ftsFindsRecipeByIngredient() = runBlocking {
        dao.upsertRecipe(recipe("1", "Sate Ayam", "Ayam", "ayam kacang kecap"))
        dao.upsertRecipe(recipe("2", "Es Teh", "Minuman", "teh gula"))

        val result = dao.observeFts("ayam*", "Semua").first()

        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun favoriteToggleAddsAndRemovesRow() = runBlocking {
        dao.upsertRecipe(recipe("1", "Sate Ayam", "Ayam", "ayam"))

        dao.insertFavorite(FavoriteEntity("1", addedAt = 10L))
        assertTrue(dao.isFavorite("1"))

        dao.deleteFavorite("1")
        assertFalse(dao.isFavorite("1"))
    }

    @Test
    fun planFeedsShoppingListAndCanBeRemoved() = runBlocking {
        dao.upsertRecipe(recipe("1", "Sate Ayam", "Ayam", "ayam"))
        dao.upsertRecipe(recipe("2", "Es Teh", "Minuman", "teh"))
        val ayamId = dao.insertIngredient(IngredientEntity(nama = "ayam"))
        val tehId = dao.insertIngredient(IngredientEntity(nama = "teh"))
        dao.insertLinks(
            listOf(
                RecipeIngredientEntity(recipeId = "1", ingredientId = ayamId, measure = "500 g"),
                RecipeIngredientEntity(recipeId = "2", ingredientId = tehId, measure = "2 sdm")
            )
        )

        dao.insertPlan(PlanEntryEntity(day = 0, recipeId = "1"))
        dao.insertPlan(PlanEntryEntity(day = 2, recipeId = "2"))
        dao.insertPlan(PlanEntryEntity(day = 4, recipeId = "1"))

        val plan = dao.observePlan().first()
        assertEquals(listOf(0, 2, 4), plan.map { it.day })
        assertEquals(listOf("1", "2", "1"), plan.map { it.id })

        val shopping = dao.observeShoppingList().first()
        assertEquals(listOf("ayam", "teh"), shopping.map { it.ingredientName })
        assertEquals("500 g", shopping.first { it.ingredientName == "ayam" }.measure)

        dao.deletePlan(day = 4, recipeId = "1")
        assertEquals(listOf(0, 2), dao.observePlan().first().map { it.day })

        dao.deletePlan(day = 0, recipeId = "1")
        assertEquals(listOf("teh"), dao.observeShoppingList().first().map { it.ingredientName })
    }
}
