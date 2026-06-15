package com.paramediplus.app.data.network

import retrofit2.http.*

interface ApiService {
    @POST("v1/auth/otp/send")
    suspend fun sendOtp(@Body body: Map<String, String>): Map<String, Any?>

    @POST("v1/auth/otp/verify")
    suspend fun verifyOtp(@Body body: Map<String, String>): AuthResponse

    @GET("v1/auth/me")
    suspend fun me(): MeResponse

    @PATCH("v1/users/profile")
    suspend fun updateProfile(@Body body: Map<String, String>): UserDto

    @PUT("v1/users/language")
    suspend fun updateLanguage(@Body body: Map<String, String>): Map<String, Any?>

    @GET("v1/courses")
    suspend fun courses(): List<CourseDto>

    @GET("v1/courses/{id}/years")
    suspend fun years(@Path("id") courseId: Int): List<YearDto>

    @GET("v1/years/{id}/subjects")
    suspend fun subjects(@Path("id") yearId: Int): List<SubjectDto>

    @GET("v1/subjects/{id}/tree")
    suspend fun contentTree(@Path("id") subjectId: Int, @Query("lang") lang: String): ContentTreeResponse

    @GET("v1/content-nodes/{nodeId}/chapter")
    suspend fun chapterForNode(@Path("nodeId") nodeId: Long): ChapterDto

    @GET("v1/chapters/{id}/article")
    suspend fun article(@Path("id") chapterId: Long, @Query("lang") lang: String): ArticleDto

    @GET("v1/chapters/{id}/images")
    suspend fun images(@Path("id") chapterId: Long, @Query("lang") lang: String, @Query("type") type: String? = null): List<ImageDto>

    @GET("v1/chapters/{id}/videos")
    suspend fun videos(@Path("id") chapterId: Long, @Query("lang") lang: String): List<VideoDto>

    @GET("v1/chapters/{id}/notes")
    suspend fun notes(@Path("id") chapterId: Long, @Query("lang") lang: String): NotesDto

    @GET("v1/plans")
    suspend fun plans(@Query("course_ids") courseIds: String? = null): List<PlanDto>

    @POST("v1/subscriptions/checkout")
    suspend fun checkout(@Body body: Map<String, @JvmSuppressWildcards Any>): Map<String, Any?>

    @POST("v1/subscriptions/confirm")
    suspend fun confirmPayment(@Body body: Map<String, @JvmSuppressWildcards Any>): Map<String, Any?>

    @GET("v1/subscriptions/active")
    suspend fun activeSubscription(): Map<String, Any?>

    @GET("v1/users/purchases")
    suspend fun purchases(): List<PurchaseDto>

    @GET("v1/users/subscriptions")
    suspend fun subscriptions(): List<SubscriptionDto>

    @GET("v1/test-series")
    suspend fun testSeries(@Query("course_id") courseId: Int? = null): List<TestSeriesDto>

    @GET("v1/test-series/{id}")
    suspend fun testSeriesDetail(@Path("id") id: Long): TestSeriesDetailDto

    @POST("v1/test-series/{id}/submit")
    suspend fun submitTest(@Path("id") id: Long, @Body body: Map<String, Any?>): Map<String, Any?>

    @GET("v1/leaderboard/{testId}")
    suspend fun leaderboard(@Path("testId") testId: Long): List<LeaderboardDto>

    @GET("v1/faq")
    suspend fun faq(): List<FaqDto>

    @GET("v1/notifications")
    suspend fun notifications(): List<NotificationDto>

    @POST("v1/feedback")
    suspend fun feedback(@Body body: Map<String, @JvmSuppressWildcards Any?>): Map<String, Any?>

    @GET("v1/daily-dose")
    suspend fun dailyDose(): DailyDoseDto?

    @GET("v1/languages")
    suspend fun languages(): List<LanguageDto>
}

data class AuthResponse(val accessToken: String, val refreshToken: String)
data class MeResponse(val user: UserDto, val language: LanguagePrefDto?, val entitlements: Map<String, Any?>?)
data class UserDto(val id: Long?, val phone: String?, val name: String?, val email: String?)
data class LanguagePrefDto(val content_language_code: String?)
data class CourseDto(val id: Int, val code: String?, val name: String, val description: String?, val color: String?)
data class YearDto(val id: Int, val name: String, val sort_order: Int?)
data class SubjectDto(val id: Int, val name: String, val sort_order: Int?)
data class ContentTreeResponse(val nodes: List<ContentNodeDto>)
data class ContentNodeDto(val id: Long, val title: String, val node_type: String, val children: List<ContentNodeDto>?)
data class ChapterDto(val id: Long, val title: String?)
data class ArticleDto(val html_body: String?, val html_url: String?)
data class ImageDto(val id: Long?, val title: String?, val image_url: String)
data class VideoDto(val id: Long?, val title: String, val playbackUrl: String?)
data class NotesDto(val html_body: String, val watermark: String?)
data class PlanDto(val id: Int, val name: String, val duration_months: Int, val price_paise: Int, val description: String?)
data class PurchaseDto(val id: Long, val amount_paise: Int?, val status: String?, val plan_name: String?, val created_at: String?)
data class SubscriptionDto(val id: Long, val name: String?, val status: String?, val expires_at: String?)
data class TestSeriesDto(val id: Long, val title: String, val duration_minutes: Int?, val question_count: Int?)
data class TestSeriesDetailDto(val id: Long, val title: String, val questions: List<QuestionDto>)
data class QuestionDto(val id: Long, val question_text: String, val option_a: String?, val option_b: String?, val option_c: String?, val option_d: String?)
data class LeaderboardDto(val rank: Int?, val name: String?, val score: Int?)
data class FaqDto(val id: Long, val question: String, val answer: String)
data class NotificationDto(val id: Long, val title: String, val body: String?, val is_read: Int?)
data class DailyDoseDto(val title: String?, val body: String?)
data class LanguageDto(val id: Int, val code: String, val name: String)
