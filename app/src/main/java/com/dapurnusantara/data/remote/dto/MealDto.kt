package com.dapurnusantara.data.remote.dto

import com.squareup.moshi.Json

typealias MealDto = Map<String, Any?>

data class MealResponse(
    @param:Json(name = "meals") val meals: List<MealDto>?
)
