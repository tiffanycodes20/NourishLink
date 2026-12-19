package com.example.nourishlink

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        val nameLayout = findViewById<TextInputLayout>(R.id.tilName)
        val emailLayout = findViewById<TextInputLayout>(R.id.tilRegisterEmail)
        val passwordLayout = findViewById<TextInputLayout>(R.id.tilRegisterPassword)
        val name = findViewById<TextInputEditText>(R.id.etName)
        val email = findViewById<TextInputEditText>(R.id.etRegisterEmail)
        val password = findViewById<TextInputEditText>(R.id.etRegisterPassword)
        val role = findViewById<MaterialAutoCompleteTextView>(R.id.etRole)
        role.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, listOf("donor", "recipient")))
        role.setText("donor", false)

        findViewById<MaterialButton>(R.id.btnCreateAccount).setOnClickListener {
            val n = name.text?.toString()?.trim().orEmpty()
            val e = email.text?.toString()?.trim().orEmpty()
            val p = password.text?.toString().orEmpty()
            nameLayout.error = null
            emailLayout.error = null
            passwordLayout.error = null
            if (n.isBlank()) { nameLayout.error = "Enter your name"; return@setOnClickListener }
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { emailLayout.error = "Enter a valid email"; return@setOnClickListener }
            if (p.length < 6) { passwordLayout.error = "Use at least 6 characters"; return@setOnClickListener }
            FirebaseRepository.register(n, e, p, role.text.toString()) { success, message ->
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                if (success) {
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
            }
        }
    }
}
