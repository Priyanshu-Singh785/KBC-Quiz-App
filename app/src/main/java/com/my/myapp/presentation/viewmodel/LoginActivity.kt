package com.my.myapp.presentation.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.my.myapp.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if user is already logged in
        val sharedPref = getSharedPreferences("KBC_PREFS", Context.MODE_PRIVATE)
        val savedName = sharedPref.getString("PLAYER_NAME", null)
        
        if (savedName != null) {
            startQuiz(savedName)
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartQuiz.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            
            if (name.isNotEmpty() && name.length >= 3 && phone.length == 10) {
                // Save login state
                with(sharedPref.edit()) {
                    putString("PLAYER_NAME", name)
                    putString("PLAYER_PHONE", phone)
                    putBoolean("IS_LOGGED_IN", true)
                    apply()
                }
                startQuiz(name)
            } else if (name.isEmpty() || name.length < 3) {
                Toast.makeText(this, "Please enter a valid name (min 3 chars)", Toast.LENGTH_SHORT).show()
            } else if (phone.length != 10) {
                Toast.makeText(this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startQuiz(name: String) {
        val intent = Intent(this, QuizActivity::class.java)
        intent.putExtra("PLAYER_NAME", name)
        startActivity(intent)
        finish()
    }
}