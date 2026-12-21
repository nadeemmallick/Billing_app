package com.billing.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BillingLightColorScheme = lightColorScheme(
    primary = PrimaryAction,
    onPrimary = PrimaryActionText,
    background = PrimaryBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantCream,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSand,
    error = DangerRed,
    onError = PrimaryActionText
)

@Composable
fun BillingTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BillingLightColorScheme,
        typography = BillingTypography,
        shapes = BillingShapes,
        content = content
    )
}

