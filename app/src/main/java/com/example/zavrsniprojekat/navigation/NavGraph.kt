package com.example.zavrsniprojekat.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.zavrsniprojekat.screens.*
import com.example.zavrsniprojekat.viewmodel.*

sealed class Screen(val route: String){
    object Welcome: Screen("welcome")
    object Login: Screen("login")
    object Register: Screen("register")
    object ForgotPassword: Screen("forgot_password")
    object Home: Screen("home")
    object NewReading: Screen("new_reading")
    object Camera: Screen("camera")
    object Period: Screen("period")
    object History: Screen("history")
    object Notifications: Screen("notifications")
    object Profile: Screen("profile")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route,
    authViewModel: FirebaseAuthViewModel = viewModel(),
    firestoreViewModel: FirestoreViewModel = viewModel(),
    registerViewModel: RegisterViewModel = viewModel(),
    userDataViewModel: UserDataViewModel = viewModel(),
    forgotPasswordViewModel: ForgotPasswordViewModel = viewModel(),
    periodViewModel: PeriodViewModel = viewModel()
){
    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        composable(Screen.Welcome.route){
            WelcomeScreen(navController = navController)
        }

        composable(Screen.Login.route){
            LoginScreen(
                navController = navController,
                viewModel = authViewModel,
                userDataViewModel = userDataViewModel
            )
        }

        composable(Screen.Register.route){
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel,
                userDataViewModel = userDataViewModel
            )
        }

        composable(Screen.ForgotPassword.route){
            ForgotPasswordScreen(
                navController = navController,
                viewModel = forgotPasswordViewModel
            )
        }

        composable(Screen.Home.route){
            HomeScreen(
                navController = navController,
                userDataViewModel = userDataViewModel,
                periodViewModel = periodViewModel
            )
        }

        composable(Screen.Camera.route){
            CameraScreen(navController = navController)
        }

        composable("${Screen.NewReading.route}/{imagePath}/{extractedText}") {backStackEntry ->
            val imagePath = backStackEntry.arguments?.getString("imagePath")
            val extractedText = backStackEntry.arguments?.getString("extractedText")
            AddReadingScreen(
                navController = navController,
                viewModel = firestoreViewModel,
                userDataViewModel = userDataViewModel,
                capturedImagePath = imagePath,
                extractedText = extractedText
            )
        }

        composable(Screen.History.route){
            HistoryScreen(
                navController = navController,
                firestoreViewModel = firestoreViewModel,
                userDataViewModel = userDataViewModel
            )
        }

        composable(Screen.Notifications.route){
            NotificationsScreen(
                navController = navController,
                firestoreViewModel = firestoreViewModel,
                userDataViewModel = userDataViewModel,
                periodViewModel = periodViewModel
            )
        }

        composable(Screen.Period.route){
            PeriodScreen(
                navController = navController,
                periodViewModel = periodViewModel
            )
        }

        composable(Screen.Profile.route){
            ProfileScreen(
                navController = navController,
                userDataViewModel = userDataViewModel,
                authViewModel = authViewModel
            )
        }
    }
}