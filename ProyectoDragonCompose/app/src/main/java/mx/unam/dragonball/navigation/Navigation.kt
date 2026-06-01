package mx.unam.dragonball.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.unam.dragonball.screens.home.HomeScreen
import mx.unam.dragonball.screens.login.LoginScreen
import mx.unam.dragonball.screens.register.RegisterScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(
                onRegisterClick = {
                    navController.navigate("register")
                },
                onLoginClick = {
                    navController.navigate("home")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterSuccess = {

                    navController.navigate("login"){

                        popUpTo("register"){
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                onLogout = {
                    navController.navigate("login"){
                        popUpTo("login"){
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}