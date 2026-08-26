package com.barbearia.pedro.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ── Neumorphic Dark Cyber Palette (Reference Visual Design) ──
val CyberBackground = Color(0xFF141923)
val CyberBackgroundDark = Color(0xFF0F131C)
val CyberSurface = Color(0xFF242C3B)
val CyberSurfaceVariant = Color(0xFF2C3649)
val CyberCard = Color(0xFF1F2634)
val CyberCardElevated = Color(0xFF283244)
val CyberCardBorder = Color(0xFF3B4860)

// ── Electric Blue & Neon Gradients ──
val ElectricBlue = Color(0xFF38B6FF)
val ElectricBlueLight = Color(0xFF68C8FF)
val CobaltBlue = Color(0xFF2856E6)
val CobaltBlueDark = Color(0xFF1A3EB8)
val NeonCyan = Color(0xFF00E5FF)

val ElectricGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, CobaltBlue)
)

val ElectricGradientVertical = Brush.verticalGradient(
    colors = listOf(ElectricBlue, CobaltBlue)
)

val CardGlowGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3D4A62), Color(0xFF1E2533))
)

val EnergyCutGradient = Brush.linearGradient(
    colors = listOf(Color(0x6038B6FF), Color(0x102856E6), Color.Transparent)
)

// ── Copper / Barber Brand Accents ──
val CopperAccent = Color(0xFFFFA26B)
val CopperDark = Color(0xFFD95B27)
val CopperGradient = Brush.linearGradient(
    colors = listOf(CopperAccent, CopperDark)
)

// ── Neumorphic Shadows & Highlights ──
val NeuShadowDark = Color(0xFF0B0E14)
val NeuShadowLight = Color(0xFF344055)
val NeuBorderLight = Color(0x33FFFFFF)

// ── Semantic Colors ──
val CyberSuccess = Color(0xFF00E676)
val CyberWarning = Color(0xFFFFB300)
val CyberError = Color(0xFFFF5252)

// ── Text & UI Tokens (used across screens) ──
val TextPrimary = Color(0xFFF0F4F8)
val TextSecondary = Color(0xFFAAB8CC)
val TextDisabled = Color(0xFF5A6A80)
val TextHint = Color(0xFF718096)
val IconInactive = Color(0xFF7A8B9E)
val BorderSubtle = Color(0xFF3B4860)
val SurfaceOverlay = Color(0x20FFFFFF)

// ── Standard Material 3 Theme Mappings ──
val DarkPrimary = ElectricBlue
val DarkOnPrimary = Color.White
val DarkPrimaryContainer = CobaltBlueDark
val DarkOnPrimaryContainer = ElectricBlueLight
val DarkSecondary = CopperAccent
val DarkOnSecondary = Color(0xFF3A1800)
val DarkSecondaryContainer = Color(0xFF5A2C10)
val DarkOnSecondaryContainer = Color(0xFFFFDCC7)
val DarkTertiary = NeonCyan
val DarkOnTertiary = Color(0xFF00373E)
val DarkTertiaryContainer = Color(0xFF004F58)
val DarkOnTertiaryContainer = Color(0xFF97F0FF)
val DarkError = CyberError
val DarkOnError = Color.White
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = CyberBackground
val DarkOnBackground = Color(0xFFF0F4F8)
val DarkSurface = CyberSurface
val DarkOnSurface = Color(0xFFF0F4F8)
val DarkSurfaceVariant = CyberSurfaceVariant
val DarkOnSurfaceVariant = Color(0xFFAAB8CC)
val DarkOutline = Color(0xFF4A5A74)

// Light fallback uses the same sleek high-tech palette
val LightPrimary = ElectricBlue
val LightOnPrimary = Color.White
val LightPrimaryContainer = CobaltBlueDark
val LightOnPrimaryContainer = ElectricBlueLight
val LightSecondary = CopperAccent
val LightOnSecondary = Color(0xFF3A1800)
val LightSecondaryContainer = Color(0xFF5A2C10)
val LightOnSecondaryContainer = Color(0xFFFFDCC7)
val LightTertiary = NeonCyan
val LightOnTertiary = Color(0xFF00373E)
val LightTertiaryContainer = Color(0xFF004F58)
val LightOnTertiaryContainer = Color(0xFF97F0FF)
val LightError = CyberError
val LightOnError = Color.White
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)
val LightBackground = CyberBackground
val LightOnBackground = Color(0xFFF0F4F8)
val LightSurface = CyberSurface
val LightOnSurface = Color(0xFFF0F4F8)
val LightSurfaceVariant = CyberSurfaceVariant
val LightOnSurfaceVariant = Color(0xFFAAB8CC)
val LightOutline = Color(0xFF4A5A74)
