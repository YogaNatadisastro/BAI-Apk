package com.project.bai_app.di.api

import com.project.bai_app.di.model.gad7.GadRequest
import com.project.bai_app.di.model.gad7.GadResponse
import com.project.bai_app.di.model.general.PsychologistPatientCount
import com.project.bai_app.di.model.hads.HadsRequest
import com.project.bai_app.di.model.hads.HadsResponse
import com.project.bai_app.di.model.login.LoginRequest
import com.project.bai_app.di.model.login.LoginResponse
import com.project.bai_app.di.model.questions.QuestionsResponseItem
import com.project.bai_app.di.model.result.AssessmentCommentDto
import com.project.bai_app.di.model.result.CommentRequest
import com.project.bai_app.di.model.result.SessionResultResponse
import com.project.bai_app.di.model.result.SessionResultsListResponse
import com.project.bai_app.di.model.result.UserSessionResultsResponse
import com.project.bai_app.di.model.session.SessionRequest
import com.project.bai_app.di.model.session.SessionResponse
import com.project.bai_app.di.model.signup.SignupRequest
import com.project.bai_app.di.model.signup.SignupResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login")
    suspend fun postLogin(@Body loginReq: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun postRegister(@Body regisReq: SignupRequest): SignupResponse

    @POST("assessment/start")
    suspend fun startSession(@Body session: SessionRequest): SessionResponse

    @GET("bai/questions")
    suspend fun getQuestions(
        @Query("question_type_id") questionTypeId: Int? = null
    ): List<QuestionsResponseItem>

    @POST("assessment/submit/gad7")
    suspend fun postGad7(@Body request: GadRequest): GadResponse

    @POST("assessment/submit/hads")
    suspend fun postHads(@Body request: HadsRequest): HadsResponse

    @GET("assessment/results")
    suspend fun getAssessmentResults(): SessionResultsListResponse

    @GET("assessment/result/{session_id}")
    suspend fun getSessionResult(
        @Path("session_id") sessionId: Int
    ): SessionResultResponse

    @GET("assessment/result/user/{user_id}")
    suspend fun getUserResults(
        @Path("user_id") userId: Int
    ): UserSessionResultsResponse

    @GET("assessment/result/{session_id}/comments")
    suspend fun getSessionComments(
        @Path("session_id") sessionId: Int
    ): List<AssessmentCommentDto>

    @POST("assessment/result/{session_id}/comments")
    suspend fun postSessionComment(
        @Path("session_id") sessionId: Int,
        @Body request: CommentRequest
    ): AssessmentCommentDto

    @PUT("assessment/result/{session_id}/comments/{comment_id}")
    suspend fun updateSessionComment(
        @Path("session_id") sessionId: Int,
        @Path("comment_id") commentId: Int,
        @Body request: CommentRequest
    ): AssessmentCommentDto

    @GET("general/psychologists/patient-counts")
    suspend fun getPsychologistPatientCounts(): List<PsychologistPatientCount>
}
