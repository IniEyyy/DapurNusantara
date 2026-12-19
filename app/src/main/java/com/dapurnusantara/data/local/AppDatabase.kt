package com.dapurnusantara.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dapurnusantara.data.local.entity.FavoriteEntity
import com.dapurnusantara.data.local.entity.IngredientEntity
import com.dapurnusantara.data.local.entity.PlanEntryEntity
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.entity.RecipeFtsEntity
import com.dapurnusantara.data.local.entity.RecipeIngredientEntity

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        FavoriteEntity::class,
        RecipeFtsEntity::class,
        PlanEntryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `plan_entries` (" +
                        "`day` INTEGER NOT NULL, `recipeId` TEXT NOT NULL, " +
                        "PRIMARY KEY(`day`, `recipeId`), " +
                        "FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_plan_entries_recipeId` " +
                        "ON `plan_entries` (`recipeId`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `prep_time_minutes` INTEGER")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `cook_time_minutes` INTEGER")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `servings` INTEGER")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `difficulty` TEXT")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `rating` REAL")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `photo_credit` TEXT")
            }
        }
    }
}
