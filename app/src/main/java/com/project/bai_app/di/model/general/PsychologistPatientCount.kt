package com.project.bai_app.di.model.general

import com.google.gson.annotations.SerializedName

data class PsychologistRoleInfo(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("role_name")
    val roleName: String? = null
)

data class PsychologistPatientCount(
    @field:SerializedName("user_id")
    val userId: Int? = null,

    @field:SerializedName("username")
    val username: String? = null,

    @field:SerializedName("email")
    val email: String? = null,

    @field:SerializedName("role")
    val role: PsychologistRoleInfo? = null,

    @field:SerializedName("total_patients")
    val totalPatients: Int? = null
)
