package com.anhanguera.fretes

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.anhanguera.fretes.databinding.ActivityLoginBinding
import com.anhanguera.fretes.monitor.CrashLogger
import androidx.core.widget.addTextChangedListener
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        if (prefs.getBoolean("loggedIn", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
        } catch (e: Throwable) {
            Toast.makeText(this, "UI load error: " + e.message, Toast.LENGTH_LONG).show()
            val container = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                setPadding(24,24,24,24)
            }
            val title = android.widget.TextView(this).apply { text = "Freight Management" }
            val email = android.widget.EditText(this).apply { hint = "Email" }
            val pass = android.widget.EditText(this).apply { hint = "Password"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
            val btn = android.widget.Button(this).apply { text = "Login" }
            btn.setOnClickListener {
                val ok = email.text.toString().trim() == "user@test.com" && pass.text.toString() == "123456"
                if (ok) { startActivity(Intent(this, MainActivity::class.java)); finish() } else { Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show() }
            }
            container.addView(title)
            container.addView(email)
            container.addView(pass)
            container.addView(btn)
            setContentView(container)
        }

        val previous = CrashLogger.readStartupCrash(this)
        if (previous != null) {
            Toast.makeText(this, "Last startup crash captured", Toast.LENGTH_LONG).show()
        }

        fun validateEmail(): Boolean {
            val email = binding.editEmail.text?.toString()?.trim() ?: ""
            val ok = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
            setError(binding.inputEmailLayout, if (ok) null else getString(R.string.error_email))
            return ok
        }

        fun validatePassword(): Boolean {
            val pass = binding.editPassword.text?.toString() ?: ""
            val ok = pass.length >= 6
            setError(binding.inputPasswordLayout, if (ok) null else getString(R.string.error_password))
            return ok
        }

        fun updateLoginEnabled() {
            binding.buttonLogin.isEnabled = validateEmail() && validatePassword()
        }
        updateLoginEnabled()

        binding.editEmail.addTextChangedListener { validateEmail(); updateLoginEnabled() }
        binding.editPassword.addTextChangedListener { validatePassword(); updateLoginEnabled() }

        binding.buttonLogin.setOnClickListener {
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString()
            if (email == "user@test.com" && password == "123456") {
                val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                prefs.edit().putBoolean("loggedIn", true).apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, getString(R.string.error_invalid_credentials), Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonSignup.setOnClickListener {
            Toast.makeText(this, "Cadastro indisponível no momento", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setError(layout: TextInputLayout, error: String?) {
        layout.error = error
        layout.isErrorEnabled = error != null
    }
}