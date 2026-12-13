package com.dapurnusantara.di

import android.content.Context
import androidx.room.Room
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.data.SeedLoader
import com.dapurnusantara.data.local.AppDatabase
import com.dapurnusantara.data.local.FtsTriggerCallback
import com.dapurnusantara.data.remote.MealDbService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer(context: Context) {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private val api: MealDbService = Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(MealDbService::class.java)

    val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "dapurnusantara.db"
    ).addCallback(FtsTriggerCallback()).build()

    val repository = RecipeRepository(
        db = database,
        dao = database.recipeDao(),
        api = api,
        seedLoader = SeedLoader(context.applicationContext, moshi)
    )
}
