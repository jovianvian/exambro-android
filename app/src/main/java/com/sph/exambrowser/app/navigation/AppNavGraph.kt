package com.sph.exambrowser.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sph.exambrowser.feature_admin.presentation.AdminDashboardScreen
import com.sph.exambrowser.feature_auth.presentation.AdminLoginScreen
import com.sph.exambrowser.feature_auth.presentation.RoleSelectionScreen
import com.sph.exambrowser.feature_auth.presentation.SplashScreen
import com.sph.exambrowser.feature_exam.presentation.ExamBrowserScreen
import com.sph.exambrowser.feature_student.presentation.StudentHomeScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.SPLASH,
    ) {
        composable(Destinations.SPLASH) {
            SplashScreen(
                onContinue = { navController.navigate(Destinations.ROLE_SELECTION) },
            )
        }
        composable(Destinations.ROLE_SELECTION) {
            RoleSelectionScreen(
                onStudentSelected = { navController.navigate(Destinations.STUDENT_HOME) },
                onAdminSelected = { navController.navigate(Destinations.ADMIN_LOGIN) },
            )
        }
        composable(Destinations.STUDENT_HOME) {
            StudentHomeScreen(
                onOpenExam = { navController.navigate(Destinations.EXAM_BROWSER) },
            )
        }
        composable(Destinations.ADMIN_LOGIN) {
            AdminLoginScreen(
                onLoginSuccess = { navController.navigate(Destinations.ADMIN_DASHBOARD) },
            )
        }
        composable(Destinations.ADMIN_DASHBOARD) {
            AdminDashboardScreen()
        }
        composable(Destinations.EXAM_BROWSER) {
            ExamBrowserScreen()
        }
    }
}

