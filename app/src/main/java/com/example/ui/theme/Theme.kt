package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SanatanLightColorScheme = lightColorScheme(
    primary = SanatanVermilion,
    onPrimary = SanatanIvory,
    primaryContainer = SanatanPillBg,
    onPrimaryContainer = SanatanBrown,
    secondary = SanatanSaffron,
    onSecondary = SanatanIvory,
    secondaryContainer = SanatanCream,
    onSecondaryContainer = SanatanBrownDark,
    tertiary = PortalMaroon800,
    onTertiary = SanatanIvory,
    background = SanatanCream,
    onBackground = SanatanBrown,
    surface = SanatanCard,
    onSurface = SanatanBrown,
    surfaceVariant = SanatanPillBg,
    onSurfaceVariant = SanatanBrownLight,
    outline = SanatanGoldBorder,
    error = DebitRed,
    onError = SanatanIvory
)

@Composable
fun ShriSanatanamTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SanatanLightColorScheme,
        typography = Typography,
        content = content
    )
}
