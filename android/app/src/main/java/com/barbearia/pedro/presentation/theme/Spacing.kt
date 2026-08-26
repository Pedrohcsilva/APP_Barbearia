package com.barbearia.pedro.presentation.theme

import androidx.compose.ui.unit.dp

/**
 * Consistent spacing scale for the Barbearia do Pedro design system.
 * Use these instead of arbitrary dp values across composables.
 */
object Spacing {
    val xxxs = 2.dp
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp
    val xxxxl = 48.dp

    /** Minimum interactive touch target size (accessibility) */
    val touchTarget = 48.dp

    /** Bottom navigation bar height */
    val bottomBarHeight = 72.dp

    /** Standard screen horizontal padding */
    val screenHorizontal = 20.dp

    /** Standard card internal padding */
    val cardPadding = 16.dp
}
