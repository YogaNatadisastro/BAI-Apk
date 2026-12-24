package com.project.bai_app.di.model.repo

import com.project.bai_app.di.api.ApiService
import com.project.bai_app.di.model.gad7.GadRequest
import com.project.bai_app.di.model.general.PsychologistPatientCount
import com.project.bai_app.di.model.hads.HadsRequest
import com.project.bai_app.di.model.login.LoginRequest
import com.project.bai_app.di.model.questions.QuestionsResponseItem
import com.project.bai_app.di.model.result.AssessmentCommentDto
import com.project.bai_app.di.model.result.CommentRequest
import com.project.bai_app.di.model.result.SessionResultResponse
import com.project.bai_app.di.model.result.SessionResultsListResponse
import com.project.bai_app.di.model.result.UserSessionResultsResponse
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.di.model.signup.SignupRequest

class MainRepository private constructor(
    private val apiService: ApiService
) {

    suspend fun loginUser(request: LoginRequest) =
        apiService.postLogin(request)

    suspend fun registerUser(request: SignupRequest) =
        apiService.postRegister(request)

    suspend fun sessionAssessment(request: SessionRequest) =
        apiService.startSession(request)

    suspend fun postGad7(request: GadRequest) =
        apiService.postGad7(request)

    suspend fun postHads(request: HadsRequest) =
        apiService.postHads(request)

    suspend fun getQuestions(questionTypeId: Int? = null): List<QuestionsResponseItem> =
        apiService.getQuestions(questionTypeId)

    suspend fun getAssessmentResults(): SessionResultsListResponse =
        apiService.getAssessmentResults()

    suspend fun getSessionResult(sessionId: Int): SessionResultResponse =
        apiService.getSessionResult(sessionId)

    suspend fun getUserResults(userId: Int): UserSessionResultsResponse =
        apiService.getUserResults(userId)

    suspend fun getSessionComments(sessionId: Int): List<AssessmentCommentDto> =
        apiService.getSessionComments(sessionId)

    suspend fun postSessionComment(sessionId: Int, comment: String): AssessmentCommentDto =
        apiService.postSessionComment(sessionId, CommentRequest(comment))

    suspend fun updateSessionComment(
        sessionId: Int,
        commentId: Int,
        comment: String
    ): AssessmentCommentDto =
        apiService.updateSessionComment(sessionId, commentId, CommentRequest(comment))

    suspend fun getPsychologistPatientCounts(): List<PsychologistPatientCount> =
        apiService.getPsychologistPatientCounts()

    companion object {
        @Volatile
        private var instance: MainRepository? = null

        fun getInstance(apiService: ApiService): MainRepository {
            return instance ?: synchronized(this) {
                instance ?: MainRepository(apiService).also { instance = it }
            }
        }
    }
}
