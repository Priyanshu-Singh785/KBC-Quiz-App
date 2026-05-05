package com.my.myapp.data.model.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object for Retrofit client initialization.
 */
object RetrofitClient {
    private const val BASE_URL = "https://opentdb.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Lazy-initialized instance of [QuizApiService].
     */
    val api: QuizApiService by lazy {
        retrofit.create(QuizApiService::class.java)
    }
}
