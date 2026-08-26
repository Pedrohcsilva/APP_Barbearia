package com.barbearia.pedro.presentation.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.R
import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.presentation.components.BarbeariaScaffold
import com.barbearia.pedro.presentation.components.NeumorphicActionButton
import com.barbearia.pedro.presentation.components.NeumorphicButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicCategoryPill
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.components.ShimmerCardItem
import com.barbearia.pedro.presentation.components.StatusBadge
import com.barbearia.pedro.presentation.navigation.Screen
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberCard
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberCardElevated
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuBorderLight
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import com.barbearia.pedro.presentation.theme.Spacing
import com.barbearia.pedro.presentation.theme.TextPrimary
import com.barbearia.pedro.presentation.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToRoute: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val categories = listOf("Todos", "Cortes", "Barba", "Combos", "Tratamentos")
    val isAdmin = uiState.user?.role == "BARBER" || uiState.user?.role == "ADMIN"

    BarbeariaScaffold(
        currentRoute = Screen.Home.route,
        onNavigateToRoute = onNavigateToRoute,
        isAdmin = isAdmin
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
        ) {
            // ── 1. Top Header Bar ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigateToRoute(Screen.Profile.route) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = NeuShadowDark)
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.5.dp, ElectricBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Foto do perfil",
                            tint = ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(Spacing.sm))

                    Column {
                        Text(
                            text = if (uiState.user?.isGuest == true) "Olá, Visitante" else "Olá, ${uiState.user?.name ?: "Barbeiro"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.todayDateFormatted,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Box {
                    NeumorphicIconButton(
                        icon = Icons.Default.Notifications,
                        onClick = { onNavigateToRoute(Screen.Notifications.route) },
                        contentDescription = "Notificações"
                    )
                    if (uiState.unreadNotificationsCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(CopperAccent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            // ── 2. Hero 3D Showcase Card ──
            NeumorphicCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                backgroundColor = CyberCardElevated,
                elevation = 12.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(ElectricBlue.copy(alpha = 0.25f), Color.Transparent),
                                    center = Offset(size.width * 0.9f, size.height * 0.1f),
                                    radius = size.width * 0.55f
                                )
                            )
                        }
                        .padding(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BARBEARIA DO PEDRO",
                                    color = ElectricBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Corte, Estilo & Tradição",
                                    color = TextPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Circular logo emblem
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = CobaltBlue)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ElectricGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCut,
                                    contentDescription = "Logo Barbearia",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Spacing.md))

                        // Schedule CTA Button
                        NeumorphicButton(
                            text = "Agendar Horário",
                            icon = Icons.Default.Add,
                            onClick = { onNavigateToRoute(Screen.Appointment.route) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // ── 3. Next Appointment Section ──
            val nextAppt = uiState.nextAppointment
            if (nextAppt != null) {
                Text(
                    text = "Próximo Agendamento",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                NextAppointmentCard(
                    appointment = nextAppt,
                    onViewDetails = { onNavigateToRoute(Screen.Agenda.route) }
                )
                Spacer(modifier = Modifier.height(Spacing.xl))
            }

            // ── 4. Category Selector Pills ──
            Text(
                text = "Categorias",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    NeumorphicCategoryPill(
                        text = category,
                        selected = uiState.selectedCategory == category,
                        onClick = { viewModel.onCategorySelected(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // ── 5. Services Catalog / Showcase ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Serviços Disponíveis",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Ver todos",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToRoute(Screen.Services.route) }
                )
            }

            Spacer(modifier = Modifier.height(Spacing.sm))

            if (uiState.isLoading) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(2) { ShimmerCardItem(modifier = Modifier.width(180.dp).height(160.dp)) }
                }
            } else if (uiState.filteredServices.isEmpty()) {
                Text(
                    text = "Nenhum serviço encontrado nesta categoria.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = Spacing.md)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.filteredServices) { service ->
                        ServiceHighlightCard(
                            service = service,
                            onBook = { onNavigateToRoute(Screen.Appointment.route) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // ── 6. Loyalty / VIP Program Card (Clients Only) ──
            if (uiState.user?.role == "CLIENT") {
                LoyaltyCard(
                    completedCuts = uiState.loyaltyCompletedCuts,
                    targetCuts = uiState.loyaltyTargetCuts
                )
                Spacer(modifier = Modifier.height(Spacing.xl))
            }

            // ── 7. Role-Specific Metrics Row ──
            val isBarber = uiState.user?.role == "BARBER" || uiState.user?.role == "ADMIN"
            val isClient = uiState.user?.role == "CLIENT"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isBarber) {
                    MetricCard(
                        title = "Atendimentos Hoje",
                        value = "${uiState.todayAppointmentsCount}",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Concluídos",
                        value = "${uiState.completedAppointmentsCount}",
                        icon = Icons.Default.CheckCircle,
                        accentColor = CopperAccent,
                        modifier = Modifier.weight(1f)
                    )
                } else if (isClient) {
                    MetricCard(
                        title = "Meus Cortes",
                        value = "${uiState.todayAppointmentsCount}",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Clube VIP",
                        value = "Nível 1",
                        icon = Icons.Default.Star,
                        accentColor = CopperAccent,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    MetricCard(
                        title = "Serviços",
                        value = "${uiState.services.size}",
                        icon = Icons.Default.ContentCut,
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Agendamento",
                        value = "Aberto",
                        icon = Icons.Default.CheckCircle,
                        accentColor = CopperAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun NextAppointmentCard(
    appointment: Appointment,
    onViewDetails: () -> Unit
) {
    val timeFormatted = try {
        appointment.startTime.substringAfter("T").substring(0, 5)
    } catch (_: Exception) {
        "Horário"
    }

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = CyberSurface,
        elevation = 8.dp,
        onClick = onViewDetails
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberBackgroundDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Horário do corte",
                        tint = ElectricBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(Spacing.sm))

                Column {
                    Text(
                        text = appointment.serviceName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hoje às $timeFormatted • ${appointment.barberName.ifEmpty { "Pedro" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            StatusBadge(status = appointment.status.name)
        }
    }
}

@Composable
private fun ServiceHighlightCard(
    service: Service,
    onBook: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    NeumorphicCard(
        modifier = Modifier.width(180.dp),
        shape = RoundedCornerShape(22.dp),
        backgroundColor = CyberSurface,
        elevation = 8.dp,
        onClick = onBook
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberBackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCut,
                    contentDescription = service.name,
                    tint = ElectricBlue,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                text = service.name,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1
            )

            Text(
                text = "${service.durationMinutes} min",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currencyFormat.format(service.price),
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                NeumorphicActionButton(
                    icon = Icons.Default.Add,
                    onClick = onBook,
                    contentDescription = "Agendar ${service.name}",
                    tint = Color.White,
                    backgroundColor = CobaltBlue
                )
            }
        }
    }
}

@Composable
private fun LoyaltyCard(
    completedCuts: Int,
    targetCuts: Int
) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = CyberSurface,
        elevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Fidelidade VIP",
                        tint = CopperAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PROGRAMA FIDELIDADE",
                        color = CopperAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = "$completedCuts/$targetCuts",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { completedCuts.toFloat() / targetCuts.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CopperAccent,
                trackColor = CyberBackgroundDark,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Faltam ${targetCuts - completedCuts} cortes para ganhar 1 corte grátis!",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    NeumorphicCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        backgroundColor = CyberSurface,
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = value,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}
