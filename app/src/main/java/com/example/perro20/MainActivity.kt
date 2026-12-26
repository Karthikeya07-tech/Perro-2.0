package com.example.perro20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.perro20.ui.ControlsScreen
import com.example.perro20.ui.ControlsViewModel
import com.example.perro20.ui.HomeScreen
import com.example.perro20.ui.HomeViewModel
import com.example.perro20.ui.theme.Perro20Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Perro20Theme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        val viewModel: HomeViewModel = viewModel()
                        val state by viewModel.state.collectAsStateWithLifecycle()
                        HomeScreen(
                            state = state,
                            onRetry = viewModel::refresh,
                            onControls = { navController.navigate("controls") },
                        )
                    }
                    composable("controls") {
                        val viewModel: ControlsViewModel = viewModel()
                        val state by viewModel.state.collectAsStateWithLifecycle()
                        ControlsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onAction = viewModel::perform,
                            onRetry = viewModel::connect,
                        )
                    }
                }
            }
        }
    }
}
