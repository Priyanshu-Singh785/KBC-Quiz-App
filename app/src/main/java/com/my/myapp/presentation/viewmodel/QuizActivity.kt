package com.my.myapp.presentation.viewmodel

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.my.myapp.data.model.remote.RetrofitClient
import com.my.myapp.data.model.repository.QuizRepository
import com.my.myapp.databinding.ActivityQuizBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private lateinit var viewModel: QuizViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = QuizRepository(RetrofitClient.api)
        val factory = QuizViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[QuizViewModel::class.java]

        val playerName = intent.getStringExtra("PLAYER_NAME") ?: "Guest"
        binding.tvPlayerName.text = "Player: $playerName"

        binding.btnLogout.setOnClickListener {
            val sharedPref = getSharedPreferences("KBC_PREFS", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                remove("PLAYER_NAME")
                apply()
            }
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        setupObservers()
        setupListeners()
    }

    private var lastQuestionIndex = -1

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                binding.tvScore.text = getString(com.my.myapp.R.string.score_format, state.score)
                binding.tvTimer.text = getString(com.my.myapp.R.string.timer_format, state.timeLeft)
                
                if (state.isLoading) {
                    binding.tvQuestion.text = getString(com.my.myapp.R.string.loading)
                    setButtonsEnabled(false)
                    binding.tvTimer.visibility = View.GONE
                } else if (state.error != null) {
                    binding.tvQuestion.text = getString(com.my.myapp.R.string.error_format, state.error)
                    setButtonsEnabled(false)
                    binding.tvTimer.visibility = View.GONE
                } else if (state.isQuizOver) {
                    val isGoodScore = state.score >= (state.questions.size * 0.7)
                    binding.tvQuestion.text = if (isGoodScore) {
                        getString(com.my.myapp.R.string.quiz_over_congrats_format, state.score, state.questions.size)
                    } else {
                        getString(com.my.myapp.R.string.quiz_over_format, state.score, state.questions.size)
                    }
                    
                    setButtonsEnabled(false)
                    binding.btnNext.text = getString(com.my.myapp.R.string.restart)
                    binding.btnNext.visibility = View.VISIBLE
                    binding.btnExit.visibility = View.VISIBLE
                    binding.tvTimer.visibility = View.GONE
                    binding.tvScore.visibility = View.GONE
                    binding.ivLogo.visibility = View.GONE
                    binding.tvPlayerName.visibility = View.GONE
                    binding.btnLogout.visibility = View.GONE
                    
                    binding.btnOption1.visibility = View.INVISIBLE
                    binding.btnOption2.visibility = View.INVISIBLE
                    binding.btnOption3.visibility = View.INVISIBLE
                    binding.btnOption4.visibility = View.INVISIBLE
                    lastQuestionIndex = -1
                } else if (state.isTimeUp || state.isAnswered) {
                    if (state.isTimeUp) {
                        binding.tvTimer.text = getString(com.my.myapp.R.string.time_up)
                    }
                    setButtonsEnabled(false)
                    binding.btnNext.visibility = View.VISIBLE
                    showCorrectAnswer()
                    
                    state.selectedAnswer?.let { selected ->
                        val currentQuestion = viewModel.getCurrentQuestion()
                        if (currentQuestion != null && selected != currentQuestion.correctAnswer) {
                            highlightWrongAnswer(selected)
                        }
                    }
                } else if (state.questions.isNotEmpty()) {
                    binding.tvTimer.visibility = View.VISIBLE
                    val currentQuestion = viewModel.getCurrentQuestion()
                    currentQuestion?.let { question ->
                        if (lastQuestionIndex != state.currentQuestionIndex) {
                            lastQuestionIndex = state.currentQuestionIndex
                            val questionNum = state.currentQuestionIndex + 1
                            val totalQuestions = state.questions.size
                            val questionText = "Question $questionNum/$totalQuestions\n\n${Html.fromHtml(question.question, Html.FROM_HTML_MODE_LEGACY)}"
                            binding.tvQuestion.text = questionText

                            val options = question.getAllOptions()
                            
                            binding.btnOption1.text = Html.fromHtml(options.getOrNull(0) ?: "", Html.FROM_HTML_MODE_LEGACY)
                            binding.btnOption2.text = Html.fromHtml(options.getOrNull(1) ?: "", Html.FROM_HTML_MODE_LEGACY)
                            binding.btnOption3.text = Html.fromHtml(options.getOrNull(2) ?: "", Html.FROM_HTML_MODE_LEGACY)
                            binding.btnOption4.text = Html.fromHtml(options.getOrNull(3) ?: "", Html.FROM_HTML_MODE_LEGACY)
                            
                            binding.btnOption1.visibility = if (options.size > 0) View.VISIBLE else View.INVISIBLE
                            binding.btnOption2.visibility = if (options.size > 1) View.VISIBLE else View.INVISIBLE
                            binding.btnOption3.visibility = if (options.size > 2) View.VISIBLE else View.INVISIBLE
                            binding.btnOption4.visibility = if (options.size > 3) View.VISIBLE else View.INVISIBLE
                            
                            resetButtonColors()
                            setButtonsEnabled(true)
                            binding.tvScore.visibility = View.VISIBLE
                            binding.ivLogo.visibility = View.VISIBLE
                            binding.btnNext.text = getString(com.my.myapp.R.string.next_question)
                            binding.btnNext.visibility = View.INVISIBLE
                        }
                    }
                }
            }
        }
    }

    private fun showCorrectAnswer() {
        val currentQuestion = viewModel.getCurrentQuestion()
        val correctAnswer = Html.fromHtml(currentQuestion?.correctAnswer ?: "", Html.FROM_HTML_MODE_LEGACY).toString()
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { button ->
            if (button.text.toString() == correctAnswer) {
                button.backgroundTintList = null
                button.setBackgroundColor(ContextCompat.getColor(this, com.my.myapp.R.color.kbc_correct))
            }
        }
    }

    private fun setupListeners() {
        binding.btnOption1.setOnClickListener { onOptionSelected(binding.btnOption1.text.toString()) }
        binding.btnOption2.setOnClickListener { onOptionSelected(binding.btnOption2.text.toString()) }
        binding.btnOption3.setOnClickListener { onOptionSelected(binding.btnOption3.text.toString()) }
        binding.btnOption4.setOnClickListener { onOptionSelected(binding.btnOption4.text.toString()) }

        binding.btnNext.setOnClickListener {
            if (viewModel.uiState.value.isQuizOver) {
                binding.btnExit.visibility = View.GONE
                binding.tvPlayerName.visibility = View.VISIBLE
                binding.btnLogout.visibility = View.VISIBLE
                viewModel.fetchQuestions()
            } else {
                viewModel.nextQuestion()
            }
        }

        binding.btnExit.setOnClickListener {
            finishAffinity()
        }
    }

    private fun onOptionSelected(selectedAnswer: String) {
        viewModel.checkAnswer(selectedAnswer)
        setButtonsEnabled(false)
        binding.btnNext.visibility = View.VISIBLE
        
        val currentQuestion = viewModel.getCurrentQuestion()
        val correctAnswer = Html.fromHtml(currentQuestion?.correctAnswer ?: "", Html.FROM_HTML_MODE_LEGACY).toString()
        
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        
        buttons.forEach { button ->
            val buttonText = button.text.toString()
            button.backgroundTintList = null
            if (buttonText == correctAnswer) {
                button.setBackgroundColor(ContextCompat.getColor(this, com.my.myapp.R.color.kbc_correct))
            } else if (buttonText == selectedAnswer) {
                button.setBackgroundColor(ContextCompat.getColor(this, com.my.myapp.R.color.kbc_wrong))
            }
        }

        if (selectedAnswer == correctAnswer) {
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Wrong! Correct: $correctAnswer", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { it.isEnabled = enabled }
    }

    private fun resetButtonColors() {
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { 
            it.backgroundTintList = null 
            it.setBackgroundResource(com.my.myapp.R.drawable.kbc_button_bg)
        }
    }

    private fun highlightWrongAnswer(selected: String) {
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { button ->
            if (button.text.toString() == selected) {
                button.backgroundTintList = null
                button.setBackgroundResource(com.my.myapp.R.drawable.kbc_wrong_bg)
            }
        }
    }
}

class QuizViewModelFactory(private val repository: QuizRepository) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
