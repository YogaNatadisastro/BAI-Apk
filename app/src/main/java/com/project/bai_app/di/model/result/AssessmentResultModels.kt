package com.project.bai_app.di.model.result

import com.google.gson.annotations.SerializedName

data class Gad7ResultDto(
    @field:SerializedName("total_score")
    val totalScore: Int? = null,

    @field:SerializedName("interpretation")
    val interpretation: String? = null
)

data class HadsResultDto(
    @field:SerializedName("total_score")
    val totalScore: Int? = null,

    @field:SerializedName("anxiety_score")
    val anxietyScore: Int? = null,

    @field:SerializedName("depression_score")
    val depressionScore: Int? = null,

    @field:SerializedName("interpretation")
    val interpretation: String? = null
)

data class SessionResultResponse(
    @field:SerializedName("session_id")
    val sessionId: Int? = null,

    @field:SerializedName("gad7_result")
    val gad7Result: Gad7ResultDto? = null,

    @field:SerializedName("hads_result")
    val hadsResult: HadsResultDto? = null
)

data class UserSessionResultsResponse(
    @field:SerializedName("user_id")
    val userId: Int? = null,

    @field:SerializedName("results")
    val results: List<SessionResultResponse>? = null
)
