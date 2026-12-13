package com.dapurnusantara.data

import androidx.room.withTransaction
import com.dapurnusantara.data.local.AppDatabase
import com.dapurnusantara.data.local.RecipeDao
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.data.remote.IngredientParser
import com.dapurnusantara.data.remote.MealDbService
import com.dapurnusantara.data.remote.MealMapper
import com.dapurnusantara.data.remote.ParsedIngredient
import com.dapurnusantara.data.remote.ParsedRecipe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class RecipeRepository(
    private val db: AppDatabase,
    private val dao: RecipeDao,
    private val api: MealDbService,
    private val seedLoader: SeedLoader,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val now: () -> Long = System::currentTimeMillis
) {

    fun observeSearch(query: String, kategori: String): Flow<List<RecipeCard>> {
        val trimmed = query.trim()
        val ftsQuery = toFtsQuery(trimmed)
        return if (trimmed.isBlank() || ftsQuery.isBlank()) {
            dao.observeAll(kategori)
        } else {
            dao.observeFts(ftsQuery, kategori)
        }
    }

    fun observeFavorites(): Flow<List<RecipeCard>> = dao.observeFavorites()

    fun observeDetail(id: String): Flow<RecipeDetail?> = combine(
        dao.observeRecipe(id),
        dao.observeIngredientLines(id),
        dao.observeIsFavorite(id)
    ) { recipe, lines, favorite ->
        recipe?.let { RecipeDetail(it, lines, favorite) }
    }

    suspend fun refreshSearch(query: String): Result<Unit> = withContext(io) {
        runCatching {
            val meals = api.search(query.trim()).meals.orEmpty()
            meals.mapNotNull { MealMapper.toParsedRecipe(it, now()) }
                .forEach { upsertParsed(it) }
        }
    }

    suspend fun getRandomRecipe(): Result<String> = withContext(io) {
        runCatching {
            val meal = api.random().meals?.firstOrNull()
                ?: error("Resep acak kosong")
            val parsed = MealMapper.toParsedRecipe(meal, now())
                ?: error("Resep acak tidak valid")
            upsertParsed(parsed)
            parsed.entity.id
        }
    }

    suspend fun setFavorite(recipeId: String, favorite: Boolean) = withContext(io) {
        if (favorite) {
            dao.insertFavorite(FavoriteEntity(recipeId, now()))
        } else {
            dao.deleteFavorite(recipeId)
        }
    }

    suspend fun seedIfEmpty(): Int = withContext(io) {
        if (dao.countRecipes() > 0) return@withContext 0
        val seeds = seedLoader.load()
        seeds.forEach { seed ->
            val ingredients = seed.ingredients.map {
                ParsedIngredient(it.nama.trim().lowercase(), it.measure)
            }
            val entity = RecipeEntity(
                id = seed.id,
                nama = seed.nama,
                kategori = seed.kategori,
                area = seed.area,
                instruksi = seed.instruksi,
                imageUrl = null,
                imageLocal = seed.imageLocal,
                bahanText = IngredientParser.toSearchText(ingredients),
                source = "seed",
                updatedAt = now()
            )
            upsertParsed(ParsedRecipe(entity, ingredients))
        }
        seeds.size
    }

    private suspend fun upsertParsed(parsed: ParsedRecipe) = db.withTransaction {
        dao.upsertRecipe(parsed.entity)
        dao.deleteLinks(parsed.entity.id)

        val links = parsed.ingredients.mapNotNull { ingredient ->
            val name = ingredient.nama.trim().lowercase()
            if (name.isBlank()) return@mapNotNull null

            val ingredientId = dao.getIngredientId(name) ?: run {
                val inserted = dao.insertIngredient(IngredientEntity(nama = name))
                if (inserted > 0) inserted else dao.getIngredientId(name)
            } ?: return@mapNotNull null

            RecipeIngredientEntity(
                recipeId = parsed.entity.id,
                ingredientId = ingredientId,
                measure = ingredient.measure
            )
        }
        dao.insertLinks(links)
    }

    private fun toFtsQuery(raw: String): String =
        raw.split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { "$it*" }
}
