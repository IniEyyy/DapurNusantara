package com.dapurnusantara.data

import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.data.local.model.IngredientLine

data class RecipeDetail(
    val recipe: RecipeEntity,
    val ingredients: List<IngredientLine>,
    val isFavorite: Boolean
)
