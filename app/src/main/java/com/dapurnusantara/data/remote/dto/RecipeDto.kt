package com.dapurnusantara.data.remote.dto

data class RecipeListResponse(
    val recipes: List<RecipeDto>? = null,
    val total: Int? = null
)

data class RecipeDto(
    val id: Int? = null,
    val name: String? = null,
    val ingredients: List<String>? = null,
    val instructions: List<String>? = null,
    val prepTimeMinutes: Int? = null,
    val cookTimeMinutes: Int? = null,
    val servings: Int? = null,
    val difficulty: String? = null,
    val cuisine: String? = null,
    val tags: List<String>? = null,
    val image: String? = null,
    val rating: Double? = null,
    val mealType: List<String>? = null
)
