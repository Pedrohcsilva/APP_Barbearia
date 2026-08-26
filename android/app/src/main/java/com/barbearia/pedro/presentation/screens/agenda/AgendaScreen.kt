package com.barbearia.pedro.presentation.screens.agenda

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.AppointmentStatus
import com.barbearia.pedro.presentation.components.BarbeariaScaffold
import com.barbearia.pedro.presentation.components.EmptyStateView
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicCategoryPill
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.components.ShimmerCardItem
import com.barbearia.pedro.presentation.components.StatusBadge
import com.barbearia.pedro.presentation.navigation.Screen
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackground
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberCard
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberError
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.CyberSurfaceVariant
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuBorderLight
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import com.barbearia.pedro.presentation.theme.Spacing
import com.barbearia.pedro.presentation.theme.TextPrimary
import com.barbearia.pedro.presentation.theme.TextSecondary
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DayItem(
    val date: LocalDate,
    val dayName: String,
    val dayNumber: String,
    val isToday: Boolean
)

@Composable
fun AgendaScreen(
    onNavigateToRoute: (String) -> Unit,
    viewModel: AgendaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(key1 = true) {
        viewModel.navEvent.collectLatest { event ->
            when (event) {
                is AgendaNavEvent.ShowToast -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val days = remember {
        val today = LocalDate.now()
        val dayOfWeekFormat = DateTimeFormatter.ofPattern("EEE", Locale("pt", "BR"))
        (0..13).map { offset ->
            val date = today.plusDays(offset.toLong())
            DayItem(
                date = date,
                dayName = date.format(dayOfWeekFormat).replace(".", "").uppercase(),
                dayNumber = date.dayOfMonth.toString(),
                isToday = offset == 0
            )
        }
    }

    // Cancellation Dialog
    if (uiState.appointmentToCancel != null) {
        val appt = uiState.appointmentToCancel!!
        AlertDialog(
            onDismissRequest = { viewModel.dismissCancelDialog() },
            title = {
                Text(
                    text = "Cancelar Agendamento?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Você tem certeza que deseja cancelar o agendamento de ${appt.serviceName} marcado para as ${appt.startTime.takeLast(8).take(5)}?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmCancelAppointment() },
                    colors = ButtonDefaults.textButtonColors(contentColor = CyberError)
                ) {
                    Text("Sim, Cancelar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissCancelDialog() },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary)
                ) {
                    Text("Voltar")
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    val isAdmin = uiState.currentUser?.role == "BARBER" || uiState.currentUser?.role == "ADMIN"

    BarbeariaScaffold(
        currentRoute = Screen.Agenda.route,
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

            // ── Top Header Bar ──
            val isClient = uiState.currentUser?.role == "CLIENT"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isClient) "Meus Cortes" else "Agenda do Salão",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isClient) "Consulte o status e horários dos seus cortes" else "Horários e atendimentos diários",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                NeumorphicIconButton(
                    icon = Icons.Default.Add,
                    onClick = { onNavigateToRoute(Screen.Appointment.route) },
                    contentDescription = "Novo Agendamento"
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            // ── Horizontal Date Selector ──
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(days) { index, day ->
                    val isSelected = selectedDayIndex == index
                    DatePillCard(
                        day = day,
                        isSelected = isSelected,
                        onClick = {
                            selectedDayIndex = index
                            // DYNAMIC LOAD: update appointments for selected date
                            viewModel.loadAppointments(day.date.toString())
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Status Filter Pills ──
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    NeumorphicCategoryPill(
                        text = "Todos",
                        selected = uiState.selectedFilter == null,
                        onClick = { viewModel.setFilter(null) }
                    )
                }
                items(AppointmentStatus.entries.toTypedArray()) { status ->
                    NeumorphicCategoryPill(
                        text = status.displayName,
                        selected = uiState.selectedFilter == status,
                        onClick = { viewModel.setFilter(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Appointments List ──
            if (uiState.isLoading) {
                Column {
                    repeat(3) { ShimmerCardItem() }
                }
            } else if (uiState.filteredAppointments.isEmpty()) {
                EmptyStateView(
                    title = if (isClient) "Nenhum corte agendado" else "Nenhum atendimento",
                    message = if (isClient) "Você não possui cortes marcados para este dia. Agende seu próximo horário!" else "Não há horários marcados para o filtro selecionado.",
                    icon = Icons.Default.CalendarMonth,
                    actionButtonText = if (isClient) "Agendar Horário" else null,
                    onActionClick = if (isClient) { { onNavigateToRoute(Screen.Appointment.route) } } else null
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.filteredAppointments, key = { it.id }) { appointment ->
                        NeumorphicAppointmentCard(
                            appointment = appointment,
                            isClient = isClient,
                            onCancelClick = { viewModel.requestCancelAppointment(appointment) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DatePillCard(
    day: DayItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 84.dp)
            .shadow(
                elevation = if (isSelected) 8.dp else 3.dp,
                shape = shape,
                ambientColor = if (isSelected) CobaltBlue else NeuShadowDark,
                spotColor = if (isSelected) ElectricBlue else NeuShadowDark
            )
            .clip(shape)
            .background(
                if (isSelected) ElectricGradient
                else Brush.linearGradient(listOf(CyberSurface, CyberCard))
            )
            .then(
                if (!isSelected) {
                    Modifier.drawBehind {
                        drawLine(
                            color = NeuBorderLight,
                            start = Offset(0f, 0f),
                            end = Offset(this.size.width, 0f),
                            strokeWidth = 1.5f
                        )
                    }
                } else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.dayName,
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = day.dayNumber,
                color = if (isSelected) Color.White else TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (day.isToday) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else CopperAccent)
                )
            }
        }
    }
}

@Composable
private fun NeumorphicAppointmentCard(
    appointment: Appointment,
    isClient: Boolean,
    onCancelClick: () -> Unit
) {
    val timeFormatted = try {
        appointment.startTime.substringAfter("T").substring(0, 5)
    } catch (_: Exception) {
        "Horário"
    }

    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        backgroundColor = CyberSurface,
        elevation = 6.dp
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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberBackgroundDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Horário",
                            tint = ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(Spacing.sm))

                    Column {
                        Text(
                            text = timeFormatted,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isClient) "Barbeiro: ${appointment.barberName.ifEmpty { "Pedro" }}" else "Cliente: ${appointment.clientName}",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                StatusBadge(status = appointment.status.name)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CyberCardBorder.copy(alpha = 0.5f)))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ContentCut,
                        contentDescription = "Serviço",
                        tint = CopperAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = appointment.serviceName,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (appointment.status == AppointmentStatus.SCHEDULED || appointment.status == AppointmentStatus.CONFIRMED) {
                    Text(
                        text = "Cancelar",
                        color = CyberError,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCancelClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
