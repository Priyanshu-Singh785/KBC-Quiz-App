package com.my.myapp.data.model.remote

import com.my.myapp.data.model.model.QuizResponse
import retrofit2.http.GET

/**
 * Retrofit API interface for the Open Trivia DB.
 */
interface QuizApiService {

    @GET("api.php?amount=10&type=multiple")
    suspend fun getQuestions(): QuizResponse
}
