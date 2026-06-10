package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SignUpOnboardingScreen
import com.example.ui.screens.SimulationScreen
import com.example.ui.screens.VirtualLabScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PhysicsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PhysicsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    MainScreenContent(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreenContent(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    val hasBackground = viewModel.backgroundImageUri != null
    val overlayColor = if (hasBackground) {
        Slate950.copy(alpha = 0.85f)
    } else {
        Slate950
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950)
    ) {
        if (hasBackground) {
            val bitmap = remember(viewModel.backgroundImageUri) {
                try {
                    android.graphics.BitmapFactory.decodeFile(viewModel.backgroundImageUri)
                } catch (e: Exception) {
                    null
                }
            }
            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "App Background",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = viewModel.backgroundOpacity
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayColor)
        ) {
            val isLoggedIn = viewModel.isLoggedIn
            val isAdminIn = viewModel.isAdminLoggedIn
            if (isAdminIn) {
                AdminDashboardScreen(viewModel = viewModel)
            } else if (!isLoggedIn) {
                SignUpOnboardingScreen(viewModel = viewModel)
            } else {
                when (viewModel.currentScreen) {
                    AppScreen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                    AppScreen.SIMULATION -> SimulationScreen(viewModel = viewModel)
                    AppScreen.VIRTUAL_LAB -> VirtualLabScreen(viewModel = viewModel)
                    else -> DashboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}
