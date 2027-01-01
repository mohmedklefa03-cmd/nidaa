package ly.nidaa.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ly.nidaa.app.domain.model.DayPeriod
import ly.nidaa.app.domain.model.ThemeMode

@Immutable
data class NidaaColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val activeBorder: Color,
    val gold: Color,
    val goldText: Color,
    val goldContainer: Color,
    val onGold: Color,
    val teal: Color,
    val tealText: Color,
    val tealContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val success: Color,
    val successContainer: Color,
    val pillBackground: Color
) {
    fun ambientGlow(period: DayPeriod): Color = when {
        isDark -> when (period) {
            DayPeriod.DAWN -> Color(0xFF1A3A5C)
            DayPeriod.MORNING -> Color(0xFF163D49)
            DayPeriod.NOON -> Color(0xFF282D1F)
            DayPeriod.AFTERNOON -> Color(0xFF332619)
            DayPeriod.SUNSET -> Color(0xFF422126)
            DayPeriod.NIGHT -> Color(0xFF0E2138)
        }
        else -> when (period) {
            DayPeriod.DAWN -> Color(0xFFD6E7F5)
            DayPeriod.MORNING -> Color(0xFFD7EFEA)
            DayPeriod.NOON -> Color(0xFFF3ECD6)
            DayPeriod.AFTERNOON -> Color(0xFFF5E6D0)
            DayPeriod.SUNSET -> Color(0xFFF5DDD6)
            DayPeriod.NIGHT -> Color(0xFFD9E1EF)
        }
    }
}

val ObsidianDarkColors = NidaaColors(
    isDark = true,
    background = Color(0xFF070B14),
    surface = Color(0xFF101829),
    surfaceElevated = Color(0xFF162138),
    surfaceBorder = Color(0xFF1E2D4A),
    activeBorder = Color(0xFF3A4F78),
    gold = Color(0xFFF5B942),
    goldText = Color(0xFFF5B942),
    goldContainer = Color(0xFF282112),
    onGold = Color(0xFF070B14),
    teal = Color(0xFF14B8A6),
    tealText = Color(0xFF2DD4BF),
    tealContainer = Color(0xFF0C2A2B),
    textPrimary = Color(0xFFF4F7FC),
    textSecondary = Color(0xFFA8B7D0),
    textMuted = Color(0xFF8598B8),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF2B210E),
    danger = Color(0xFFF87171),
    success = Color(0xFF34D399),
    successContainer = Color(0xFF0C2920),
    pillBackground = Color(0xE60D1526)
)

val WarmIvoryLightColors = NidaaColors(
    isDark = false,
    background = Color(0xFFF6F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEF2F8),
    surfaceBorder = Color(0xFFDFE5F0),
    activeBorder = Color(0xFFB7C4DA),
    gold = Color(0xFFB47B18),
    goldText = Color(0xFF8E5C08), // >= 5.5:1 WCAG contrast on white
    goldContainer = Color(0xFFFCF3DF),
    onGold = Color(0xFFFFFFFF),
    teal = Color(0xFF0D9488),
    tealText = Color(0xFF0F766E), // >= 5.4:1 WCAG contrast on white
    tealContainer = Color(0xFFE3F5F2),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    danger = Color(0xFFDC2626),
    success = Color(0xFF047857),
    successContainer = Color(0xFFD1FAE5),
    pillBackground = Color(0xF0FFFFFF)
)

val LocalNidaaColors = staticCompositionLocalOf { ObsidianDarkColors }

object NidaaTheme {
    val colors: NidaaColors
        @Composable get() = LocalNidaaColors.current
}

@Composable
fun NidaaAppTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.OBSIDIAN_DARK -> true
        ThemeMode.WARM_IVORY_LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (useDark) ObsidianDarkColors else WarmIvoryLightColors
    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = palette.gold,
            onPrimary = palette.onGold,
            secondary = palette.teal,
            onSecondary = palette.onGold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.surfaceBorder
        )
    } else {
        lightColorScheme(
            primary = palette.goldText,
            onPrimary = palette.onGold,
            secondary = palette.tealText,
            onSecondary = palette.onGold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.surfaceBorder
        )
    }

    CompositionLocalProvider(
        LocalNidaaColors provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = NidaaTypography,
            content = content
        )
    }
}
