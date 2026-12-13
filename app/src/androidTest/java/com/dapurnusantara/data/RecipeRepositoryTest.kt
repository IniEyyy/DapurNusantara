package com.dapurnusantara.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dapurnusantara.data.local.AppDatabase
import com.dapurnusantara.data.local.FtsTriggerCallback
import com.dapurnusantara.data.remote.MealDbService
import com.dapurnusantara.data.remote.dto.MealDto
import com.dapurnusantara.data.remote.dto.MealResponse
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

    private class FakeApi(private val meals: List<MealDto>) : MealDbService {
        override suspend fun search(query: String): MealResponse = MealResponse(meals)
        override suspend fun lookup(id: String): MealResponse =
            MealResponse(meals.filter { it["idMeal"] == id })
        override suspend fun random(): MealResponse = MealResponse(meals)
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

    @Test
    fun refreshSearchPersistsRecipeAndIngredients() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val api = FakeApi(
            listOf(
                mapOf(
                    "idMeal" to "1",
                    "strMeal" to "Chicken Curry",
                    "strIngredient1" to "Chicken",
                    "strMeasure1" to "1 kg"
                )
            )
        )
        val repo = RecipeRepository(
            db, db.recipeDao(), api, SeedLoader(context, moshi), Dispatchers.Unconfined
        )

        assertTrue(repo.refreshSearch("chicken").isSuccess)

        val cards = db.recipeDao().observeAll("Semua").first()
        assertEquals(listOf("Chicken Curry"), cards.map { it.nama })
        assertEquals(1, db.recipeDao().getIngredientLines("1").size)
    }

    @Test
    fun seedRunsOnlyWhenTableIsEmpty() = runBlocking {
        val first = repository.seedIfEmpty()
        val second = repository.seedIfEmpty()

        assertTrue(first >= 25)
        assertEquals(0, second)
        assertEquals(first, db.recipeDao().countRecipes())
    }

    @Test
    fun indonesianSearchFindsEnglishRecipe() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val api = FakeApi(
            listOf(
                mapOf("idMeal" to "1", "strMeal" to "Chicken Curry", "strIngredient1" to "Chicken")
            )
        )
        val repo = RecipeRepository(
            db, db.recipeDao(), api, SeedLoader(context, moshi), Dispatchers.Unconfined
        )
        repo.refreshSearch("chicken")

        val cards = repo.observeSearch("ayam", "Semua").first()

        assertEquals(listOf("Chicken Curry"), cards.map { it.nama })
    }
}
