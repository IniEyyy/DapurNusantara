package com.dapurnusantara.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class DummyJsonServiceTest {

    @Test
    fun parsesRecipeListResponse() = runBlocking {
        val server = MockWebServer()
        server.start()
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "recipes": [
                    {
                      "id": 1,
                      "name": "Classic Margherita Pizza",
                      "cuisine": "Italian",
                      "prepTimeMinutes": 20,
                      "rating": 4.6
                    }
                  ],
                  "total": 1,
                  "skip": 0,
                  "limit": 0
                }
                """.trimIndent()
            )
        )

        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DummyJsonService::class.java)

        val response = service.recipes(limit = 0)

        val recipe = response.recipes?.first()
        assertEquals(1, recipe?.id)
        assertEquals("Classic Margherita Pizza", recipe?.name)
        assertEquals("Italian", recipe?.cuisine)
        assertEquals(20, recipe?.prepTimeMinutes)
        assertEquals(4.6, recipe?.rating)
        val request = server.takeRequest()
        assertTrue(request.path.orEmpty().startsWith("/recipes"))
        assertTrue(request.path.orEmpty().contains("limit=0"))
        server.shutdown()
    }
}
