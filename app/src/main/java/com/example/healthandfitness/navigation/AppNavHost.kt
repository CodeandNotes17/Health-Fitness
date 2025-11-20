package com.example.healthandfitness.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MoreVert
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.healthandfitness.ui.viewmodel.AuthViewModel
import com.example.healthandfitness.ui.auth.GoogleSignInHelper
import android.widget.Toast
import com.example.healthandfitness.ui.screens.HomeScreen
import com.example.healthandfitness.ui.screens.WelcomeScreen
import com.example.healthandfitness.ui.screens.auth.LoginScreen
import com.example.healthandfitness.ui.screens.auth.SignupScreen
import com.example.healthandfitness.ui.screens.diet.DietHomeScreen
import com.example.healthandfitness.ui.screens.diet.MealLogScreen
import com.example.healthandfitness.ui.screens.diet.MealSelectScreen
import com.example.healthandfitness.ui.screens.progress.ProgressOverviewScreen
import com.example.healthandfitness.ui.screens.settings.SettingsScreen
import com.example.healthandfitness.ui.screens.workout.ExerciseTypeScreen
import com.example.healthandfitness.ui.screens.workout.GoalSelectScreen
import com.example.healthandfitness.ui.screens.workout.SessionScreen
import com.example.healthandfitness.ui.screens.workout.SessionSummaryScreen

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val GOAL_SELECT = "goal_select"
    const val EXERCISE_TYPE = "exercise_type"
    const val SESSION = "session"
    const val SESSION_SUMMARY = "session_summary"
    const val DIET_HOME = "diet_home"
    const val MEAL_SELECT = "meal_select"
    const val MEAL_LOG = "meal_log"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val SETTINGS_PROFILE = "profile_settings"
    const val SETTINGS_GOALS = "goals_settings"
    const val SETTINGS_NOTIFICATIONS = "notifications_settings"
    const val SETTINGS_PRIVACY = "privacy_security"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(navController: NavHostController = rememberNavController(), startDestination: String = Routes.LOGIN) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current

    // Hide bars on auth-related routes
    val showBars = when (currentRoute) {
        Routes.LOGIN, Routes.SIGNUP, Routes.WELCOME -> false
        else -> true
    }

    val title = when (currentRoute) {
        Routes.HOME -> "Home"
        Routes.DIET_HOME, Routes.MEAL_SELECT, Routes.MEAL_LOG -> "Diet"
        Routes.PROGRESS -> "Progress"
        Routes.SETTINGS -> "Settings"
        Routes.SETTINGS_PROFILE -> "Profile"
        Routes.SETTINGS_GOALS -> "Goals"
        Routes.SETTINGS_NOTIFICATIONS -> "Notifications"
        Routes.SETTINGS_PRIVACY -> "Privacy & Security"
        Routes.GOAL_SELECT -> "Workout Goal"
        Routes.EXERCISE_TYPE -> "Exercise Type"
        Routes.SESSION -> "Session"
        Routes.SESSION_SUMMARY -> "Summary"
        else -> "FitFlow"
    }

    data class BottomItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val bottomItems = listOf(
        BottomItem(Routes.HOME, "Home", Icons.Filled.Home),
        BottomItem(Routes.DIET_HOME, "Diet", Icons.Filled.Restaurant),
        BottomItem(Routes.PROGRESS, "Progress", Icons.Filled.Insights),
        BottomItem(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
    )
    val topBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (showBars) {
                val menuOpen = remember { mutableStateOf(false) }
                TopAppBar(
                    title = { Text(title) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    scrollBehavior = scrollBehavior,
                    actions = {
                        IconButton(onClick = { menuOpen.value = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                            DropdownMenuItem(text = { Text("Home") }, onClick = { menuOpen.value = false; navController.navigate(Routes.HOME) })
                            DropdownMenuItem(text = { Text("Diet") }, onClick = { menuOpen.value = false; navController.navigate(Routes.DIET_HOME) })
                            DropdownMenuItem(text = { Text("Progress") }, onClick = { menuOpen.value = false; navController.navigate(Routes.PROGRESS) })
                            DropdownMenuItem(text = { Text("Logout") }, onClick = {
                                menuOpen.value = false
                                authViewModel.signOut()
                                GoogleSignInHelper.signOut(context)
                                Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                    launchSingleTop = true
                                }
                            })
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBars) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            label = { Text(item.label) },
                            icon = { androidx.compose.material3.Icon(item.icon, contentDescription = item.label) },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController = navController, startDestination = startDestination, modifier = Modifier.padding(padding)) {
            composable(Routes.LOGIN) { LoginScreen(onLogin = { navController.navigate(Routes.WELCOME) }, onSignup = { navController.navigate(Routes.SIGNUP) }) }
            composable(Routes.SIGNUP) { SignupScreen(onSignup = { navController.navigate(Routes.WELCOME) }, onLogin = { navController.popBackStack() }) }
            composable(Routes.WELCOME) { WelcomeScreen(onContinue = { navController.navigate(Routes.HOME) }) }
            composable(Routes.HOME) { HomeScreen(onStartWorkout = { navController.navigate(Routes.GOAL_SELECT) }, onDiet = { navController.navigate(Routes.DIET_HOME) }, onProgress = { navController.navigate(Routes.PROGRESS) }) }
            composable(Routes.GOAL_SELECT) { GoalSelectScreen(onNext = { navController.navigate(Routes.EXERCISE_TYPE) }) }
            composable(Routes.EXERCISE_TYPE) { ExerciseTypeScreen(onNext = { navController.navigate(Routes.SESSION) }) }
            composable(Routes.SESSION) { SessionScreen(onComplete = { navController.navigate(Routes.SESSION_SUMMARY) }) }
            composable(Routes.SESSION_SUMMARY) { SessionSummaryScreen(onDiet = { navController.navigate(Routes.DIET_HOME) }) }
            composable(Routes.DIET_HOME) { DietHomeScreen(onSelectMeal = { navController.navigate(Routes.MEAL_SELECT) }) }
            composable(Routes.MEAL_SELECT) { MealSelectScreen(onNext = { navController.navigate(Routes.MEAL_LOG) }) }
            composable(Routes.MEAL_LOG) { MealLogScreen(onProgress = { navController.navigate(Routes.PROGRESS) }) }
            composable(Routes.PROGRESS) { ProgressOverviewScreen() }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onNavigate = { navController.navigate(it) },
                    onLogout = {
                        authViewModel.signOut()
                        GoogleSignInHelper.signOut(context)
                        Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.SETTINGS_PROFILE) { com.example.healthandfitness.ui.screens.settings.ProfileScreen() }
            composable(Routes.SETTINGS_GOALS) { com.example.healthandfitness.ui.screens.settings.GoalsSettingsScreen() }
            composable(Routes.SETTINGS_NOTIFICATIONS) { com.example.healthandfitness.ui.screens.settings.NotificationsSettingsScreen() }
            composable(Routes.SETTINGS_PRIVACY) { com.example.healthandfitness.ui.screens.settings.PrivacySecurityScreen() }
        }
    }
}
