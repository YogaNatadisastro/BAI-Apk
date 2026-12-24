package com.project.bai_app.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages persisted authentication and user session metadata.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(
        userId: Int,
        roleId: Int,
        username: String,
        roleName: String,
        accessToken: String
    ) {
        prefs.edit()
            .putInt(KEY_USER_ID, userId)
            .putInt(KEY_ROLE_ID, roleId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ROLE_NAME, roleName)
            .putString(KEY_ACCESS, accessToken)
            .apply()
    }

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, 0)

    fun getRoleId(): Int = prefs.getInt(KEY_ROLE_ID, 0)

    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun getRoleName(): String? = prefs.getString(KEY_ROLE_NAME, null)

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS, null)

    fun isPsychologist(): Boolean {
        val role = getRoleName().orEmpty()
        return when {
            role.equals("psychiatrist", ignoreCase = true) ||
                role.equals("psychologist", ignoreCase = true) -> true
            role.equals("patient", ignoreCase = true) -> false
            else -> getRoleId() == 1
        }
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "bai_apps_prefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_ROLE_ID = "role_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE_NAME = "role_name"
        private const val KEY_ACCESS = "access_token"
    }
}
