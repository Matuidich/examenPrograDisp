package com.ucb.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.designsystem.components.theme.DsTheme
import com.example.designsystem.components.theme.ThemeMode
import com.ucb.app.navigation.AppNavHost
import org.koin.compose.KoinContext

@Composable
@Preview
fun App() {
    val currentMode = ThemeMode.DARK
    val snackbarHostState = remember { SnackbarHostState() }

    KoinContext {
        DsTheme(
            mode = currentMode
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { paddingValues ->
                AppNavHost()
            }
        }
    }
}