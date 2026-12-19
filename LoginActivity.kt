package com.example.nourishlink

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseRepository.auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_login)
        val emailLayout = findViewById<TextInputLayout>(R.id.tilEmail)
        val passwordLayout = findViewById<TextInputLayout>(R.id.tilPassword)
        val email = findViewById<TextInputEditText>(R.id.etEmail)
        val password = findViewById<TextInputEditText>(R.id.etPassword)
        findViewById<MaterialButton>(R.id.btnLogin).setOnClickListener {
            val e = email.text?.toString()?.trim().orEmpty()
            val p = password.text?.toString().orEmpty()
            emailLayout.error = null
            passwordLayout.error = null
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                emailLayout.error = "Enter a valid email address"
                return@setOnClickListener
            }
            if (p.length < 6) {
                passwordLayout.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            FirebaseRepository.login(e, p) { success, message ->
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                if (success) {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }
        findViewById<MaterialButton>(R.id.btnGuest).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).putExtra("guest_mode", true))
            finish()
        }
        findViewById<MaterialButton>(R.id.btnRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
