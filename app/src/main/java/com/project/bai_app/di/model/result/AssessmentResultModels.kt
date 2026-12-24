package com.project.bai_app.di.model.result

import com.google.gson.annotations.SerializedName

data class PatientInfoDto(
    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("birth_date")
    val birthDate: String? = null,

    @field:SerializedName("gender")
    val gender: String? = null,

    @field:SerializedName("contact")
    val contact: String? = null
)

data class AnswerDetailDto(
    @field:SerializedName("question_id")
    val questionId: Int? = null,

    @field:SerializedName("order_number")
    val orderNumber: Int? = null,

    @field:SerializedName("question_text")
    val questionText: String? = null,

    @field:SerializedName("sub_category")
    val subCategory: String? = null,

    @field:SerializedName("question_type_id")
    val questionTypeId: Int? = null,

    @field:SerializedName("score_value")
    val scoreValue: Int? = null
)

data class AssessmentCommentDto(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("session_id")
    val sessionId: Int? = null,

    @field:SerializedName("psychiatrist_id")
    val psychiatristId: Int? = null,

    @field:SerializedName("psychiatrist_username")
    val psychiatristUsername: String? = null,

    @field:SerializedName("comment")
    val comment: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null
)

data class CommentRequest(
    @field:SerializedName("comment")
    val comment: String
)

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

    @field:SerializedName("user_id")
    val userId: Int? = null,

    @field:SerializedName("patient_username")
    val patientUsername: String? = null,

    @field:SerializedName("patient_info")
    val patientInfo: PatientInfoDto? = null,

    @field:SerializedName("status")
    val status: String? = null,

    @field:SerializedName("started_at")
    val startedAt: String? = null,

    @field:SerializedName("completed_at")
    val completedAt: String? = null,

    @field:SerializedName("gad7_result")
    val gad7Result: Gad7ResultDto? = null,

    @field:SerializedName("hads_result")
    val hadsResult: HadsResultDto? = null,

    @field:SerializedName("comments_count")
    val commentsCount: Int? = null,

    @field:SerializedName("latest_comment")
    val latestComment: AssessmentCommentDto? = null,

    @field:SerializedName("gad7_answers")
    val gad7Answers: List<AnswerDetailDto>? = null,

    @field:SerializedName("hads_answers")
    val hadsAnswers: List<AnswerDetailDto>? = null,

    @field:SerializedName("comments")
    val comments: List<AssessmentCommentDto>? = null
)

data class SessionResultsListResponse(
    @field:SerializedName("results")
    val results: List<SessionResultResponse>? = null
)

data class UserSessionResultsResponse(
    @field:SerializedName("user_id")
    val userId: Int? = null,

    @field:SerializedName("results")
    val results: List<SessionResultResponse>? = null
)
