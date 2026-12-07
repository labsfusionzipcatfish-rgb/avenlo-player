package tv.avenlo.player.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme

/**
 * Available Avenlo themes. Persisted via DataStore and selectable from Settings → Theme.
 * SYSTEM follows the platform dark/light setting.
 */
enum class ThemeMode { SYSTEM, DARK, LIGHT }

val LocalThemeMode = staticCompositionLocalOf { ThemeMode.DARK }

/**
 * Width of the focus ring drawn by FocusableSurface (#121 — "make the selection prominent").
 * A CompositionLocal rather than a [Dimens] constant because the user picks it in Settings, and
 * every focusable surface in the app has to follow the same choice.
 */
val LocalFocusBorderWidth = staticCompositionLocalOf { Dimens.FocusBorderWidth }

/** The offered ring widths in dp — thin, normal, thick, extra thick. 2 dp is the shipped default. */
val FocusBorderWidthChoices = listOf(1, 2, 4, 6)

/** Map the resolved Avenlo tokens onto a tv-material3 M3 [ColorScheme]. */
private fun schemeFrom(c: AvenloColors): ColorScheme =
    if (c.isDark) {
        darkColorScheme(
            primary = c.primary,
            onPrimary = c.onPrimary,
            primaryContainer = c.primaryContainer,
            onPrimaryContainer = c.onPrimaryContainer,
            secondary = c.secondary,
            onSecondary = c.onSecondary,
            secondaryContainer = c.secondaryContainer,
            onSecondaryContainer = c.onSecondaryContainer,
            tertiary = c.tertiary,
            onTertiary = c.onTertiary,
            tertiaryContainer = c.tertiaryContainer,
            onTertiaryContainer = c.onTertiaryContainer,
            background = c.background,
            onBackground = c.onSurface,
            surface = c.surface,
            onSurface = c.onSurface,
            surfaceVariant = c.surfaceContainerHigh,
            onSurfaceVariant = c.onSurfaceVariant,
            border = c.outline,
            error = c.favorite,
        )
    } else {
        lightColorScheme(
            primary = c.primary,
            onPrimary = c.onPrimary,
            primaryContainer = c.primaryContainer,
            onPrimaryContainer = c.onPrimaryContainer,
            secondary = c.secondary,
            onSecondary = c.onSecondary,
            secondaryContainer = c.secondaryContainer,
            onSecondaryContainer = c.onSecondaryContainer,
            tertiary = c.tertiary,
            onTertiary = c.onTertiary,
            tertiaryContainer = c.tertiaryContainer,
            onTertiaryContainer = c.onTertiaryContainer,
            background = c.background,
            onBackground = c.onSurface,
            surface = c.surface,
            onSurface = c.onSurface,
            surfaceVariant = c.surfaceContainerHigh,
            onSurfaceVariant = c.onSurfaceVariant,
            border = c.outline,
            error = c.favorite,
        )
    }

@Composable
fun AvenloTheme(
    themeMode: ThemeMode,
    accent: AccentColor,
    systemInDarkTheme: Boolean,
    customAccent: String = "",
    focusHighlight: String = "",
    focusBorderWidthDp: Int = 2,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    mainFontFamily: AppFontFamily = AppFontFamily.SYSTEM_SANS,
    popupFontFamily: AppFontFamily = AppFontFamily.LORA,
    popupFontSizePercent: Int = PopupFontScale.DEFAULT,
    popupSizePercent: Int = PopupSizeScale.DEFAULT,
    content: @Composable () -> Unit,
) {
    // Avenlo has one look. The theme/accent/focus arguments are kept for call-site compatibility
    // but no longer change anything: every screen uses the fixed Coal/Brown/Olive/White palette.
    val colors = avenloColors()

    CompositionLocalProvider(
        LocalAvenloColors provides colors,
        LocalThemeMode provides ThemeMode.DARK,
        LocalFocusBorderWidth provides focusBorderWidthDp.dp,
        LocalAnimationLevel provides animationLevel,
        LocalMainFontFamily provides AvenloFont,
        LocalPopupFontFamily provides popupFontFamily.asComposeFamily(),
        LocalPopupFontScaleFactor provides PopupFontScale.factor(popupFontSizePercent),
        LocalPopupSizeScaleFactor provides PopupSizeScale.factor(popupSizePercent),
    ) {
        MaterialTheme(
            colorScheme = schemeFrom(colors),
            typography = ownTVTypography(LocalMainFontFamily.current),
            content = content,
        )
    }
}

/** Avenlo's typeface, Montserrat (SIL OFL 1.1; licence in assets/licenses). */
val AvenloFont: androidx.compose.ui.text.font.FontFamily = androidx.compose.ui.text.font.FontFamily(
    androidx.compose.ui.text.font.Font(tv.avenlo.player.R.font.montserrat_regular, androidx.compose.ui.text.font.FontWeight.Normal),
    androidx.compose.ui.text.font.Font(tv.avenlo.player.R.font.montserrat_medium, androidx.compose.ui.text.font.FontWeight.Medium),
    androidx.compose.ui.text.font.Font(tv.avenlo.player.R.font.montserrat_semibold, androidx.compose.ui.text.font.FontWeight.SemiBold),
    androidx.compose.ui.text.font.Font(tv.avenlo.player.R.font.montserrat_bold, androidx.compose.ui.text.font.FontWeight.Bold),
)

/** Convenience accessor: `AvenloTheme.colors.focusBorder`. */
object AvenloTheme {
    val colors: AvenloColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAvenloColors.current
}
