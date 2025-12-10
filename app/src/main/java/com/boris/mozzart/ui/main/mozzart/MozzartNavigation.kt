package com.boris.mozzart.ui.main.mozzart

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
data object MozzartRoute

fun NavGraphBuilder.mozzartScreen() {
    composable<MozzartRoute> {
        val viewModel: MozzartViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        MozzartScreen(
            uiState = uiState,
            onAction = { action ->
                viewModel.onAction(action)
            }
        )
    }
}