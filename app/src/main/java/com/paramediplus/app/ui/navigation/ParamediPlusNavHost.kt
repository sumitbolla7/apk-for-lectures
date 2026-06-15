package com.paramediplus.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.paramediplus.app.MainActivity
import com.paramediplus.app.ui.screens.*
import com.paramediplus.app.ui.viewmodels.SubscriptionViewModel
import java.net.URLDecoder
import android.content.Intent

@Composable
fun ParamediPlusNavHost(subscriptionViewModel: SubscriptionViewModel) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val subState by subscriptionViewModel.uiState.collectAsState()

    NavHost(navController = nav, startDestination = NavRoutes.Splash) {
        composable(NavRoutes.Splash) {
            SplashScreen(onDone = { loggedIn ->
                nav.navigate(if (loggedIn) NavRoutes.Home else NavRoutes.Login) {
                    popUpTo(NavRoutes.Splash) { inclusive = true }
                }
            })
        }
        composable(NavRoutes.Login) {
            LoginScreen(onLoggedIn = {
                nav.navigate(NavRoutes.Home) { popUpTo(NavRoutes.Login) { inclusive = true } }
            })
        }
        composable(NavRoutes.Home) {
            MainHomeScreen(onNavigate = { route ->
                when (route) {
                    "login" -> nav.navigate(NavRoutes.Login) { popUpTo(NavRoutes.Home) { inclusive = true } }
                    "courses" -> nav.navigate(NavRoutes.Courses)
                    "test-series" -> nav.navigate(NavRoutes.TestSeries)
                    "subscription" -> nav.navigate(NavRoutes.Subscription)
                    "plans" -> nav.navigate(NavRoutes.Plans)
                    "purchases" -> nav.navigate(NavRoutes.Purchases)
                    "notifications" -> nav.navigate(NavRoutes.Notifications)
                    "profile" -> nav.navigate(NavRoutes.Profile)
                    "settings" -> nav.navigate(NavRoutes.Settings)
                    "feedback" -> nav.navigate(NavRoutes.Feedback)
                    "faq" -> nav.navigate(NavRoutes.Faq)
                }
            })
        }
        composable(NavRoutes.Courses) {
            CourseListScreen(
                onBack = { nav.popBackStack() },
                onYear = { _, courseName, yearId -> nav.navigate(NavRoutes.subjects(yearId, courseName)) }
            )
        }
        composable(NavRoutes.Subjects, arguments = listOf(navArgument("yearId") { type = NavType.IntType }, navArgument("yearName") { type = NavType.StringType })) {
            val yearId = it.arguments?.getInt("yearId") ?: 0
            val yearName = URLDecoder.decode(it.arguments?.getString("yearName") ?: "", "UTF-8")
            SubjectListScreen(yearId, yearName, onBack = { nav.popBackStack() }, onSubject = { sid, sname -> nav.navigate(NavRoutes.topics(sid, sname)) })
        }
        composable(NavRoutes.Topics, arguments = listOf(navArgument("subjectId") { type = NavType.IntType }, navArgument("subjectName") { type = NavType.StringType })) {
            val subjectId = it.arguments?.getInt("subjectId") ?: 0
            val subjectName = URLDecoder.decode(it.arguments?.getString("subjectName") ?: "", "UTF-8")
            TopicTreeScreen(subjectId, subjectName, onBack = { nav.popBackStack() }, onChapter = { cid, title -> nav.navigate(NavRoutes.chapter(cid, title)) })
        }
        composable(NavRoutes.Chapter, arguments = listOf(navArgument("chapterId") { type = NavType.LongType }, navArgument("title") { type = NavType.StringType })) {
            val chapterId = it.arguments?.getLong("chapterId") ?: 0L
            val title = URLDecoder.decode(it.arguments?.getString("title") ?: "Chapter", "UTF-8")
            ChapterHubScreen(chapterId, title, onBack = { nav.popBackStack() }, onSubscribe = { nav.navigate(NavRoutes.Plans) })
        }
        composable(NavRoutes.Plans) {
            SubscriptionPlansScreen(
                state = subState,
                onPlanSelected = { planId ->
                    subscriptionViewModel.startPurchase(planId)
                },
                onPaymentStart = { orderId, amount ->
                    (context as? MainActivity)?.startPayment(orderId, amount)
                },
                onBack = { nav.popBackStack() }
            )
        }
        composable(NavRoutes.Subscription) {
            MySubscriptionScreen(
                state = subState,
                onBack = { nav.popBackStack() },
                onRenew = { nav.navigate(NavRoutes.Plans) },
                onShare = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Learn medical sciences with Paramedi Plus: http://play.google.com/store/apps/details?id=com.svsdevelopers.paraacademy")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                }
            )
        }
        composable(NavRoutes.Purchases) {
            MyPurchasesScreen(state = subState, onBack = { nav.popBackStack() })
        }
        composable(NavRoutes.Profile) { ProfileScreen(onBack = { nav.popBackStack() }) }
        composable(NavRoutes.Settings) { SettingsScreen(onBack = { nav.popBackStack() }) }
        composable(NavRoutes.Notifications) { NotificationsScreen(onBack = { nav.popBackStack() }) }
        composable(NavRoutes.Feedback) { FeedbackScreen(onBack = { nav.popBackStack() }) }
        composable(NavRoutes.Faq) { FaqScreen(onBack = { nav.popBackStack() }) }
        composable(NavRoutes.TestSeries) {
            TestSeriesListScreen(
                onBack = { nav.popBackStack() },
                onOpen = { id, title -> nav.navigate(NavRoutes.testExam(id, title)) },
                onLeaderboard = { id, title -> nav.navigate(NavRoutes.leaderboard(id, title)) },
            )
        }
        composable(NavRoutes.TestExam, arguments = listOf(navArgument("testId") { type = NavType.LongType }, navArgument("title") { type = NavType.StringType })) {
            val testId = it.arguments?.getLong("testId") ?: 0L
            val title = URLDecoder.decode(it.arguments?.getString("title") ?: "Test", "UTF-8")
            TestExamScreen(testId, title, onBack = { nav.popBackStack() })
        }
        composable(NavRoutes.Leaderboard, arguments = listOf(navArgument("testId") { type = NavType.LongType }, navArgument("title") { type = NavType.StringType })) {
            val testId = it.arguments?.getLong("testId") ?: 0L
            LeaderboardScreen(testId, URLDecoder.decode(it.arguments?.getString("title") ?: "", "UTF-8"), onBack = { nav.popBackStack() })
        }
    }
}
