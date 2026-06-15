package com.paramediplus.app.ui.navigation

object NavRoutes {
    const val Splash = "splash"
    const val Login = "login"
    const val Home = "home"
    const val Courses = "courses"
    const val Subjects = "subjects/{yearId}/{yearName}"
    const val Topics = "topics/{subjectId}/{subjectName}"
    const val Chapter = "chapter/{chapterId}/{title}"
    const val Plans = "plans"
    const val Subscription = "subscription"
    const val Purchases = "purchases"
    const val Profile = "profile"
    const val Settings = "settings"
    const val Notifications = "notifications"
    const val Feedback = "feedback"
    const val TestSeries = "test-series"
    const val TestExam = "test-exam/{testId}/{title}"
    const val Leaderboard = "leaderboard/{testId}/{title}"
    const val Faq = "faq"

    fun subjects(yearId: Int, yearName: String) = "subjects/$yearId/${yearName.encode()}"
    fun topics(subjectId: Int, subjectName: String) = "topics/$subjectId/${subjectName.encode()}"
    fun chapter(chapterId: Long, title: String) = "chapter/$chapterId/${title.encode()}"
    fun testExam(testId: Long, title: String) = "test-exam/$testId/${title.encode()}"
    fun leaderboard(testId: Long, title: String) = "leaderboard/$testId/${title.encode()}"

    private fun String.encode() = java.net.URLEncoder.encode(this, "UTF-8")
}
