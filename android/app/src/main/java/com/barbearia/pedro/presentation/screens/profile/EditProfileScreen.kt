package com.barbearia.pedro.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.presentation.components.BarbeariaTextField
import com.barbearia.pedro.presentation.components.EnergyBackground
import com.barbearia.pedro.presentation.components.NeumorphicButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.theme.CyberBackground
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.Spacing
import com.barbearia.pedro.presentation.theme.TextPrimary
import com.barbearia.pedro.presentation.theme.TextSecondary
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.navEvent.collectLatest { event ->
            when (event) {
                is EditProfileNavEvent.NavigateBack -> onNavigateBack()
                is EditProfileNavEvent.ShowToast -> snackbarHostState.showSnackbar(event.message)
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
                // ── Top Header Bar ──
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
                        text = "Editar Perfil",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // ── Fields Form Card ──
                NeumorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    backgroundColor = CyberSurface,
                    elevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Informações Pessoais",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Mantenha seus dados atualizados para facilitar o agendamento",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(Spacing.lg))

                        BarbeariaTextField(
                            value = uiState.name,
                            onValueChange = { viewModel.onNameChange(it) },
                            label = "Nome Completo",
                            leadingIcon = Icons.Default.Person
                        )

                        Spacer(modifier = Modifier.height(Spacing.md))

                        BarbeariaTextField(
                            value = uiState.phone,
                            onValueChange = { viewModel.onPhoneChange(it) },
                            label = "WhatsApp / Celular",
                            leadingIcon = Icons.Default.Phone
                        )

                        Spacer(modifier = Modifier.height(Spacing.md))

                        BarbeariaTextField(
                            value = uiState.email,
                            onValueChange = { viewModel.onEmailChange(it) },
                            label = "E-mail",
                            leadingIcon = Icons.Default.Email
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xxl))

                // ── Save Button ──
                NeumorphicButton(
                    text = "Salvar Alterações",
                    icon = Icons.Default.Check,
                    onClick = { viewModel.saveProfile() },
                    isLoading = uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
