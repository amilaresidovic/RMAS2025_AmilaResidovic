package com.example.zavrsniprojekat.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.zavrsniprojekat.screens.*
import com.example.zavrsniprojekat.viewmodel.FirebaseAuthViewModel
import com.example.zavrsniprojekat.viewmodel.FirestoreViewModel

sealed class Screen(val route: String){
    object Login: Screen("login")
    object Home: Screen("home")
    object NewReading: Screen("new_reading")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route,
    authViewModel: FirebaseAuthViewModel = viewModel(),
    firestoreViewModel: FirestoreViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route){
            LoginScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable(route = Screen.Home.route){
            HomeScreen(
                navController = navController,
                viewModel = authViewModel,
                onNewReading ={
                    navController.navigate(Screen.NewReading.route)
                }
            )
        }

        composable(route = Screen.NewReading.route){
            AddReadingScreen(
                viewModel = firestoreViewModel,
                onReadingSuccess = {navController.popBackStack()},
                onCancel = {navController.popBackStack()},
                onHomeClick ={
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }
    }
}