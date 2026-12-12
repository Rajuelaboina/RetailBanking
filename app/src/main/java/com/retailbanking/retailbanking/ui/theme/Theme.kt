package com.retailbanking.retailbanking.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class RetailBankExtendedColors(
    val heroStart: Color,
    val heroEnd: Color,
    val goldAccent: Color,
    val onHero: Color,
    val creditCardStart: Color,
    val creditCardEnd: Color,
    val positiveAmount: Color,
)

val LocalRetailBankColors = staticCompositionLocalOf {
    RetailBankExtendedColors(
        heroStart = BrandEmeraldDeep,
        heroEnd = BrandEmeraldMidnight,
        goldAccent = BrandGoldAccent,
        onHero = BrandIvoryText,
        creditCardStart = BrandCardSlate,
        creditCardEnd = BrandCardSlateDeep,
        positiveAmount = CreditPositiveLight,
    )
}

private val RetailBankLightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SovereignGoldLight,
    onSecondary = OnSovereignGoldLight,
    secondaryContainer = SovereignGoldContainerLight,
    onSecondaryContainer = OnSovereignGoldContainerLight,
    tertiary = SlateTealLight,
    onTertiary = OnSlateTealLight,
    tertiaryContainer = SlateTealContainerLight,
    onTertiaryContainer = OnSlateTealContainerLight,
    background = AlabasterBackgroundLight,
    onBackground = OnAlabasterLight,
    surface = IvorySurfaceLight,
    onSurface = OnAlabasterLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val RetailBankDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SovereignGoldDark,
    onSecondary = OnSovereignGoldDark,
    secondaryContainer = SovereignGoldContainerDark,
    onSecondaryContainer = OnSovereignGoldContainerDark,
    tertiary = SlateTealDark,
    onTertiary = OnSlateTealDark,
    tertiaryContainer = SlateTealContainerDark,
    onTertiaryContainer = OnSlateTealContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = OnObsidianDark,
    surface = CharcoalSurfaceDark,
    onSurface = OnObsidianDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private val RetailBankShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RetailBankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) RetailBankDarkColorScheme else RetailBankLightColorScheme
    val extendedColors = RetailBankExtendedColors(
        heroStart = BrandEmeraldDeep,
        heroEnd = BrandEmeraldMidnight,
        goldAccent = BrandGoldAccent,
        onHero = BrandIvoryText,
        creditCardStart = BrandCardSlate,
        creditCardEnd = BrandCardSlateDeep,
        positiveAmount = if (darkTheme) CreditPositiveDark else CreditPositiveLight,
    )

    CompositionLocalProvider(LocalRetailBankColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RetailBankTypography,
            shapes = RetailBankShapes,
            content = content,
        )
    }
}
