package com.dapurnusantara.data.remote

import com.dapurnusantara.data.remote.dto.MealResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbService {

    @GET("search.php")
    suspend fun search(@Query("s") query: String): MealResponse

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): MealResponse

    @GET("random.php")
    suspend fun random(): MealResponse
}
