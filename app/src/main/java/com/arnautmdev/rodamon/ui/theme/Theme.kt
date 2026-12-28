package com.arnautmdev.rodamon.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.arnautmdev.rodamon.data.model.ThemeMode

@Immutable
data class RodamonColors(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val sage: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val mapBackground: Color,
    val mapPending: Color,
    val mapVisited: Color,
    val mapComarcaBorder: Color,
    val achievedBg: Color,
    val achievedIcon: Color,
    val pendingIconBg: Color,
    val isDark: Boolean
)

val LightRodamonColors = RodamonColors(
    background = Crema,
    surface = SuperficieClara,
    surfaceSecondary = VerdMoltClar,
    primary = VerdFosc,
    onPrimary = Crema,
    sage = VerdSalvia,
    textPrimary = Grafit,
    textSecondary = GrafitSuau,
    border = BordSuau,
    mapBackground = VerdSalvia,
    mapPending = Crema,
    mapVisited = VerdFosc,
    mapComarcaBorder = VerdFosc.copy(alpha = 0.45f),
    achievedBg = AconseguitFons,
    achievedIcon = AconseguitIcona,
    pendingIconBg = PendentIconaFons,
    isDark = false
)

val DarkRodamonColors = RodamonColors(
    background = FoscFons,
    surface = FoscSuperficie,
    surfaceSecondary = FoscSuperficieSecundaria,
    primary = FoscVerdPrincipal,
    onPrimary = FoscText,
    sage = FoscVerdSalvia,
    textPrimary = FoscText,
    textSecondary = FoscTextSuau,
    border = FoscBord,
    mapBackground = Color(0xFF283028),
    mapPending = Color(0xFF394239),
    mapVisited = FoscVerdPrincipal,
    mapComarcaBorder = Color(0xFF6B8A6C).copy(alpha = 0.55f),
    achievedBg = FoscAconseguitFons,
    achievedIcon = FoscAconseguitIcona,
    pendingIconBg = FoscSuperficieSecundaria,
    isDark = true
)

val LocalRodamonColors = staticCompositionLocalOf { LightRodamonColors }

private val LightColorScheme = lightColorScheme(
    primary = VerdFosc,
    onPrimary = Crema,
    secondary = VerdSalvia,
    onSecondary = Grafit,
    background = Crema,
    onBackground = Grafit,
    surface = SuperficieClara,
    onSurface = Grafit,
    surfaceVariant = VerdMoltClar,
    onSurfaceVariant = GrafitSuau,
    outline = BordSuau
)

private val DarkColorScheme = darkColorScheme(
    primary = FoscVerdPrincipal,
    onPrimary = FoscText,
    secondary = FoscVerdSalvia,
    onSecondary = FoscText,
    background = FoscFons,
    onBackground = FoscText,
    surface = FoscSuperficie,
    onSurface = FoscText,
    surfaceVariant = FoscSuperficieSecundaria,
    onSurfaceVariant = FoscTextSuau,
    outline = FoscBord
)

object RodamonThemeTokens {
    val colors: RodamonColors
        @Composable
        get() = LocalRodamonColors.current
}

@Composable
fun RodamónTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val rodamonColors = if (darkTheme) DarkRodamonColors else LightRodamonColors

    CompositionLocalProvider(LocalRodamonColors provides rodamonColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
