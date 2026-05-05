package com.my.myapp.data.model.repository

import com.my.myapp.data.model.model.QuizQuestion
import com.my.myapp.data.model.remote.QuizApiService

/**
 * Repository class responsible for fetching quiz data.
 * Adheres to clean architecture by abstracting the data source.
 */
class QuizRepository(private val apiService: QuizApiService) {

    /**
     * Fetches a list of quiz questions from the API.
     * 
     * @return A [Result] containing the list of [QuizQuestion] on success, 
     * or an exception on failure.
     */
    suspend fun getQuestions(): Result<List<QuizQuestion>> {
        return try {
            val response = apiService.getQuestions()
            // The Open Trivia DB returns a response_code. 0 usually means success.
            // We could add more specific error handling based on responseCode if needed.
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
