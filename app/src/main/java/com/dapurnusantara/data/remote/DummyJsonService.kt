package com.dapurnusantara.data.remote

import com.dapurnusantara.data.remote.dto.RecipeListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface DummyJsonService {

    @GET("recipes")
    suspend fun recipes(@Query("limit") limit: Int = 0): RecipeListResponse
}
