package com.dapurnusantara.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class MealDbServiceTest {

    @Test
    fun parsesSearchResponse() = runBlocking {
        val server = MockWebServer()
        server.start()
        server.enqueue(
            MockResponse().setBody(
                """{"meals":[{"idMeal":"1","strMeal":"Chicken Curry"}]}"""
            )
        )

        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MealDbService::class.java)

        val response = service.search("chicken")

        assertEquals("Chicken Curry", response.meals?.first()?.get("strMeal"))
        server.shutdown()
    }
}
