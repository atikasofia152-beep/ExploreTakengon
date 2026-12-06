package com.example.exploretakengon.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.model.User
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnRegister.setOnClickListener {
            handleRegister()
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun handleRegister() {
        val username = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val role = if (binding.rbAdmin.isChecked) SessionManager.ROLE_ADMIN else SessionManager.ROLE_USER

        var isValid = true

        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.err_empty_field)
            isValid = false
        } else if (dbHelper.isUsernameTaken(username)) {
            binding.tilUsername.error = getString(R.string.err_username_exists)
            isValid = false
        } else {
            binding.tilUsername.error = null
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.err_empty_field)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.err_invalid_email)
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.err_empty_field)
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.err_password_short)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        if (role == SessionManager.ROLE_ADMIN && dbHelper.hasAdminAccount()) {
            Toast.makeText(this, "Hanya diperbolehkan 1 akun Admin di aplikasi ini. Silakan daftar sebagai Wisatawan (User) atau login sebagai Admin bawaan.", Toast.LENGTH_LONG).show()
            isValid = false
        }

        if (!isValid) return

        val newUser = User(
            username = username,
            email = email,
            role = role
        )

        val result = dbHelper.registerUser(newUser, password)
        if (result > 0) {
            Toast.makeText(this, getString(R.string.msg_register_success), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Registrasi gagal, coba lagi", Toast.LENGTH_SHORT).show()
        }
    }
}
