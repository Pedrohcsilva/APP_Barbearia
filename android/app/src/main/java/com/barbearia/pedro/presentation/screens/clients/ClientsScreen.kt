package com.barbearia.pedro.presentation.screens.clients

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.domain.model.Client
import com.barbearia.pedro.presentation.components.BarbeariaScaffold
import com.barbearia.pedro.presentation.components.BarbeariaTextField
import com.barbearia.pedro.presentation.components.EmptyStateView
import com.barbearia.pedro.presentation.components.ErrorStateView
import com.barbearia.pedro.presentation.components.NeumorphicActionButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.components.NeumorphicSearchBar
import com.barbearia.pedro.presentation.components.ShimmerCardItem
import com.barbearia.pedro.presentation.navigation.Screen
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.CyberSurfaceVariant
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import com.barbearia.pedro.presentation.theme.Spacing
import com.barbearia.pedro.presentation.theme.TextPrimary
import com.barbearia.pedro.presentation.theme.TextSecondary

@Composable
fun ClientsScreen(
    onNavigateToRoute: (String) -> Unit,
    viewModel: ClientsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "Cadastrar Novo Cliente",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    BarbeariaTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = "Nome completo",
                        leadingIcon = Icons.Default.Person
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BarbeariaTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = "WhatsApp / Telefone",
                        leadingIcon = Icons.Default.Phone
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank() && newPhone.isNotBlank()) {
                            viewModel.createClient(newName, newPhone)
                            showAddDialog = false
                            newName = ""
                            newPhone = ""
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ElectricBlue)
                ) {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("Cancelar")
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }

    val isAdmin = !uiState.isAccessDenied && (uiState.user?.role == "BARBER" || uiState.user?.role == "ADMIN")

    BarbeariaScaffold(
        currentRoute = Screen.Clients.route,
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

            if (uiState.isAccessDenied) {
                ErrorStateView(
                    message = "Acesso Restrito: A área de clientes é exclusiva para o administrador e barbeiros da barbearia.",
                    buttonText = "Voltar ao Início",
                    onRetry = { onNavigateToRoute(Screen.Home.route) }
                )
            } else {
                // ── Top Header Bar ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Clientes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Base de contatos e histórico",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    NeumorphicIconButton(
                        icon = Icons.Default.Add,
                        onClick = { showAddDialog = true },
                        contentDescription = "Novo Cliente"
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.lg))

                // ── Recessed Search Bar ──
                NeumorphicSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = "Buscar cliente por nome ou celular..."
                )

                Spacer(modifier = Modifier.height(Spacing.lg))

                // ── Clients List ──
                if (uiState.isLoading) {
                    Column {
                        repeat(4) { ShimmerCardItem() }
                    }
                } else if (uiState.errorMessage != null) {
                    ErrorStateView(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.onSearchQueryChange(uiState.searchQuery) }
                    )
                } else if (uiState.clients.isEmpty()) {
                    EmptyStateView(
                        title = "Nenhum cliente encontrado",
                        message = "Adicione clientes ou altere o termo de pesquisa.",
                        icon = Icons.Default.People,
                        actionButtonText = "Adicionar Cliente",
                        onActionClick = { showAddDialog = true }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.clients, key = { it.id }) { client ->
                        NeumorphicClientCard(
                            client = client,
                            onCallClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.phone}"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
fun NeumorphicClientCard(
    client: Client,
    onCallClick: () -> Unit
) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        backgroundColor = CyberSurface,
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, CircleShape, ambientColor = NeuShadowDark)
                    .clip(CircleShape)
                    .background(CyberBackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = client.name,
                    tint = ElectricBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(Spacing.sm))

            // Client Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = client.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Telefone",
                        tint = CopperAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = client.phone,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            // Quick Call / Dialer Button
            NeumorphicActionButton(
                icon = Icons.Default.Phone,
                onClick = onCallClick,
                contentDescription = "Ligar para ${client.name}",
                tint = Color.White,
                backgroundColor = CobaltBlue
            )
        }
    }
}
