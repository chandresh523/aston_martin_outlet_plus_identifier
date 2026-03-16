package com.example.astonmartinoutlet

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // Variable to track which mode we are in (Default is Sign Up)
    private var isLoginMode = false
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = AppDatabase.getDatabase(this)

        val tvHeader = findViewById<TextView>(R.id.tvHeader)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnAction = findViewById<Button>(R.id.btnMainAction)
        val tvSwitch = findViewById<TextView>(R.id.tvSwitchMode)

        // 1. Handle the Toggle Switch (Sign Up <-> Log In)
        tvSwitch.setOnClickListener {
            isLoginMode = !isLoginMode // Flip the boolean

            if (isLoginMode) {
                // Switch to Login UI
                tvHeader.text = "WELCOME BACK"
                btnAction.text = "LOG IN"
                tvSwitch.text = "Don't have an account? Sign Up"
            } else {
                // Switch to Sign Up UI
                tvHeader.text = "CREATE ACCOUNT"
                btnAction.text = "SIGN UP"
                tvSwitch.text = "Already have an account? Log In"
            }
        }

        // 2. Handle the Button Click
        btnAction.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existingUser = db.appDao().getUser(email)

                if (isLoginMode) {
                    // --- LOGGING IN ---
                    if (existingUser != null && existingUser.password == password) {
                        Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()
                        goToMain(email) // Pass the email!
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid Email or Password", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // --- SIGNING UP ---
                    if (existingUser == null) {
                        val newUser = User(email, password)
                        db.appDao().registerUser(newUser)
                        Toast.makeText(this@LoginActivity, "Account Created!", Toast.LENGTH_SHORT).show()
                        goToMain(email) // Pass the email!
                    } else {
                        Toast.makeText(this@LoginActivity, "User already exists! Please Log In.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun goToMain(email: String) {
        val intent = Intent(this, MainActivity::class.java)
        // IMPORTANT: We pass the email to MainActivity so we know who is adding items
        intent.putExtra("USER_EMAIL", email)
        startActivity(intent)
        finish()
    }
}