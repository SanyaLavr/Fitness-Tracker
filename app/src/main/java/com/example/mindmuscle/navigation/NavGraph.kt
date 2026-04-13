package com.example.mindmuscle.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mindmuscle.R
import com.example.mindmuscle.domain.model.PostLoginRoute
import com.example.mindmuscle.presentation.auth.AuthViewModel
import com.example.mindmuscle.presentation.auth.ForgotPasswordScreen
import com.example.mindmuscle.presentation.auth.LoginScreen
import com.example.mindmuscle.presentation.auth.OnboardingScreen
import com.example.mindmuscle.presentation.auth.OnboardingSurveyScreen
import com.example.mindmuscle.presentation.auth.SplashScreen
import com.example.mindmuscle.presentation.report.ReportScreen
import com.example.mindmuscle.presentation.coach.AiCoachScreen
import com.example.mindmuscle.presentation.habits.HabitsScreen
import com.example.mindmuscle.presentation.nutrition.NutritionScreen
import com.example.mindmuscle.presentation.profile.EditProfileScreen
import com.example.mindmuscle.presentation.profile.ProfileScreen
import com.example.mindmuscle.presentation.workout.ActiveWorkoutLaunchViewModel
import com.example.mindmuscle.presentation.workout.ActiveWorkoutScreen
import com.example.mindmuscle.presentation.workout.PresetWorkoutSetupScreen
import com.example.mindmuscle.presentation.workout.WorkoutDetailScreen
import com.example.mindmuscle.presentation.workout.WorkoutHistoryScreen
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextSecondary

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val MAIN = "main"
    const val SURVEY = "survey"
}

private data class TabItem(
    val route: String,
    val titleRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun MindMuscleRoot() {
    val rootNavController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()

    MindMuscleNavGraph(
        rootNavController = rootNavController,
        authViewModel = authViewModel
    )
}

@Composable
fun MindMuscleNavGraph(
    rootNavController: NavHostController,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = rootNavController,
        startDestination = Routes.SPLASH,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                authRepository = authViewModel.authRepository,
                onNavigateMain = {
                    rootNavController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateSurvey = {
                    rootNavController.navigate(Routes.SURVEY) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateOnboarding = {
                    rootNavController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSkip = {
                    rootNavController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
                onFinished = {
                    rootNavController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    val dest = when (authViewModel.postLoginRoute()) {
                        PostLoginRoute.Main -> Routes.MAIN
                        PostLoginRoute.Survey -> Routes.SURVEY
                    }
                    rootNavController.navigate(dest) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateForgot = {
                    rootNavController.navigate(Routes.FORGOT_PASSWORD)
                }
            )
        }
        composable(Routes.SURVEY) {
            OnboardingSurveyScreen(
                onComplete = {
                    rootNavController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SURVEY) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBack = { rootNavController.popBackStack() }
            )
        }
        composable(Routes.MAIN) {
            MainTabScaffold(
                onLogout = {
                    authViewModel.logout()
                    rootNavController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun MainTabScaffold(
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val tabs = listOf(
        TabItem("habits", R.string.nav_habits, Icons.Default.CheckCircle),
        TabItem("report", R.string.nav_report, Icons.Default.BarChart),
        TabItem("workout", R.string.nav_workout, Icons.Default.FitnessCenter),
        TabItem("coach", R.string.nav_coach, Icons.Default.AutoAwesome),
        TabItem("nutrition", R.string.nav_nutrition, Icons.Default.Restaurant),
        TabItem("profile", R.string.nav_profile_tab, Icons.Default.AccountCircle)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val hideTabBars = when {
        currentRoute == null -> false
        currentRoute == "edit_profile" -> true
        currentRoute.contains("active_workout") -> true
        currentRoute.startsWith("preset_setup") -> true
        currentRoute.startsWith("workout_detail/") -> true
        else -> false
    }
    val showBars = !hideTabBars

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBars) {
                MainBottomBar(navController, tabs)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "habits",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("habits") {
                HabitsScreen(onLogout = onLogout)
            }
            composable("report") {
                ReportScreen(onLogout = onLogout)
            }
            composable("workout") {
                WorkoutHistoryScreen(
                    onSelectWorkout = { id -> navController.navigate("workout_detail/$id") },
                    onStartWorkout = { navController.navigate("active_workout") },
                    onOpenPresetSetup = { presetId -> navController.navigate("preset_setup/$presetId") },
                    onLogout = onLogout
                )
            }
            composable(
                route = "preset_setup/{presetId}",
                arguments = listOf(navArgument("presetId") { type = NavType.StringType })
            ) {
                PresetWorkoutSetupScreen(
                    onBack = { navController.popBackStack() },
                    onStartSession = {
                        navController.popBackStack()
                        navController.navigate("active_workout")
                    }
                )
            }
            composable(
                route = "active_workout?repeatId={repeatId}",
                arguments = listOf(
                    navArgument("repeatId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val launchVm: ActiveWorkoutLaunchViewModel = hiltViewModel()
                val rid = entry.arguments?.getString("repeatId").orEmpty()
                LaunchedEffect(rid) { launchVm.resolve(rid) }
                ActiveWorkoutScreen(
                    repeatSession = launchVm.sessionForActive,
                    workoutExtras = launchVm.extras,
                    onFinished = { navController.popBackStack() }
                )
            }
            composable(
                route = "workout_detail/{workoutId}",
                arguments = listOf(navArgument("workoutId") { type = NavType.StringType })
            ) {
                WorkoutDetailScreen(
                    onBack = { navController.popBackStack() },
                    onRepeat = { templateId ->
                        navController.popBackStack()
                        navController.navigate("active_workout?repeatId=$templateId")
                    }
                )
            }
            composable("coach") {
                AiCoachScreen(onLogout = onLogout)
            }
            composable("nutrition") {
                NutritionScreen(onLogout = onLogout)
            }
            composable("profile") {
                ProfileScreen(
                    onNavigateEdit = { navController.navigate("edit_profile") },
                    onLogout = onLogout
                )
            }
            composable("edit_profile") {
                EditProfileScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun MainBottomBar(
    navController: NavHostController,
    tabs: List<TabItem>
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    NavigationBar(
        // NavigationBar already applies system bar insets; adding navigationBarsPadding()
        // here causes extra vertical space / a visible strip above the bar.
        windowInsets = NavigationBarDefaults.windowInsets,
        containerColor = BgCard2,
        contentColor = Color.White,
        tonalElevation = 0.dp,
    ) {
        tabs.forEach { tab ->
            val tabTitle = stringResource(tab.titleRes)
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tabTitle,
                        modifier = if (tab.route == "report") {
                            Modifier.offset(y = (-2).dp)
                        } else {
                            Modifier
                        }
                    )
                },
                label = {
                    Text(
                        text = tabTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 0.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true,
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = AccentCyan,
                    selectedTextColor = AccentCyan,
                    indicatorColor = BorderColor,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}
