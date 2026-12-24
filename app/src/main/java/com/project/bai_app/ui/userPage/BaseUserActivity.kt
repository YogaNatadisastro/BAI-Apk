package com.project.bai_app.ui.userPage

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.project.bai_app.R
import com.project.bai_app.databinding.ActivityBaseUserBinding
import com.project.bai_app.di.api.ApiClient
import com.project.bai_app.ui.adminPage.BaseAdminActivity
import com.project.bai_app.ui.login.LoginActivity
import com.project.bai_app.utils.SessionManager

class BaseUserActivity : AppCompatActivity() {

    private lateinit var bind: ActivityBaseUserBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        val token = sessionManager.getAccessToken()
        if (token.isNullOrBlank()) {
            redirectTo(LoginActivity::class.java)
            return
        }
        if (sessionManager.isPsychologist()) {
            ApiClient.authToken = token
            redirectTo(BaseAdminActivity::class.java)
            return
        }
        ApiClient.authToken = token

        bind = ActivityBaseUserBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setupWindowInsets()
        setupNavigation()
    }

    private fun redirectTo(target: Class<*>) {
        val intent = Intent(this, target).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.patient_fragment_container) as NavHostFragment
        navController = navHostFragment.navController

        bind.patientBottomNavigation.setOnItemSelectedListener { item ->
            val currentDes = navController.currentDestination?.id
            val navOptBuilder = androidx.navigation.navOptions {
                anim {
                    enter = R.anim.slide_in_right
                    exit = R.anim.slide_out_left
                    popEnter = R.anim.slide_in_left
                    popExit = R.anim.slide_out_right
                }
                launchSingleTop = true
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = false
                }
            }

            when (item.itemId) {
                R.id.assessmentFragment -> {
                    if (currentDes != R.id.assessmentFragment) {
                        navController.navigate(R.id.assessmentFragment, null, navOptBuilder)
                    }
                    true
                }
                R.id.resultFragment -> {
                    if (currentDes != R.id.resultFragment) {
                        navController.navigate(R.id.resultFragment, null, navOptBuilder)
                    }
                    true
                }
                R.id.profile -> {
                    showProfileDialog()
                    false
                }
                else -> false
            }
        }
    }

    private fun showProfileDialog() {
        val sessionManager = SessionManager(this)
        val username = sessionManager.getUsername() ?: "Patient"
        val roleName = sessionManager.getRoleName() ?: "patient"
        val userId = sessionManager.getUserId()

        AlertDialog.Builder(this)
            .setTitle("Profil Pasien")
            .setMessage("Username: $username\nUser ID: $userId\nRole: $roleName")
            .setPositiveButton("Tutup", null)
            .setNegativeButton("Logout") { _, _ ->
                sessionManager.clearSession()
                ApiClient.authToken = null
                redirectTo(LoginActivity::class.java)
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
