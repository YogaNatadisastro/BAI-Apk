package com.project.bai_app.ui.userPage

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.project.bai_app.R
import com.project.bai_app.databinding.ActivityBaseUserBinding
import com.project.bai_app.di.api.ApiClient
import com.project.bai_app.ui.login.LoginActivity
import com.project.bai_app.utils.SessionManager

class BaseUserActivity : AppCompatActivity() {

    private lateinit var bind: ActivityBaseUserBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivityBaseUserBinding.inflate(layoutInflater)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sessionManager = SessionManager(this)
        val username = sessionManager.getUsername() ?: "Patient"
        val roleName = sessionManager.getRoleName() ?: "patient"
        val userId = sessionManager.getUserId()

        bind.tvUserWelcome.text = "Selamat datang, $username (ID: $userId)"
        bind.tvUserRoleStatus.text = "Role: $roleName • Sesi login aktif"

        bind.btnLogoutUser.setOnClickListener {
            sessionManager.clearSession()
            ApiClient.authToken = null
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
