package com.example.mytodojournal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mytodojournal.database.AppDatabase
import com.example.mytodojournal.database.User
import com.example.mytodojournal.utils.SecurityUtils
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    private lateinit var usernameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var signUpButton: Button
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        database = AppDatabase.getInstance(this)

        usernameInput = findViewById(R.id.usernameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        signUpButton = findViewById(R.id.signUpButton)

        signUpButton.setOnClickListener {
            handleSignUp()
        }
    }

    private fun handleSignUp() {
        val username = usernameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            // Check if email already exists
            val existingUser = database.userDao().getUserByEmail(email)

            if (existingUser != null) {
                Toast.makeText(this@SignUpActivity, "Email already registered", Toast.LENGTH_SHORT).show()
            } else {
                // Create new user
                createUser(username, email, password)
            }
        }
    }

    private fun createUser(username: String, email: String, password: String) {
        lifecycleScope.launch {
            val passwordHash = SecurityUtils.hashPassword(password)
            val newUser = User(
                username = username,
                email = email,
                passwordHash = passwordHash,
                pinCode = "",
                themePreference = "light",
                createdDate = System.currentTimeMillis()
            )

            database.userDao().insertUser(newUser)

            Toast.makeText(this@SignUpActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}