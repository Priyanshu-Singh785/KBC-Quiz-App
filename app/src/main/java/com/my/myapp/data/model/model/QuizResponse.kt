package com.my.myapp.data.model.model

import com.google.gson.annotations.SerializedName

/**
 * Data model representing the response from the Open Trivia DB API.
 */
data class QuizResponse(
    @SerializedName("response_code")
    val responseCode: Int,

    @SerializedName("results")
    val results: List<QuizQuestion>
)