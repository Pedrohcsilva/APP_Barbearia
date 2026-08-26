package com.barbearia.pedro.presentation.screens.login

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barbearia.pedro.R
import com.barbearia.pedro.presentation.components.BarbeariaTextField
import com.barbearia.pedro.presentation.components.EnergyBackground
import com.barbearia.pedro.presentation.components.NeumorphicButton
import com.barbearia.pedro.presentation.components.NeumorphicCard
import com.barbearia.pedro.presentation.components.NeumorphicIconButton
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CopperAccent
import com.barbearia.pedro.presentation.theme.CyberBackground
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(key1 = true) {
        viewModel.navigationEvent.collectLatest { event ->
            when (event) {
                is LoginNavigationEvent.NavigateToHome -> onNavigateToHome()
            }
        }
    }

    LaunchedEffect(key1 = uiState.generalError) {
        uiState.generalError?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(LoginUiEvent.ClearGeneralError)
        }
    }

    Scaffold(
        containerColor = CyberBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        EnergyBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ── Top Branding Section ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    // Glowing Circular Badge
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .shadow(16.dp, CircleShape, ambientColor = CobaltBlue, spotColor = ElectricBlue)
                            .clip(CircleShape)
                            .background(CyberBackgroundDark)
                            .border(2.dp, CopperAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_barbearia_logo),
                            contentDescription = "Barbearia do Pedro",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "BARBEARIA DO PEDRO",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Corte, Estilo & Tradição",
                        color = CopperAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ── Animated Card (Login vs Register) ──
                AnimatedContent(
                    targetState = uiState.screenMode,
                    transitionSpec = {
                        if (targetState == LoginScreenMode.REGISTER) {
                            slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                        }
                    },
                    label = "ScreenModeAnimation"
                ) { mode ->
                    when (mode) {
                        LoginScreenMode.LOGIN -> {
                            CleanLoginCard(
                                uiState = uiState,
                                onEvent = viewModel::onEvent,
                                focusManager = focusManager
                            )
                        }
                        LoginScreenMode.REGISTER -> {
                            CleanRegisterCard(
                                uiState = uiState,
                                onEvent = viewModel::onEvent,
                                focusManager = focusManager
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Guest Access Pill Button ──
                if (uiState.screenMode == LoginScreenMode.LOGIN) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = NeuShadowDark)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CyberSurface)
                            .border(1.dp, CyberCardBorder.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .clickable(enabled = !uiState.isLoading) {
                                viewModel.onEvent(LoginUiEvent.LoginAsGuest)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✦ Explorar como Convidado",
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CleanLoginCard(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit,
    focusManager: androidx.compose.ui.focus.FocusManager
) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        backgroundColor = CyberSurface,
        elevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Text(
                text = "Acessar Conta",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Digite seu celular ou e-mail cadastrado",
                color = Color(0xFFAAB8CC),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Identifier Input (Phone or Email)
            val isEmail = uiState.loginMode == LoginMode.EMAIL || uiState.email.isNotEmpty()
            BarbeariaTextField(
                value = if (isEmail) uiState.email else uiState.phone,
                onValueChange = { value ->
                    // Auto-detect phone vs email: if contains letters or @, treat as email, else if digits only and starts like phone, treat as phone
                    if (value.any { it.isLetter() || it == '@' || it == '.' }) {
                        onEvent(LoginUiEvent.SwitchToEmailLogin)
                        onEvent(LoginUiEvent.EmailChanged(value))
                    } else if (value.all { it.isDigit() || it == '(' || it == ')' || it == '-' || it == ' ' }) {
                        onEvent(LoginUiEvent.SwitchToPhoneLogin)
                        onEvent(LoginUiEvent.PhoneChanged(value))
                    } else {
                        onEvent(LoginUiEvent.SwitchToEmailLogin)
                        onEvent(LoginUiEvent.EmailChanged(value))
                    }
                },
                label = "E-mail ou Celular",
                leadingIcon = if (!isEmail && uiState.phone.isNotEmpty()) Icons.Default.Phone else Icons.Default.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password Input
            BarbeariaTextField(
                value = uiState.password,
                onValueChange = { onEvent(LoginUiEvent.PasswordChanged(it)) },
                label = "Senha",
                leadingIcon = Icons.Default.Lock,
                visualTransformation = if (uiState.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { onEvent(LoginUiEvent.TogglePasswordVisibility) }) {
                        Icon(
                            imageVector = if (uiState.isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (uiState.isPasswordVisible) "Ocultar senha" else "Mostrar senha",
                            tint = Color(0xFFAAB8CC)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onEvent(LoginUiEvent.SubmitLogin)
                    }
                ),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Forgot Password Link
            Text(
                text = "Esqueci minha senha",
                color = CopperAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable {
                        // Helpful reminder for barbershop users
                        onEvent(LoginUiEvent.ClearGeneralError)
                    }
                    .padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Main Login Button
            NeumorphicButton(
                text = "Entrar",
                onClick = {
                    focusManager.clearFocus()
                    onEvent(LoginUiEvent.SubmitLogin)
                },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Register Shortcut Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Novo por aqui? ",
                    color = Color(0xFFAAB8CC),
                    fontSize = 13.sp
                )
                Text(
                    text = "Criar conta rápida",
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onEvent(LoginUiEvent.SwitchToRegisterScreen) }
                )
            }
        }
    }
}

@Composable
private fun CleanRegisterCard(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit,
    focusManager: androidx.compose.ui.focus.FocusManager
) {
    NeumorphicCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        backgroundColor = CyberSurface,
        elevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = { onEvent(LoginUiEvent.SwitchToLoginScreen) },
                    size = 48.dp,
                    contentDescription = "Voltar para o login"
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Cadastro Rápido",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cadastre-se com seu celular",
                        color = Color(0xFFAAB8CC),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Name
            BarbeariaTextField(
                value = uiState.registerName,
                onValueChange = { onEvent(LoginUiEvent.RegisterNameChanged(it)) },
                label = "Seu Nome Completo",
                leadingIcon = Icons.Default.Person,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Phone
            BarbeariaTextField(
                value = uiState.registerPhone,
                onValueChange = { onEvent(LoginUiEvent.RegisterPhoneChanged(it)) },
                label = "Celular / WhatsApp (com DDD)",
                leadingIcon = Icons.Default.Phone,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Password
            BarbeariaTextField(
                value = uiState.registerPassword,
                onValueChange = { onEvent(LoginUiEvent.RegisterPasswordChanged(it)) },
                label = "Criar uma Senha",
                leadingIcon = Icons.Default.Lock,
                visualTransformation = if (uiState.isRegisterPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { onEvent(LoginUiEvent.ToggleRegisterPasswordVisibility) }) {
                        Icon(
                            imageVector = if (uiState.isRegisterPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color(0xFFAAB8CC)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onEvent(LoginUiEvent.SubmitRegister)
                    }
                ),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Register
            NeumorphicButton(
                text = "Cadastrar e Entrar",
                onClick = {
                    focusManager.clearFocus()
                    onEvent(LoginUiEvent.SubmitRegister)
                },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
