package com.barbearia.pedro.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbearia.pedro.presentation.theme.CobaltBlue
import com.barbearia.pedro.presentation.theme.CyberBackground
import com.barbearia.pedro.presentation.theme.CyberBackgroundDark
import com.barbearia.pedro.presentation.theme.CyberCard
import com.barbearia.pedro.presentation.theme.CyberCardBorder
import com.barbearia.pedro.presentation.theme.CyberCardElevated
import com.barbearia.pedro.presentation.theme.CyberSurface
import com.barbearia.pedro.presentation.theme.CyberSurfaceVariant
import com.barbearia.pedro.presentation.theme.ElectricBlue
import com.barbearia.pedro.presentation.theme.ElectricGradient
import com.barbearia.pedro.presentation.theme.EnergyCutGradient
import com.barbearia.pedro.presentation.theme.NeuBorderLight
import com.barbearia.pedro.presentation.theme.NeuShadowDark
import com.barbearia.pedro.presentation.theme.NeuShadowLight

/**
 * Full-screen background with futuristic diagonal energy gradient cuts
 * matching the reference visual design.
 */
@Composable
fun EnergyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .drawBehind {
                // Diagonal futuristic electric blue energy beam in the background
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.18f),
                            CobaltBlue.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                        radius = size.width * 0.75f
                    )
                )

                // Secondary soft copper glow on the bottom left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x20FFA26B),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.1f, size.height * 0.85f),
                        radius = size.width * 0.6f
                    )
                )
            }
    ) {
        content()
    }
}

/**
 * Neumorphic Card with 3D soft elevation, dual shadow, and subtle glowing highlight border.
 */
@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = CyberSurface,
    borderColor: Color = CyberCardBorder.copy(alpha = 0.6f),
    elevation: Dp = 8.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "CardScale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) elevation / 2 else elevation,
                shape = shape,
                ambientColor = NeuShadowDark,
                spotColor = NeuShadowDark
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

/**
 * 3D Neumorphic Icon Button with soft rounded container (e.g. Back button, Filter, Heart).
 */
@Composable
fun NeumorphicIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    iconTint: Color = ElectricBlue,
    backgroundColor: Color = CyberSurface,
    contentDescription: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "ButtonScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .shadow(6.dp, shape, ambientColor = NeuShadowDark, spotColor = NeuShadowDark)
            .clip(shape)
            .background(backgroundColor)
            .drawBehind {
                // Top-left subtle highlight
                drawLine(
                    color = NeuBorderLight,
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, 0f),
                    strokeWidth = 2f
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/**
 * Vibrant 3D Neumorphic Button with electric blue gradient and tactile depth.
 */
@Composable
fun NeumorphicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(18.dp),
    gradient: Brush = ElectricGradient
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "NeuBtnScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (enabled) 10.dp else 2.dp,
                shape = shape,
                ambientColor = CobaltBlue.copy(alpha = 0.5f),
                spotColor = ElectricBlue.copy(alpha = 0.5f)
            )
            .clip(shape)
            .background(if (enabled) gradient else Brush.linearGradient(listOf(CyberCardBorder, CyberCard)))
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

/**
 * 3D Category Pill Button (as shown in the bike app reference: "All", "Road", "Helmets").
 */
@Composable
fun NeumorphicCategoryPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) ElectricBlue else CyberSurface,
        animationSpec = tween(durationMillis = 200),
        label = "PillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color(0xFFAAB8CC),
        animationSpec = tween(durationMillis = 200),
        label = "PillText"
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (selected) 8.dp else 4.dp,
                shape = shape,
                ambientColor = if (selected) CobaltBlue else NeuShadowDark,
                spotColor = if (selected) ElectricBlue else NeuShadowDark
            )
            .clip(shape)
            .background(
                if (selected) ElectricGradient
                else Brush.linearGradient(listOf(CyberSurface, CyberCard))
            )
            .then(
                if (!selected) {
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
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * Recessed 3D Neumorphic Search Bar.
 */
@Composable
fun NeumorphicSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar serviços, cortes..."
) {
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, shape, ambientColor = NeuShadowDark),
        shape = shape,
        color = CyberBackgroundDark,
        border = BorderStroke(1.dp, CyberCardBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = Color(0xFF718096),
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = ElectricBlue,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Visual badge for appointment statuses (SCHEDULED, CONFIRMED, COMPLETED, CANCELLED).
 */
@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (status.uppercase()) {
        "CONFIRMED" -> Triple(Color(0x2500E676), Color(0xFF00E676), "Confirmado")
        "COMPLETED" -> Triple(Color(0x2538B6FF), Color(0xFF38B6FF), "Concluído")
        "CANCELLED" -> Triple(Color(0x25FF5252), Color(0xFFFF5252), "Cancelado")
        "IN_PROGRESS" -> Triple(Color(0x25FFA26B), Color(0xFFFFA26B), "Em atendimento")
        else -> Triple(Color(0x25FFB300), Color(0xFFFFB300), "Aguardando")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * 48x48dp interactive action button (e.g. Call client, Add item, Quick book) with proper touch target.
 */
@Composable
fun NeumorphicActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = ElectricBlue,
    backgroundColor: Color = CyberSurfaceVariant
) {
    NeumorphicIconButton(
        icon = icon,
        onClick = onClick,
        modifier = modifier,
        size = 48.dp,
        shape = RoundedCornerShape(14.dp),
        iconTint = tint,
        backgroundColor = backgroundColor,
        contentDescription = contentDescription
    )
}

/**
 * Selectable 3D Time Slot Chip with clear selected/unselected state.
 */
@Composable
fun TimeSlotChip(
    time: String,
    isSelected: Boolean,
    isAvailable: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(48.dp)
            .shadow(
                elevation = if (isSelected) 8.dp else 2.dp,
                shape = shape,
                ambientColor = if (isSelected) CobaltBlue else NeuShadowDark,
                spotColor = if (isSelected) ElectricBlue else NeuShadowDark
            )
            .clip(shape)
            .background(
                when {
                    !isAvailable -> SolidColor(CyberBackgroundDark)
                    isSelected -> ElectricGradient
                    else -> Brush.linearGradient(listOf(CyberSurface, CyberCard))
                }
            )
            .then(
                if (isAvailable && !isSelected) {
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
                enabled = isAvailable,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = time,
            color = when {
                !isAvailable -> Color(0xFF5A6A80)
                isSelected -> Color.White
                else -> Color(0xFFF0F4F8)
            },
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

