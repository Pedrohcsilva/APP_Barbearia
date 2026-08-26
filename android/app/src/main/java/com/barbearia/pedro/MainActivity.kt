package com.barbearia.pedro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.barbearia.pedro.presentation.navigation.AppNavigation
import com.barbearia.pedro.presentation.theme.BarbeariaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single Activity architecture. All UI is rendered via Jetpack Compose.
 * @AndroidEntryPoint enables Hilt injection for this Activity.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BarbeariaTheme {
                AppNavigation()
            }
        }
    }
}
