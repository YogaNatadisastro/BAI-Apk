package com.project.bai_app.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.project.bai_app.databinding.ActivityLoginBinding
import com.project.bai_app.di.api.ApiClient
import com.project.bai_app.ui.adminPage.BaseAdminActivity
import com.project.bai_app.ui.signup.SignUpActivity
import com.project.bai_app.ui.userPage.BaseUserActivity
import com.project.bai_app.utils.Helper
import com.project.bai_app.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var bind: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelF.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setupAction()
        setupObservers()
    }

    private fun setupAction() {
        bind.apply {
            loginBtn.setOnClickListener {
                val username = email.text.toString().trim()
                val password = password.text.toString().trim()

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Username dan password tidak boleh kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                viewModel.login(username, password)
                Log.d("LoginActivity", "Login request sent for user: $username")
            }

            signUpBtn.setOnClickListener {
                val intent = Intent(this@LoginActivity, SignUpActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { result ->
            result.onSuccess { response ->
                val userId = response.user?.id ?: 0
                val roleId = response.user?.role?.id ?: 0
                val username = response.user?.username.orEmpty()
                val roleName = response.user?.role?.roleName.orEmpty()
                val accessToken = response.accessToken.orEmpty()

                SessionManager(this).saveSession(
                    userId = userId,
                    roleId = roleId,
                    username = username,
                    roleName = roleName,
                    accessToken = accessToken
                )
                ApiClient.authToken = accessToken

                Toast.makeText(this, "Login Berhasil ($username)", Toast.LENGTH_SHORT).show()
                navigateToMain(roleName, roleId)
            }.onFailure { exception ->
                val message = Helper.parseApiError(exception)
                Toast.makeText(
                    this,
                    "Login gagal: $message",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("LoginActivity", "Login Error: $message")
            }
        }
    }

    private fun navigateToMain(roleName: String, roleId: Int) {
        val isPsychologist = when {
            roleName.equals("psychiatrist", ignoreCase = true) ||
                roleName.equals("psychologist", ignoreCase = true) -> true
            roleName.equals("patient", ignoreCase = true) -> false
            else -> roleId == 1
        }
        val intent = if (isPsychologist) {
            Intent(this, BaseAdminActivity::class.java)
        } else {
            Intent(this, BaseUserActivity::class.java)
        }

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
