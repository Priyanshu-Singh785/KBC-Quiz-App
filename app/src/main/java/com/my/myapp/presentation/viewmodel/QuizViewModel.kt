package com.my.myapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.my.myapp.data.model.model.QuizQuestion
import com.my.myapp.data.model.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Data class representing the UI state for the Quiz screen.
 */
data class QuizUiState(
    val isLoading: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val timeLeft: Int = 30,
    val isTimeUp: Boolean = false,
    val isAnswered: Boolean = false,
    val selectedAnswer: String? = null,
    val error: String? = null,
    val isQuizOver: Boolean = false
)

/**
 * ViewModel for the Quiz application, managing the UI state and business logic.
 */
class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: kotlinx.coroutines.Job? = null

    init {
        fetchQuestions()
    }

    /**
     * Fetches questions from the repository and updates the UI state.
     */
    fun fetchQuestions() {
        stopTimer()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            repository.getQuestions()
                .onSuccess { questions ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            questions = questions,
                            currentQuestionIndex = 0,
                            score = 0,
                            isQuizOver = false,
                            timeLeft = 30,
                            isTimeUp = false,
                            isAnswered = false,
                            selectedAnswer = null
                        )
                    }
                    startTimer()
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = exception.message ?: "An unknown error occurred"
                        ) 
                    }
                }
        }
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            _uiState.update { it.copy(timeLeft = 30, isTimeUp = false, isAnswered = false, selectedAnswer = null) }
            while (_uiState.value.timeLeft > 0) {
                kotlinx.coroutines.delay(1000)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
            _uiState.update { it.copy(isTimeUp = true) }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    /**
     * Checks the selected answer against the correct answer and updates the score.
     */
    fun checkAnswer(selectedAnswer: String) {
        stopTimer()
        val currentQuestion = getCurrentQuestion() ?: return
        
        val isCorrect = selectedAnswer == currentQuestion.correctAnswer
        _uiState.update { 
            it.copy(
                isAnswered = true,
                selectedAnswer = selectedAnswer,
                score = if (isCorrect) it.score + 1 else it.score
            ) 
        }
    }

    /**
     * Advances to the next question or marks the quiz as over.
     */
    fun nextQuestion() {
        _uiState.update { state ->
            val nextIndex = state.currentQuestionIndex + 1
            if (nextIndex < state.questions.size) {
                state.copy(
                    currentQuestionIndex = nextIndex, 
                    timeLeft = 30, 
                    isTimeUp = false,
                    isAnswered = false,
                    selectedAnswer = null
                )
            } else {
                state.copy(isQuizOver = true)
            }
        }
        if (!_uiState.value.isQuizOver) {
            startTimer()
        }
    }

    /**
     * Returns the current question based on the index.
     */
    fun getCurrentQuestion(): QuizQuestion? {
        val state = _uiState.value
        return if (state.questions.isNotEmpty() && state.currentQuestionIndex < state.questions.size) {
            state.questions[state.currentQuestionIndex]
        } else {
            null
        }
    }
}
