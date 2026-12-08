package tv.avenlo.player.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Avenlo's resolved Material 3 color roles for the current theme + accent. Read as `AvenloTheme.colors`.
 *
 * Exposes the full M3 surface-container tiers and primary/secondary/tertiary roles the MD3 UI needs.
 * A few legacy aliases (`panel`/`card`/`rail`/`textPrimary`/`textSecondary`/`accent`) map onto M3
 * roles so older components keep working.
 */
@Immutable
data class AvenloColors(
    val isDark: Boolean,
    // Surfaces
    val background: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    // Primary
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    // Secondary
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    // Tertiary
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    // Focus / status
    val focusBorder: Color,
    val focusGlow: Color,
    val favorite: Color,
    /**
     * The accent as it must look on the player's chrome, which is always dark scrim over video no
     * matter which theme the app is in. [primary] can't be used there: on the light theme it is the
     * deep tone M3 picks for a light surface (teal becomes #006B5E), which all but disappears against
     * a dark HUD. This is the same accent resolved for dark surfaces, so the seek bar and the active
     * buttons stay readable — and on the dark theme it is simply [primary].
     */
    val accentOnVideo: Color,
    /** Text/icon colour for content drawn ON [accentOnVideo] — e.g. the count inside a badge. */
    val onAccentOnVideo: Color,
) {
    // Legacy aliases used by existing components.
    val textPrimary: Color get() = onSurface
    val textSecondary: Color get() = onSurfaceVariant
    val panel: Color get() = surfaceContainerLow
    val card: Color get() = surfaceContainerHigh
    val rail: Color get() = surfaceContainer
    val accent: Color get() = primary
}

/** Parses "#RRGGBB" / "RRGGBB" (also 8-digit AARRGGBB) into a [Color]; null when invalid. */
fun parseAccentHex(hex: String): Color? {
    val s = hex.trim().removePrefix("#")
    return runCatching {
        when (s.length) {
            6 -> Color((0xFF000000L or s.toLong(16)).toInt())
            8 -> Color(s.toLong(16).toInt())
            else -> null
        }
    }.getOrNull()
}

/** The four M3 primary roles, resolved either from a preset or generated from a custom seed. */
private data class AccentRoles(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
)

/** Keep the seed's hue/saturation but pin the HSL lightness — a cheap stand-in for M3 tones. */
private fun Color.withLightness(l: Float): Color {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(toArgb(), hsl)
    hsl[2] = l
    return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl))
}

/**
 * Generate tonal primary roles from an arbitrary seed color (the custom hex accent).
 * The seed is used EXACTLY as [primary] so the user's hex renders true; only the supporting
 * contrast roles (onPrimary / containers) are derived by nudging the seed's lightness.
 */
private fun rolesFrom(seed: Color, isDark: Boolean): AccentRoles {
    // Choose a readable foreground for text/icons drawn on top of the exact seed color.
    val onPrimary = if (androidx.core.graphics.ColorUtils.calculateLuminance(seed.toArgb()) > 0.5)
        Color.Black else Color.White
    return if (isDark) {
        AccentRoles(
            primary = seed,
            onPrimary = onPrimary,
            primaryContainer = seed.withLightness(0.26f),
            onPrimaryContainer = seed.withLightness(0.90f),
        )
    } else {
        AccentRoles(
            primary = seed,
            onPrimary = onPrimary,
            primaryContainer = seed.withLightness(0.88f),
            onPrimaryContainer = seed.withLightness(0.10f),
        )
    }
}

/**
 * Build the resolved M3 tokens for a theme (dark/light) and accent. A valid [customAccent] hex
 * overrides the preset (its tonal roles are generated from the seed color).
 *
 * [focusHighlight] recolors the focus ring and its glow only (#121): the accent still owns buttons,
 * chips and containers, so a loud focus color does not repaint the whole app. Blank = the accent.
 */
fun ownTvColors(
    isDark: Boolean,
    accent: AccentColor,
    customAccent: String = "",
    focusHighlight: String = "",
): AvenloColors {
    val roles = parseAccentHex(customAccent)?.let { rolesFrom(it, isDark) } ?: AccentRoles(
        primary = accent.primary(isDark),
        onPrimary = accent.onPrimary(isDark),
        primaryContainer = accent.primaryContainer(isDark),
        onPrimaryContainer = accent.onPrimaryContainer(isDark),
    )
    val primary = roles.primary
    // Always the dark-surface tone of the same accent: the player HUD is dark chrome in every theme.
    val onVideoRoles = parseAccentHex(customAccent)?.let { rolesFrom(it, true) } ?: AccentRoles(
        primary = accent.primary(true),
        onPrimary = accent.onPrimary(true),
        primaryContainer = accent.primaryContainer(true),
        onPrimaryContainer = accent.onPrimaryContainer(true),
    )
    val focus = parseAccentHex(focusHighlight) ?: primary
    return if (isDark) {
        AvenloColors(
            isDark = true,
            background = DarkBackground,
            surface = DarkSurface,
            surfaceContainerLowest = DarkSurfaceContainerLowest,
            surfaceContainerLow = DarkSurfaceContainerLow,
            surfaceContainer = DarkSurfaceContainer,
            surfaceContainerHigh = DarkSurfaceContainerHigh,
            surfaceContainerHighest = DarkSurfaceContainerHighest,
            onSurface = DarkOnSurface,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            outlineVariant = DarkOutlineVariant,
            primary = primary,
            onPrimary = roles.onPrimary,
            primaryContainer = roles.primaryContainer,
            onPrimaryContainer = roles.onPrimaryContainer,
            secondary = DarkSecondary,
            onSecondary = DarkOnSecondary,
            secondaryContainer = DarkSecondaryContainer,
            onSecondaryContainer = DarkOnSecondaryContainer,
            tertiary = DarkTertiary,
            onTertiary = DarkOnTertiary,
            tertiaryContainer = DarkTertiaryContainer,
            onTertiaryContainer = DarkOnTertiaryContainer,
            focusBorder = focus,
            focusGlow = focus.copy(alpha = 0.40f),
            favorite = DarkError,
            accentOnVideo = onVideoRoles.primary,
            onAccentOnVideo = onVideoRoles.onPrimary,
        )
    } else {
        AvenloColors(
            isDark = false,
            background = LightBackground,
            surface = LightSurface,
            surfaceContainerLowest = LightSurfaceContainerLowest,
            surfaceContainerLow = LightSurfaceContainerLow,
            surfaceContainer = LightSurfaceContainer,
            surfaceContainerHigh = LightSurfaceContainerHigh,
            surfaceContainerHighest = LightSurfaceContainerHighest,
            onSurface = LightOnSurface,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            outlineVariant = LightOutlineVariant,
            primary = primary,
            onPrimary = roles.onPrimary,
            primaryContainer = roles.primaryContainer,
            onPrimaryContainer = roles.onPrimaryContainer,
            secondary = LightSecondary,
            onSecondary = LightOnSecondary,
            secondaryContainer = LightSecondaryContainer,
            onSecondaryContainer = LightOnSecondaryContainer,
            tertiary = LightTertiary,
            onTertiary = LightOnTertiary,
            tertiaryContainer = LightTertiaryContainer,
            onTertiaryContainer = LightOnTertiaryContainer,
            focusBorder = focus,
            focusGlow = focus.copy(alpha = 0.28f),
            favorite = LightError,
            accentOnVideo = onVideoRoles.primary,
            onAccentOnVideo = onVideoRoles.onPrimary,
        )
    }
}

val LocalAvenloColors = staticCompositionLocalOf { ownTvColors(isDark = true, accent = AccentColor.AMBER) }

/**
 * Avenlo's one and only look: Coal, Brown, Olive and White. Theme mode, accent presets, custom
 * accents and focus colours are not offered, so every screen draws from this single palette.
 *   Black #000000 – background (Coal #242224 for text on Olive)
 *   Brown #46413C – tiles, rows, fields, panels
 *   Olive #8F9289 – selected item / primary actions / secondary text on Coal
 *   White #F4F4F4 – text, icons and the remote's focus ring
 */
object AvenloPalette {
    val Coal = Color(0xFF242224)
    /** Screen background: pure black (design update). Coal stays for text on Olive. */
    val Black = Color(0xFF000000)
    val CoalDeep = Color(0xFF1B1A1B)
    val CoalRaised = Color(0xFF302D2D)
    val Brown = Color(0xFF46413C)
    val BrownRaised = Color(0xFF524C46)
    val Olive = Color(0xFF8F9289)
    val White = Color(0xFFF4F4F4)
    /** Secondary text on Brown: White softened, still above 4.5:1 there. */
    val SoftWhite = Color(0xFFCFCDCA)
    val Line = Color(0xFF5A544E)
}

fun avenloColors(): AvenloColors = with(AvenloPalette) {
    AvenloColors(
        isDark = true,
        background = Black,
        surface = Black,
        surfaceContainerLowest = Black,
        surfaceContainerLow = CoalRaised,
        surfaceContainer = CoalRaised,
        surfaceContainerHigh = Brown,
        surfaceContainerHighest = BrownRaised,
        onSurface = White,
        onSurfaceVariant = SoftWhite,
        outline = Olive,
        outlineVariant = Line,
        primary = Olive,
        onPrimary = Coal,
        primaryContainer = Brown,
        onPrimaryContainer = White,
        secondary = Olive,
        onSecondary = Coal,
        secondaryContainer = Brown,
        onSecondaryContainer = White,
        tertiary = Olive,
        onTertiary = Coal,
        tertiaryContainer = Brown,
        onTertiaryContainer = White,
        focusBorder = White,
        focusGlow = White.copy(alpha = 0.35f),
        favorite = White,
        accentOnVideo = Olive,
        onAccentOnVideo = Coal,
    )
}
