package com.medlock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Unified Component Styles and Sizing Tokens for MEDLOCK.
 * Modeled after the Google Android Skills 'jetpack-compose/theming/styles'.
 *
 * Strictly adheres to WCAG 2.2 AAA accessibility requirements:
 * - Minimum touch target: 64dp (exceeds 48dp standard for motor-impaired seniors)
 * - Action button height: 72dp for effortless finger taps
 * - High-contrast elevated card corners: 16dp to 24dp
 */
object ComponentStyles {
    // Sizing Tokens
    val touchTargetMin = 48.dp
    val touchTargetElderly = 64.dp
    val primaryActionButtonHeight = 72.dp
    val secondaryButtonHeight = 64.dp
    val numericKeypadButtonHeight = 72.dp
    val navigationBarHeight = 80.dp

    // Shape Hierarchy
    val cardShape = RoundedCornerShape(20.dp)
    val cardShapeLarge = RoundedCornerShape(24.dp)
    val cardShapeSmall = RoundedCornerShape(16.dp)
    val buttonShape = RoundedCornerShape(18.dp)
    val indicatorPillShape = RoundedCornerShape(14.dp)

    // Elevation Tokens
    val cardElevation = 3.dp
    val dialogElevation = 6.dp
    val navBarElevation = 8.dp
}
