package com.barbearia.pedro.presentation.screens.services

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.presentation.components.BarbeariaScaffold
import com.barbearia.pedro.presentation.components.EmptyStateView
import com.barbearia.pedro.presentation.components.ErrorStateView
import com.barbearia.pedro.presentation.components.NeumorphicActionButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicCategoryPill
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.components.NeumorphicSearchBar
import com.barbearia.pedro.presentation.components.ShimmerCardItem
import com.barbearia.pedro.presentation.navigation.Screen
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import com.barbearia.pedro.presentation.theme.Spacing
import com.barbearia.pedro.presentation.theme.TextPrimary
import com.barbearia.pedro.presentation.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ServicesScreen(
    onNavigateToRoute: (String) -> Unit,
    viewModel: ServicesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }

    val categories = listOf("Todos", "Cortes", "Barba", "Combos", "Tratamentos")

    val filteredServices = uiState.services.filter { service ->
        val matchesQuery = searchQuery.isBlank() ||
                service.name.contains(searchQuery, ignoreCase = true) ||
                (service.description?.contains(searchQuery, ignoreCase = true) == true)
        val matchesCategory = when (selectedCategory) {
            "Cortes" -> service.name.contains("Corte", ignoreCase = true) || service.name.contains("Pezinho", ignoreCase = true) || service.name.contains("Degradê", ignoreCase = true)
            "Barba" -> service.name.contains("Barba", ignoreCase = true)
            "Combos" -> service.name.contains("Combo", ignoreCase = true) || service.name.contains("+", ignoreCase = true)
            "Tratamentos" -> service.name.contains("Hidratação", ignoreCase = true) || service.name.contains("Pigmentação", ignoreCase = true)
            else -> true
        }
        matchesQuery && matchesCategory
    }

    val isAdmin = uiState.user?.role == "BARBER" || uiState.user?.role == "ADMIN"

    BarbeariaScaffold(
        currentRoute = Screen.Services.route,
        onNavigateToRoute = onNavigateToRoute,
        isAdmin = isAdmin
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = Spacing.screenHorizontal)
        ) {
            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Top Header ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Serviços",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Catálogo completo de cortes e cuidados",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                NeumorphicIconButton(
                    icon = Icons.Default.Add,
                    onClick = { onNavigateToRoute(Screen.Appointment.route) },
                    contentDescription = "Agendar Horário"
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            // ── Search Bar ──
            NeumorphicSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar corte, barba, combo..."
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Category Filters ──
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    NeumorphicCategoryPill(
                        text = category,
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Services List ──
            if (uiState.isLoading) {
                Column {
                    repeat(4) { ShimmerCardItem() }
                }
            } else if (uiState.errorMessage != null) {
                ErrorStateView(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.loadServices() }
                )
            } else if (filteredServices.isEmpty()) {
                EmptyStateView(
                    title = "Nenhum serviço encontrado",
                    message = "Tente buscar com outro termo ou categoria.",
                    icon = Icons.Default.ContentCut
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredServices, key = { it.id }) { service ->
                        NeumorphicServiceCard(
                            service = service,
                            onBookClick = { onNavigateToRoute(Screen.Appointment.route) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeumorphicServiceCard(
    service: Service,
    onBookClick: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        backgroundColor = CyberSurface,
        elevation = 6.dp,
        onClick = onBookClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = NeuShadowDark)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyberBackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCut,
                    contentDescription = service.name,
                    tint = ElectricBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(Spacing.sm))

            // Service details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                if (!service.description.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = service.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Duração",
                        tint = CopperAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${service.durationMinutes} min",
                        color = CopperAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Price & Book Action
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currencyFormat.format(service.price),
                    color = ElectricBlue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                NeumorphicActionButton(
                    icon = Icons.Default.Add,
                    onClick = onBookClick,
                    contentDescription = "Agendar ${service.name}",
                    tint = Color.White,
                    backgroundColor = CobaltBlue
                )
            }
        }
    }
}
