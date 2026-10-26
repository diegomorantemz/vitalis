package com.vitalis.mobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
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
import com.vitalis.mobile.ui.sessions.EventMode
import com.vitalis.mobile.ui.sessions.RegisterEventScreen
import com.vitalis.mobile.ui.sessions.RegisterEventViewModel
import com.vitalis.mobile.ui.sessions.SessionDetailScreen
import com.vitalis.mobile.ui.sessions.SessionDetailViewModel
import com.vitalis.mobile.ui.sessions.SessionsScreen
import com.vitalis.mobile.ui.sessions.SessionsViewModel
import kotlinx.coroutines.launch

private const val LOGIN = "login"
private const val SESSIONS = "sessions"
private const val SESSION_DETAIL = "session/{sessionId}"
private const val SESSION_DOSE = "session/{sessionId}/dose"
private const val SESSION_ASSESSMENT = "session/{sessionId}/assessment"

@Composable
fun VitalisNavHost() {
    val container = (LocalContext.current.applicationContext as VitalisApp).container
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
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
                    initializer {
                        SessionsViewModel(container.sessionRepository, container.syncScheduler)
                    }
                },
            )
            SessionsScreen(
                viewModel = viewModel,
                onOpenSession = { id -> navController.navigate("session/$id") },
                onLogout = {
                    scope.launch {
                        container.logout()
                        navController.navigate(LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
            )
        }

        composable(SESSION_DETAIL) { backStackEntry ->
            val sessionId = requireNotNull(backStackEntry.arguments?.getString("sessionId"))
            val viewModel: SessionDetailViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        SessionDetailViewModel(sessionId, container.sessionRepository, container.syncScheduler)
                    }
                },
            )
            SessionDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onRegisterDose = { navController.navigate("session/$sessionId/dose") },
                onRegisterAssessment = { navController.navigate("session/$sessionId/assessment") },
            )
        }

        composable(SESSION_DOSE) { backStackEntry ->
            val sessionId = requireNotNull(backStackEntry.arguments?.getString("sessionId"))
            RegisterEvent(
                sessionId = sessionId,
                mode = EventMode.DOSE,
                onDone = { navController.popBackStack() },
            )
        }

        composable(SESSION_ASSESSMENT) { backStackEntry ->
            val sessionId = requireNotNull(backStackEntry.arguments?.getString("sessionId"))
            RegisterEvent(
                sessionId = sessionId,
                mode = EventMode.ASSESSMENT,
                onDone = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun RegisterEvent(sessionId: String, mode: EventMode, onDone: () -> Unit) {
    val container = (LocalContext.current.applicationContext as VitalisApp).container
    val viewModel: RegisterEventViewModel = viewModel(
        key = "$sessionId-$mode",
        factory = viewModelFactory {
            initializer {
                RegisterEventViewModel(sessionId, mode, container.sessionRepository, container.syncScheduler)
            }
        },
    )
    RegisterEventScreen(viewModel = viewModel, onDone = onDone)
}
