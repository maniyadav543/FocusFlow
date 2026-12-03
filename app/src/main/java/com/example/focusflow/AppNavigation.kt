package com.example.focusflow

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.focusflow.data.TaskDatabase
import com.example.focusflow.notifications.NotificationHelper
import com.example.focusflow.repository.StudySessionRepository
import com.example.focusflow.repository.TaskRepository
import com.example.focusflow.screens.*
import com.example.focusflow.viewmodel.AuthViewModel
import com.example.focusflow.viewmodel.DashboardViewModel
import com.example.focusflow.viewmodel.FocusSessionViewModel
import com.example.focusflow.viewmodel.FocusSessionViewModelFactory
import com.example.focusflow.viewmodel.TaskViewModel
import com.example.focusflow.viewmodel.TaskViewModelFactory
import com.google.firebase.auth.FirebaseAuth


// Controls app screen navigation.
@Composable
fun AppNavigation() {

    // Navigation controller.
    val navController = rememberNavController()

    // Authentication ViewModel.
    val authViewModel: AuthViewModel = viewModel()

    // App context.
    val context = LocalContext.current

    // Application instance.
    val application = context.applicationContext as Application

    // Creates local database.
    val database = remember {
        TaskDatabase.getDatabase(context)
    }

    // Creates task repository.
    val taskRepository = remember(database) {
        TaskRepository(database.taskDao())
    }

    // Creates study session repository.
    val studySessionRepository = remember(database) {
        StudySessionRepository(database.studySessionDao())
    }

    // Creates notification channel.
    LaunchedEffect(Unit) {
        NotificationHelper.createNotificationChannel(context)
    }

    // Navigates according to login status.
    val navigateAfterSplash: () -> Unit = {

        if (authViewModel.isUserLoggedIn()) {
            navController.navigate("home") {
                popUpTo("splash") {
                    inclusive = true
                }
                launchSingleTop = true
            }

        } else {
            navController.navigate("login") {
                popUpTo("splash") {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    // Notification permission launcher.
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) {
            // Continue even if permission is denied.
            navigateAfterSplash()
        }

    // Sets app navigation routes.
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // Splash Screen
        composable("splash") {

            SplashScreen(
                onSplashFinished = {
                    // Requests notification permission after splash.
                    if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU
                    ) {
                        val permissionGranted =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED

                        if (!permissionGranted) {
                            // Requests notification permission.
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        } else {
                            // Permission already granted.
                            navigateAfterSplash()
                        }
                    } else {
                        navigateAfterSplash()
                    }
                }
            )
        }

        // Login Screen
        composable("login") {
            LoginScreen(
                onLoginSuccess = {

                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate("register")
                }
            )
        }

        // Registration Screen
        composable("register") {
            RegisterScreen(
                onRegistrationSuccess = {
                    navController.navigate("home") {
                        popUpTo("register") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // Home / Dashboard Screen
        composable("home") {

            // Gets the current logged-in user ID.
            val userId = FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid
                .orEmpty()

            // Creates Dashboard ViewModel for the current user.
            val dashboardViewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.Factory(
                    taskRepository = taskRepository,
                    studySessionRepository = studySessionRepository,
                    userId = userId
                )
            )

            //  Home Screen
            HomeScreen(
                authViewModel = authViewModel,
                dashboardViewModel = dashboardViewModel,

                // Opens Task Manager.
                onOpenTasks = {
                    navController.navigate("tasks")
                },

                // Opens Focus Session.
                onFocusSessionClick = {
                    navController.navigate("focus")
                },

                // Handles user logout.
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Task Manager Screen
        composable("tasks") {

            // Gets current user ID.
            val userId = FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid
                .orEmpty()

            // Redirects unauthenticated users.
            LaunchedEffect(userId) {
                if (userId.isBlank()) {
                    navController.navigate("login") {
                        popUpTo("tasks") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            // Creates Task ViewModel.
            if (userId.isNotBlank()) {
                val taskViewModel: TaskViewModel = viewModel(
                    factory = TaskViewModelFactory(
                        repository = taskRepository,
                        userId = userId
                    )
                )

                // Displays Task Manager screen.
                TaskManagerScreen(
                    taskViewModel = taskViewModel,

                    // Returns to Dashboard.
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Focus Session Screen
        composable("focus") {

            // Gets current logged-in user ID.
            val userId = FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid
                .orEmpty()

            // Redirects unauthenticated users.
            LaunchedEffect(userId) {
                if (userId.isBlank()) {
                    navController.navigate("login") {
                        popUpTo("focus") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            // Creates Focus Session ViewModel only for logged-in users.
            if (userId.isNotBlank()) {
                val homeBackStackEntry = remember(navController) {
                    navController.getBackStackEntry("home")
                }
                val focusViewModel: FocusSessionViewModel = viewModel(
                    viewModelStoreOwner = homeBackStackEntry,
                    factory = FocusSessionViewModelFactory(
                        application = application,
                        repository = studySessionRepository,
                        userId = userId
                    )
                )

                // Displays Focus Session screen.
                FocusSessionScreen(
                    viewModel = focusViewModel,

                    // Returns to Dashboard.
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}