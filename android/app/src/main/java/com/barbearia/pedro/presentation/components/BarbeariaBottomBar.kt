package com.barbearia.pedro.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.barbearia.pedro.presentation.navigation.Screen
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuShadowDark

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home)
    data object Agenda : BottomNavItem(Screen.Agenda.route, "Agenda", Icons.Default.CalendarMonth)
    data object Services : BottomNavItem(Screen.Services.route, "Serviços", Icons.Default.ContentCut)
    data object Clients : BottomNavItem(Screen.Clients.route, "Clientes", Icons.Default.People)
    data object Profile : BottomNavItem(Screen.Profile.route, "Perfil", Icons.Default.Person)
}

/**
 * Floating Organic Neumorphic Bottom Navigation Bar.
 * Directly styled after the reference design: dark elevated pill dock with glowing 3D active item.
 * The "Clientes" tab is conditionally shown ONLY to users with Admin / Barber privileges.
 */
@Composable
fun BarbeariaBottomBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val items = remember(isAdmin) {
        if (isAdmin) {
            listOf(
                BottomNavItem.Home,
                BottomNavItem.Agenda,
                BottomNavItem.Services,
                BottomNavItem.Clients,
                BottomNavItem.Profile
            )
        } else {
            listOf(
                BottomNavItem.Home,
                BottomNavItem.Agenda,
                BottomNavItem.Services,
                BottomNavItem.Profile
            )
        }
    }

    val dockShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = dockShape,
                    ambientColor = NeuShadowDark,
                    spotColor = NeuShadowDark
                ),
            shape = dockShape,
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberCardBorder.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route

                    BottomNavTab(
                        item = item,
                        isSelected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                onNavigateToRoute(item.route)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavTab(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tabShape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "TabScale"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color(0xFF7A8B9E),
        animationSpec = tween(durationMillis = 200),
        label = "IconColor"
    )

    Box(
        modifier = Modifier
            .size(50.dp)
            .scale(scale)
            .then(
                if (isSelected) {
                    Modifier
                        .shadow(
                            elevation = 8.dp,
                            shape = tabShape,
                            ambientColor = CobaltBlue,
                            spotColor = ElectricBlue
                        )
                        .clip(tabShape)
                        .background(ElectricGradient)
                } else {
                    Modifier
                        .clip(tabShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}
