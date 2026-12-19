package com.dapurnusantara.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedLoaderTest {

    private lateinit var context: Context
    private lateinit var recipes: List<SeedRecipe>

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        recipes = SeedLoader(context, moshi).load()
    }

    @Test
    fun seedHasAtLeast25CompleteRecipes() {
        assertTrue("seed count ${recipes.size}", recipes.size >= 25)
        assertEquals(recipes.size, recipes.map { it.id }.distinct().size)
        recipes.forEach {
            assertTrue(it.nama.isNotBlank())
            assertTrue(it.instruksi.isNotBlank())
            assertTrue(it.ingredients.size >= 3)
            assertTrue(it.photoCredit.orEmpty().isNotBlank())
        }
    }

    @Test
    fun seedImagesExistInAssets() {
        recipes.forEach { recipe ->
            val path = recipe.imageLocal ?: return@forEach
            context.assets.open(path).use { }
        }
    }
}
