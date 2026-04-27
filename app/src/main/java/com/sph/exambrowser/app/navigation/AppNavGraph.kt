package com.sph.exambrowser.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sph.exambrowser.domain.model.UserRole
import com.sph.exambrowser.feature_admin.presentation.AdminDashboardScreen
import com.sph.exambrowser.feature_admin.presentation.ExamCodeManagementScreen
import com.sph.exambrowser.feature_admin.presentation.ViolationDetailScreen
import com.sph.exambrowser.feature_admin.presentation.ViolationListScreen
import com.sph.exambrowser.feature_auth.presentation.AdminLoginScreen
import com.sph.exambrowser.feature_auth.presentation.RoleSelectionScreen
import com.sph.exambrowser.feature_auth.presentation.RoleSelectionViewModel
import com.sph.exambrowser.feature_auth.presentation.SplashScreen
import com.sph.exambrowser.feature_exam.presentation.ExamBrowserScreen
import com.sph.exambrowser.feature_student.presentation.StudentHomeScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val appStartViewModel: AppStartViewModel = hiltViewModel()
    val startState by appStartViewModel.state.collectAsStateWithLifecycle()

    if (!startState.isReady) {
        SplashScreen(onContinue = {})
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (startState.shouldRestoreExamMode) {
            Destinations.EXAM_BROWSER
        } else {
            Destinations.SPLASH
        },
    ) {
        composable(Destinations.SPLASH) {
            SplashScreen(
                onContinue = { navController.navigate(Destinations.ROLE_SELECTION) },
            )
        }
        composable(Destinations.ROLE_SELECTION) {
            val viewModel: RoleSelectionViewModel = hiltViewModel()
            RoleSelectionScreen(
                onStudentSelected = {
                    viewModel.selectRole(UserRole.STUDENT)
                    navController.navigate(Destinations.STUDENT_HOME)
                },
                onAdminSelected = {
                    viewModel.selectRole(UserRole.ADMIN)
                    navController.navigate(Destinations.ADMIN_LOGIN)
                },
            )
        }
        composable(Destinations.STUDENT_HOME) {
            StudentHomeScreen(
                onEnterELearning = { navController.navigate(Destinations.EXAM_BROWSER) },
                onContinueExamSession = {
                    navController.navigate(Destinations.EXAM_BROWSER)
                },
            )
        }
        composable(Destinations.ADMIN_LOGIN) {
            AdminLoginScreen(
                onLoginSuccess = {
                    navController.navigate(Destinations.ADMIN_DASHBOARD) {
                        popUpTo(Destinations.ADMIN_LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Destinations.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                onOpenViolationList = { navController.navigate(Destinations.VIOLATION_LIST) },
                onOpenViolationDetail = { violationId ->
                    navController.navigate(Destinations.violationDetail(violationId))
                },
                onOpenExamCodeManagement = { navController.navigate(Destinations.EXAM_CODE_MANAGEMENT) },
            )
        }
        composable(Destinations.VIOLATION_LIST) {
            ViolationListScreen(
                onOpenViolationDetail = { violationId ->
                    navController.navigate(Destinations.violationDetail(violationId))
                },
            )
        }
        composable(
            route = Destinations.VIOLATION_DETAIL,
            arguments = listOf(
                navArgument("violationId") { type = NavType.StringType },
            ),
        ) { entry ->
            val violationId = entry.arguments?.getString("violationId").orEmpty()
            ViolationDetailScreen(violationId = violationId)
        }
        composable(Destinations.EXAM_CODE_MANAGEMENT) {
            ExamCodeManagementScreen()
        }
        composable(Destinations.EXAM_BROWSER) {
            ExamBrowserScreen()
        }
    }
}

