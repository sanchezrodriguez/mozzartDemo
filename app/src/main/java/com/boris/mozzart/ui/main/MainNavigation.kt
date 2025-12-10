package com.boris.mozzart.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.boris.mozzart.ui.main.mozzart.MozzartRoute
import com.boris.mozzart.ui.main.mozzart.mozzartScreen


@Composable
fun MainNavigation(){
    val navController = rememberNavController()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {

        NavHost(
            navController = navController,
            startDestination = MozzartRoute,
            modifier = Modifier
                .fillMaxSize()

        ) {
            mozzartScreen()
        }
    }
}