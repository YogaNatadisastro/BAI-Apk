package com.project.bai_app.ui.signup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.project.bai_app.R
import com.project.bai_app.databinding.ActivitySignUpBinding
import com.project.bai_app.ui.login.LoginActivity
import com.project.bai_app.utils.Helper

class SignUpActivity : AppCompatActivity() {

    private lateinit var bind: ActivitySignUpBinding

    private val viewModel: SignUpViewModel by viewModels {
        SignUpViewModelF.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        bind = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        bind.signupBtn.setOnClickListener {
            val username = bind.username.text.toString().trim()
            val email = bind.emailReg.text.toString().trim()
            val password = bind.passwordReg.text.toString()
            val accessCode = bind.adminCode.text.toString().trim()

            val error = Helper.validateInput(username, email, password)
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.signUp(username, email, password, accessCode)
        }

        bind.loginBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.signUpResult.observe(this) { result ->
            result.onSuccess { response ->
                val roleName = response.role?.roleName ?: "user"
                Toast.makeText(
                    this,
                    "Berhasil daftar sebagai $roleName",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }.onFailure { exception ->
                Toast.makeText(
                    this,
                    "Gagal Daftar Akun: ${Helper.parseApiError(exception)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
