package com.dapurnusantara.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.entity.RecipeFtsEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        FavoriteEntity::class,
        RecipeFtsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
}
