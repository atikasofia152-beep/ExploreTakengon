package com.example.exploretakengon.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.ActivityLoginBinding
import com.example.exploretakengon.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnLogin.setOnClickListener {
            handleLogin()
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        var isValid = true

        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilUsername.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        if (!isValid) return

        val user = dbHelper.loginUser(username, password)
        if (user != null) {
            sessionManager.createLoginSession(
                userId = user.id,
                username = user.username,
                email = user.email,
                role = user.role
            )
            Toast.makeText(this, "Selamat datang, ${user.username}!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, getString(R.string.err_login_failed), Toast.LENGTH_LONG).show()
            binding.tilPassword.error = getString(R.string.err_login_failed)
        }
    }
}
