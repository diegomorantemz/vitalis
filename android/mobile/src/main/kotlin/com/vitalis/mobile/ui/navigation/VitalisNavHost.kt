package com.vitalis.mobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vitalis.mobile.VitalisApp
import com.vitalis.mobile.ui.login.LoginScreen
import com.vitalis.mobile.ui.login.LoginViewModel
import com.vitalis.mobile.ui.sessions.SessionDetailScreen
import com.vitalis.mobile.ui.sessions.SessionDetailViewModel
import com.vitalis.mobile.ui.sessions.SessionsScreen
import com.vitalis.mobile.ui.sessions.SessionsViewModel

private const val LOGIN = "login"
private const val SESSIONS = "sessions"
private const val SESSION_DETAIL = "session/{sessionId}"

@Composable
fun VitalisNavHost() {
    val container = (LocalContext.current.applicationContext as VitalisApp).container
    val navController = rememberNavController()
    val startDestination = if (container.authRepository.isLoggedIn) SESSIONS else LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(LOGIN) {
            val viewModel: LoginViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { LoginViewModel(container.authRepository) }
                },
            )
            LoginScreen(
                viewModel = viewModel,
                onLoggedIn = {
                    navController.navigate(SESSIONS) {
                        popUpTo(LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(SESSIONS) {
            val viewModel: SessionsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { SessionsViewModel(container.sessionRepository) }
                },
            )
            SessionsScreen(
                viewModel = viewModel,
                onOpenSession = { id -> navController.navigate("session/$id") },
                onLogout = {
                    container.authRepository.logout()
                    navController.navigate(LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(SESSION_DETAIL) { backStackEntry ->
            val sessionId = requireNotNull(backStackEntry.arguments?.getString("sessionId"))
            val viewModel: SessionDetailViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { SessionDetailViewModel(sessionId, container.sessionRepository) }
                },
            )
            SessionDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
