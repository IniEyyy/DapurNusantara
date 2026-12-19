package com.dapurnusantara.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.PlanEntryEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity
import com.dapurnusantara.data.local.model.IngredientLine
import com.dapurnusantara.data.local.model.PlannedRecipe
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.data.local.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query(
        """
        SELECT r.id, r.nama, r.kategori, r.image_url, r.image_local, r.source,
               EXISTS(SELECT 1 FROM favorites f WHERE f.recipe_id = r.id) AS is_favorite
        FROM recipes r
        WHERE (:kategori = 'Semua' OR r.kategori = :kategori)
        ORDER BY r.nama
        """
    )
    fun observeAll(kategori: String): Flow<List<RecipeCard>>

    @Query(
        """
        SELECT r.id, r.nama, r.kategori, r.image_url, r.image_local, r.source,
               EXISTS(SELECT 1 FROM favorites f WHERE f.recipe_id = r.id) AS is_favorite
        FROM recipes r
        JOIN recipes_fts fts ON r.rowid = fts.rowid
        WHERE recipes_fts MATCH :ftsQuery
          AND (:kategori = 'Semua' OR r.kategori = :kategori)
        ORDER BY r.nama
        """
    )
    fun observeFts(ftsQuery: String, kategori: String): Flow<List<RecipeCard>>

    @Query(
        """
        SELECT r.id, r.nama, r.kategori, r.image_url, r.image_local, r.source,
               EXISTS(SELECT 1 FROM favorites f2 WHERE f2.recipe_id = r.id) AS is_favorite
        FROM recipes r
        JOIN favorites f ON f.recipe_id = r.id
        ORDER BY f.added_at DESC
        """
    )
    fun observeFavorites(): Flow<List<RecipeCard>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    fun observeRecipe(id: String): Flow<RecipeEntity?>

    @Query(
        """
        SELECT i.nama, ri.measure FROM recipe_ingredients ri
        JOIN ingredients i ON i.id = ri.ingredient_id
        WHERE ri.recipe_id = :recipeId
        ORDER BY i.nama
        """
    )
    fun observeIngredientLines(recipeId: String): Flow<List<IngredientLine>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipe_id = :recipeId)")
    fun observeIsFavorite(recipeId: String): Flow<Boolean>

    @Query(
        """
        SELECT p.day AS day, r.id, r.nama, r.kategori, r.image_url, r.image_local
        FROM plan_entries p
        JOIN recipes r ON r.id = p.recipeId
        ORDER BY p.day, r.nama
        """
    )
    fun observePlan(): Flow<List<PlannedRecipe>>

    @Query("SELECT day FROM plan_entries WHERE recipeId = :recipeId ORDER BY day")
    fun observePlanDays(recipeId: String): Flow<List<Int>>

    @Query(
        """
        SELECT MIN(p.day) AS day, r.id AS recipe_id, r.nama AS recipe_name,
               i.nama AS ingredient_name, ri.measure AS measure
        FROM plan_entries p
        JOIN recipes r ON r.id = p.recipeId
        JOIN recipe_ingredients ri ON ri.recipe_id = r.id
        JOIN ingredients i ON i.id = ri.ingredient_id
        GROUP BY r.id, i.id, ri.measure
        ORDER BY MIN(p.day), r.nama, i.nama
        """
    )
    fun observeShoppingList(): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipe(id: String): RecipeEntity?

    @Query(
        """
        SELECT i.nama, ri.measure FROM recipe_ingredients ri
        JOIN ingredients i ON i.id = ri.ingredient_id
        WHERE ri.recipe_id = :recipeId
        ORDER BY i.nama
        """
    )
    suspend fun getIngredientLines(recipeId: String): List<IngredientLine>

    @Query("DELETE FROM recipes WHERE source = 'api' AND id NOT IN (:keepIds)")
    suspend fun deleteApiRecipesExcept(keepIds: List<String>)

    @Upsert
    suspend fun upsertRecipe(recipe: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Query("SELECT id FROM ingredients WHERE nama = :nama")
    suspend fun getIngredientId(nama: String): Long?

    @Query("DELETE FROM recipe_ingredients WHERE recipe_id = :recipeId")
    suspend fun deleteLinks(recipeId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinks(links: List<RecipeIngredientEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE recipe_id = :recipeId")
    suspend fun deleteFavorite(recipeId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipe_id = :recipeId)")
    suspend fun isFavorite(recipeId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlan(entry: PlanEntryEntity)

    @Query("DELETE FROM plan_entries WHERE day = :day AND recipeId = :recipeId")
    suspend fun deletePlan(day: Int, recipeId: String)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int
}
