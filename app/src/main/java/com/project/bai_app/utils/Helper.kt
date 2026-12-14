package com.project.bai_app.utils

import org.json.JSONObject
import retrofit2.HttpException

object Helper {

    fun validateInput(
        username: String,
        email: String,
        password: String
    ): String? {
        val validations = listOf(
            username to "Username tidak boleh kosong",
            email to "Email tidak boleh kosong",
            password to "Password tidak boleh kosong"
        )

        validations.forEach { (value, error) ->
            if (value.isBlank()) return error
        }

        if (!email.contains('@') || !email.contains(".")) return "Email tidak valid"
        if (password.length < 6) return "Password minimal 6 karakter"

        return null
    }

    /**
     * Extracts FastAPI HTTP error `detail` when available, falling back to exception message.
     */
    fun parseApiError(throwable: Throwable): String {
        if (throwable is HttpException) {
            val errorBody = throwable.response()?.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                try {
                    val json = JSONObject(errorBody)
                    val detail = json.opt("detail")
                    if (detail is String && detail.isNotBlank()) {
                        return detail
                    }
                    if (detail != null) {
                        return "Validasi gagal (HTTP ${throwable.code()})"
                    }
                } catch (_: Exception) {
                    // Fall back to HTTP status text if error body is not standard JSON.
                }
            }
            return "HTTP ${throwable.code()} ${throwable.message()}"
        }
        return throwable.localizedMessage ?: "Periksa koneksi anda"
    }
}
