package com.sph.exambrowser.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi {
    @POST("admin/login")
    suspend fun loginAdmin(@Body request: AdminLoginRequestDto): ApiEnvelope<AdminLoginDataDto>
}

interface AdminApi {
    @GET("admin/dashboard")
    suspend fun getDashboardSummary(): ApiEnvelope<DashboardSummaryDto>

    @GET("admin/violations")
    suspend fun getViolations(
        @Query("event_type") eventType: String? = null,
        @Query("severity") severity: String? = null,
        @Query("exam_id") examId: Long? = null,
        @Query("student_id") studentId: Long? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("per_page") perPage: Int? = null,
    ): ApiEnvelope<List<AdminViolationItemDto>>

    @PATCH("admin/exams/{id}/entry-code")
    suspend fun updateEntryCode(
        @Path("id") examId: Long,
        @Body request: UpdateEntryCodeRequestDto,
    ): ApiEnvelope<UpdatedExamCodeDto>

    @PATCH("admin/exams/{id}/exit-code")
    suspend fun updateExitCode(
        @Path("id") examId: Long,
        @Body request: UpdateExitCodeRequestDto,
    ): ApiEnvelope<UpdatedExamCodeDto>
}

interface ConfigApi {
    @GET("config/whitelist-domains")
    suspend fun getWhitelistDomains(): ApiEnvelope<WhitelistDomainsDataDto>

    @GET("config/exam-url-patterns")
    suspend fun getExamUrlPatterns(): ApiEnvelope<UrlPatternsDataDto>
}

interface ExamApi {
    @POST("exams/verify-entry-code")
    suspend fun verifyEntryCode(@Body request: VerifyEntryCodeRequestDto): ApiEnvelope<VerifyCodeDataDto>

    @POST("exams/verify-exit-code")
    suspend fun verifyExitCode(@Body request: VerifyExitCodeRequestDto): ApiEnvelope<VerifyCodeDataDto>

    @POST("exams/start-session")
    suspend fun startSession(@Body request: StartSessionRequestDto): ApiEnvelope<ExamSessionDto>

    @POST("exams/end-session")
    suspend fun endSession(@Body request: EndSessionRequestDto): ApiEnvelope<ExamSessionDto>
}

interface ViolationApi {
    @POST("violations/log")
    suspend fun logViolation(@Body request: LogViolationRequestDto): ApiEnvelope<ViolationLogDto>
}
