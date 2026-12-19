package com.dapurnusantara.data

import androidx.room.withTransaction
import com.dapurnusantara.data.local.AppDatabase
import com.dapurnusantara.data.local.RecipeDao
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.PlanEntryEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity
import com.dapurnusantara.data.local.model.PlannedRecipe
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.data.local.model.ShoppingItem
import com.dapurnusantara.data.remote.DummyJsonService
import com.dapurnusantara.data.remote.DummyRecipeMapper
import com.dapurnusantara.data.remote.IngredientParser
import com.dapurnusantara.data.remote.ParsedIngredient
import com.dapurnusantara.data.remote.ParsedRecipe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

data class ManualRecipeDraft(
    val nama: String,
    val kategori: String?,
    val ingredientLines: List<String>,
    val instructions: List<String>,
    val imageLocal: String?
)

class RecipeRepository(
    private val db: AppDatabase,
    private val dao: RecipeDao,
    private val api: DummyJsonService,
    private val seedLoader: SeedLoader,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val now: () -> Long = System::currentTimeMillis,
    private val random: Random = Random.Default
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

    fun observePlan(): Flow<List<PlannedRecipe>> = dao.observePlan()

    fun observePlanDays(recipeId: String): Flow<List<Int>> = dao.observePlanDays(recipeId)

    fun observeShoppingList(): Flow<List<ShoppingItem>> = dao.observeShoppingList()

    fun observeDetail(id: String): Flow<RecipeDetail?> = combine(
        dao.observeRecipe(id),
        dao.observeIngredientLines(id),
        dao.observeIsFavorite(id)
    ) { recipe, lines, favorite ->
        recipe?.let { RecipeDetail(it, lines, favorite) }
    }

    suspend fun refreshRecipes(): Result<Unit> = withContext(io) {
        runCatching {
            val parsed = fetchRemote()
            if (parsed.isEmpty()) error("Resep internet kosong")
            db.withTransaction {
                dao.deleteApiRecipesExcept(parsed.map { it.entity.id })
                parsed.forEach { upsertParsedInTransaction(it) }
            }
        }
    }

    suspend fun getRandomRecipe(): Result<String> = withContext(io) {
        runCatching {
            val parsedList = fetchRemote()
            if (parsedList.isEmpty()) error("Resep acak kosong")
            val parsed = parsedList[random.nextInt(parsedList.size)]
            upsertParsed(parsed)
            parsed.entity.id
        }
    }

    suspend fun addManualRecipe(draft: ManualRecipeDraft): Result<String> = withContext(io) {
        runCatching {
            val nama = draft.nama.trim()
            require(nama.isNotEmpty()) { "Nama resep kosong" }
            val ingredients = IngredientParser.parse(draft.ingredientLines)
            require(ingredients.isNotEmpty()) { "Bahan resep kosong" }
            val steps = draft.instructions.map { it.trim() }.filter { it.isNotBlank() }
            require(steps.isNotEmpty()) { "Langkah resep kosong" }

            val id = "manual-${UUID.randomUUID()}"
            val entity = RecipeEntity(
                id = id,
                nama = nama,
                kategori = draft.kategori?.trim()?.takeIf { it.isNotBlank() },
                area = null,
                instruksi = steps.joinToString("\n"),
                imageUrl = null,
                imageLocal = draft.imageLocal,
                bahanText = IngredientParser.toSearchText(ingredients),
                source = "manual",
                updatedAt = now()
            )
            upsertParsed(ParsedRecipe(entity, ingredients))
            id
        }
    }

    suspend fun setFavorite(recipeId: String, favorite: Boolean) = withContext(io) {
        if (favorite) {
            dao.insertFavorite(FavoriteEntity(recipeId, now()))
        } else {
            dao.deleteFavorite(recipeId)
        }
    }

    suspend fun addToPlan(recipeId: String, day: Int) = withContext(io) {
        dao.insertPlan(PlanEntryEntity(day = day, recipeId = recipeId))
    }

    suspend fun removeFromPlan(recipeId: String, day: Int) = withContext(io) {
        dao.deletePlan(day = day, recipeId = recipeId)
    }

    suspend fun seedMissing(): Int = withContext(io) {
        val seeds = seedLoader.load()
        var inserted = 0
        seeds.forEach { seed ->
            val existing = dao.getRecipe(seed.id)
            if (existing != null && existing.photoCredit != null) return@forEach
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
                updatedAt = now(),
                photoCredit = seed.photoCredit
            )
            upsertParsed(ParsedRecipe(entity, ingredients))
            inserted++
        }
        inserted
    }

    private suspend fun fetchRemote(): List<ParsedRecipe> =
        api.recipes(limit = 0).recipes.orEmpty()
            .mapNotNull { DummyRecipeMapper.toParsedRecipe(it, now()) }

    private suspend fun upsertParsed(parsed: ParsedRecipe) = db.withTransaction {
        upsertParsedInTransaction(parsed)
    }

    private suspend fun upsertParsedInTransaction(parsed: ParsedRecipe) {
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
