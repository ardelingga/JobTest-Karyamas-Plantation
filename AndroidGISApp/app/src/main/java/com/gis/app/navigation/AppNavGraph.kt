package com.gis.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gis.core.network.TokenRepository
import com.gis.features.auth.presentation.login.LoginScreen
import com.gis.features.auth.presentation.register.RegisterScreen
import com.gis.features.map.presentation.MapNavEvent
import com.gis.features.map.presentation.MapScreen
import com.gis.features.map.presentation.MapViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Routes
private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAP = "map"
}

// ViewModel to determine the initial route based on the persisted token
@HiltViewModel
class StartupViewModel @Inject constructor(
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            _startRoute.value = if (tokenRepository.hasValidToken()) Routes.MAP else Routes.LOGIN
        }
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startupViewModel: StartupViewModel = hiltViewModel()
) {
    val startRouteState by startupViewModel.startRoute.collectAsState()
    var startRoute by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(startRouteState) {
        if (startRouteState != null) startRoute = startRouteState
    }

    // Suspend rendering until token check resolves
    val resolvedStart = startRoute ?: return

    NavHost(
        navController = navController,
        startDestination = resolvedStart
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToMap = {
                    navController.navigate(Routes.MAP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToMap = {
                    navController.navigate(Routes.MAP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.MAP) {
            val mapViewModel: MapViewModel = hiltViewModel()
            LaunchedEffect(Unit) {
                mapViewModel.navEvent.collect { event ->
                    when (event) {
                        MapNavEvent.NavigateToLogin -> navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.MAP) { inclusive = true }
                        }
                    }
                }
            }
            MapScreen(viewModel = mapViewModel)
        }
    }
}
