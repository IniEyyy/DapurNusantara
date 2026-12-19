package com.dapurnusantara.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dapurnusantara.data.local.AppDatabase
import com.dapurnusantara.data.local.FtsTriggerCallback
import com.dapurnusantara.data.remote.DummyJsonService
import com.dapurnusantara.data.remote.dto.RecipeDto
import com.dapurnusantara.data.remote.dto.RecipeListResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: RecipeRepository

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private class FakeApi(private val recipes: List<RecipeDto>) : DummyJsonService {
        override suspend fun recipes(limit: Int): RecipeListResponse =
            RecipeListResponse(recipes)
    }

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addCallback(FtsTriggerCallback())
            .allowMainThreadQueries()
            .build()
        repository = RecipeRepository(
            db = db,
            dao = db.recipeDao(),
            api = FakeApi(emptyList()),
            seedLoader = SeedLoader(context, moshi),
            io = Dispatchers.Unconfined
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun chickenCurry() = RecipeDto(
        id = 1,
        name = "Chicken Curry",
        ingredients = listOf("Chicken, 1 kg"),
        instructions = listOf("Cook the chicken."),
        image = "https://cdn.dummyjson.com/recipe-images/1.webp"
    )

    @Test
    fun refreshRecipesPersistsRecipeAndIngredients() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = RecipeRepository(
            db, db.recipeDao(), FakeApi(listOf(chickenCurry())),
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )

        assertTrue(repo.refreshRecipes().isSuccess)

        val cards = db.recipeDao().observeAll("Semua").first()
        assertEquals(listOf("Chicken Curry"), cards.map { it.nama })
        assertEquals(1, db.recipeDao().getIngredientLines("1").size)
    }

    @Test
    fun refreshRecipesTwiceUpdatesExistingRecipe() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val api = FakeApi(listOf(chickenCurry()))
        val repo = RecipeRepository(
            db, db.recipeDao(), api,
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )

        assertTrue(repo.refreshRecipes().isSuccess)
        assertTrue(repo.refreshRecipes().isSuccess)

        val cards = db.recipeDao().observeAll("Semua").first()
        assertEquals(listOf("Chicken Curry"), cards.map { it.nama })
        assertEquals(listOf("1"), db.recipeDao().observeFts("chicken*", "Semua").first().map { it.id })
    }

    @Test
    fun refreshRecipesDropsStaleApiRecipes() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = RecipeRepository(
            db, db.recipeDao(), FakeApi(listOf(chickenCurry())),
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )
        assertTrue(repo.seedMissing() > 0)
        val first = RecipeRepository(
            db, db.recipeDao(), FakeApi(listOf(chickenCurry(), RecipeDto(id = 2, name = "Old Soup"))),
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )
        assertTrue(first.refreshRecipes().isSuccess)
        assertTrue(repo.refreshRecipes().isSuccess)

        val cards = db.recipeDao().observeAll("Semua").first()
        assertTrue(cards.any { it.id == "1" })
        assertTrue(cards.none { it.id == "2" })
        assertTrue(cards.any { it.source == "seed" })
    }

    @Test
    fun seedRunsOnlyForMissingRecipes() = runBlocking {
        val first = repository.seedMissing()
        val second = repository.seedMissing()

        assertTrue(first >= 25)
        assertEquals(0, second)
        assertEquals(first, db.recipeDao().countRecipes())
    }

    @Test
    fun manualRecipePersistsAndSurvivesRefresh() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = RecipeRepository(
            db, db.recipeDao(), FakeApi(listOf(chickenCurry())),
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )
        val id = repo.addManualRecipe(
            ManualRecipeDraft(
                nama = "Sambal Terasi",
                kategori = "Lainnya",
                ingredientLines = listOf("Cabai merah, 10 buah", "Terasi, 1 sdt"),
                instructions = listOf("Haluskan cabai.", "Goreng sebentar."),
                imageLocal = null
            )
        ).getOrThrow()

        assertTrue(repo.refreshRecipes().isSuccess)

        val cards = repo.observeSearch("sambal", "Semua").first()
        assertEquals(listOf("Sambal Terasi"), cards.map { it.nama })
        assertEquals("manual", cards.single().source)
        assertEquals(2, db.recipeDao().getIngredientLines(id).size)
    }

    @Test
    fun indonesianSearchFindsEnglishRecipe() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = RecipeRepository(
            db, db.recipeDao(), FakeApi(listOf(chickenCurry())),
            SeedLoader(context, moshi), Dispatchers.Unconfined
        )
        repo.refreshRecipes()

        val cards = repo.observeSearch("ayam", "Semua").first()

        assertEquals(listOf("Chicken Curry"), cards.map { it.nama })
    }
}
