package com.my.myapp.data.model.model

import com.google.gson.annotations.SerializedName

/**
 * Data model representing a quiz question from the Open Trivia DB API.
 */
data class QuizQuestion(
    @SerializedName("question")
    val question: String,

    @SerializedName("correct_answer")
    val correctAnswer: String,

    @SerializedName("incorrect_answers")
    val incorrectAnswers: List<String>
) {
    private var cachedOptions: List<String>? = null

    /**
     * Combines the correct and incorrect answers and shuffles them for display.
     * Caches the result to ensure options don't reshuffle when UI state updates.
     */
    fun getAllOptions(): List<String> {
        if (cachedOptions == null) {
            cachedOptions = (incorrectAnswers + correctAnswer).shuffled()
        }
        return cachedOptions!!
    }
}