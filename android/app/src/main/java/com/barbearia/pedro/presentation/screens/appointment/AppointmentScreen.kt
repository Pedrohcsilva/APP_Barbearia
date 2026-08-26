package com.barbearia.pedro.presentation.screens.appointment

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.barbearia.pedro.presentation.components.BarbeariaTextField
import com.barbearia.pedro.presentation.components.EnergyBackground
import com.barbearia.pedro.presentation.components.NeumorphicButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.components.TimeSlotChip
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackground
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
import kotlinx.coroutines.flow.collectLatest
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentScreen(
    onNavigateBack: () -> Unit,
    viewModel: AppointmentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    LaunchedEffect(key1 = true) {
        viewModel.navEvent.collectLatest { event ->
            when (event) {
                is AppointmentNavEvent.NavigateBack -> onNavigateBack()
                is AppointmentNavEvent.ShowToast -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    LaunchedEffect(key1 = uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
        }
    }

    Scaffold(
        containerColor = CyberBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        EnergyBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
            ) {
                // ── Top Bar ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NeumorphicIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onNavigateBack,
                        contentDescription = "Voltar"
                    )

                    Text(
                        text = "Novo Agendamento",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(Spacing.lg))

                // ── 1. Date Selection Strip ──
                Text(
                    text = "1. Escolha a Data",
                    color = ElectricBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.availableDays) { day ->
                        val isSelected = uiState.selectedDate == day.date.toString()
                        DateStripPill(
                            day = day,
                            isSelected = isSelected,
                            onClick = { viewModel.selectDate(day.date.toString()) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // ── 2. Service Selection ──
                Text(
                    text = "2. Escolha o Serviço",
                    color = ElectricBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.services.forEach { service ->
                        val isSelected = uiState.selectedService?.id == service.id

                        NeumorphicCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = if (isSelected) CyberCardElevated else CyberSurface,
                            borderColor = if (isSelected) ElectricBlue else CyberCardBorder.copy(alpha = 0.5f),
                            elevation = if (isSelected) 8.dp else 4.dp,
                            onClick = { viewModel.selectService(service) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) ElectricGradient else Brush.linearGradient(listOf(CyberBackgroundDark, CyberBackgroundDark))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.ContentCut,
                                            contentDescription = service.name,
                                            tint = if (isSelected) Color.White else ElectricBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(Spacing.sm))

                                    Column {
                                        Text(
                                            text = service.name,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "${service.durationMinutes} min • ${service.description ?: "Acabamento profissional"}",
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Text(
                                    text = currencyFormat.format(service.price),
                                    color = if (isSelected) ElectricBlue else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // ── 3. Time Slot Selection ──
                Text(
                    text = "3. Horários Disponíveis",
                    color = ElectricBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.availableTimeSlots.forEach { slot ->
                        TimeSlotChip(
                            time = slot,
                            isSelected = uiState.selectedTimeSlot == slot,
                            onClick = { viewModel.selectTimeSlot(slot) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // ── 4. Client Information ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "4. Dados para Confirmação",
                        color = ElectricBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.isClientLocked) {
                        Text(
                            text = "🔒 Seus dados",
                            color = CopperAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.sm))

                BarbeariaTextField(
                    value = uiState.clientName,
                    onValueChange = { viewModel.onClientNameChange(it) },
                    label = if (uiState.isClientLocked) "Seu Nome" else "Nome do Cliente",
                    leadingIcon = Icons.Default.Person,
                    enabled = !uiState.isClientLocked
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                BarbeariaTextField(
                    value = uiState.clientPhone,
                    onValueChange = { viewModel.onClientPhoneChange(it) },
                    label = if (uiState.isClientLocked) "Seu Celular" else "WhatsApp / Celular",
                    leadingIcon = Icons.Default.Phone,
                    enabled = !uiState.isClientLocked
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                BarbeariaTextField(
                    value = uiState.notes,
                    onValueChange = { viewModel.onNotesChange(it) },
                    label = "Observações do Corte (opcional)",
                    leadingIcon = Icons.Default.Notes
                )

                Spacer(modifier = Modifier.height(Spacing.xl))

                // ── 5. Appointment Summary Box ──
                if (uiState.selectedService != null && uiState.selectedTimeSlot != null) {
                    NeumorphicCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        backgroundColor = CyberCardElevated,
                        elevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Resumo do Agendamento",
                                color = CopperAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            SummaryRow(label = "Serviço", value = uiState.selectedService!!.name)
                            SummaryRow(label = "Data", value = uiState.selectedDate)
                            SummaryRow(label = "Horário", value = uiState.selectedTimeSlot!!)
                            SummaryRow(label = "Barbeiro", value = "Pedro Barbeiro")

                            Spacer(modifier = Modifier.height(8.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CyberCardBorder))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Valor Total",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = currencyFormat.format(uiState.selectedService!!.price),
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.xl))
                }

                // ── Submit Booking Button ──
                NeumorphicButton(
                    text = "Confirmar Agendamento",
                    icon = Icons.Default.Check,
                    onClick = { viewModel.submitBooking() },
                    isLoading = uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Spacing.xxxxl))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 13.sp)
        Text(text = value, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun DateStripPill(
    day: DayOption,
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
