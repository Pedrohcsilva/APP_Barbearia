package com.barbearia.pedro.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.barbearia.pedro.presentation.theme.CyberBackground

@Composable
fun BarbeariaScaffold(
    currentRoute: String,
    onNavigateToRoute: (String) -> Unit,
    isAdmin: Boolean = false,
    content: @Composable () -> Unit
) {
    Scaffold(
        containerColor = CyberBackground,
        bottomBar = {
            BarbeariaBottomBar(
                currentRoute = currentRoute,
                onNavigateToRoute = onNavigateToRoute,
                isAdmin = isAdmin
            )
        }
    ) { paddingValues ->
        EnergyBackground {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding())
            ) {
                content()
            }
        }
    }
}
