package zed.rainxch.core.presentation.personality.classic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import zed.rainxch.core.domain.model.appearance.AccentId
import zed.rainxch.core.presentation.personality.model.PersonalityColors

private data class ClassicPrimary(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
)

private fun mix(base: Color, other: Color, amount: Float): Color =
    Color(
        red = base.red + (other.red - base.red) * amount,
        green = base.green + (other.green - base.green) * amount,
        blue = base.blue + (other.blue - base.blue) * amount,
        alpha = 1f,
    )

private fun classicPrimaryFromSeed(seed: Color, dark: Boolean): ClassicPrimary {
    val primary = if (dark) mix(seed, Color.White, 0.42f) else mix(seed, Color.Black, 0.18f)
    val onPrimary = if (primary.luminance() > 0.55f) Color(0xFF111214) else Color.White
    val container = if (dark) mix(seed, Color.Black, 0.55f) else mix(seed, Color.White, 0.86f)
    val onContainer = if (dark) mix(seed, Color.White, 0.84f) else mix(seed, Color.Black, 0.45f)
    return ClassicPrimary(primary, onPrimary, container, onContainer)
}

private fun classicPrimary(accent: AccentId, dark: Boolean): ClassicPrimary =
    when (accent) {
        // Blue (default)
        AccentId.COBALT ->
            if (dark) ClassicPrimary(Color(0xFF74A7FF), Color(0xFF001B3D), Color(0xFF244A7A), Color(0xFFD7E7FF))
            else ClassicPrimary(Color(0xFF3482FF), Color(0xFFFFFFFF), Color(0xFFE8F1FF), Color(0xFF0B4FA8))

        // Red
        AccentId.CRIMSON ->
            if (dark) ClassicPrimary(Color(0xFFFF9A9E), Color(0xFF5C0A12), Color(0xFF8F2230), Color(0xFFFFDDDE))
            else ClassicPrimary(Color(0xFFD63A40), Color(0xFFFFFFFF), Color(0xFFFFDDDE), Color(0xFF5A0A10))

        // Gold
        AccentId.SUN ->
            if (dark) ClassicPrimary(Color(0xFFF7C45C), Color(0xFF3A2800), Color(0xFF7A5400), Color(0xFFFFE9C2))
            else ClassicPrimary(Color(0xFFE3A01C), Color(0xFF2B1A00), Color(0xFFFFE9C2), Color(0xFF3A2400))

        // Green
        AccentId.FROST ->
            if (dark) ClassicPrimary(Color(0xFF6BE3B0), Color(0xFF03281A), Color(0xFF146A49), Color(0xFFD3F5E6))
            else ClassicPrimary(Color(0xFF118553), Color(0xFFFFFFFF), Color(0xFFD3F5E6), Color(0xFF04301F))

        // Graphite
        AccentId.MONO ->
            if (dark) ClassicPrimary(Color(0xFFC9D0DF), Color(0xFF1F2736), Color(0xFF3B455B), Color(0xFFE3E7EF))
            else ClassicPrimary(Color(0xFF4B5568), Color(0xFFFFFFFF), Color(0xFFE3E7EF), Color(0xFF1B2333))
    }

fun classicAccentSwatch(accent: AccentId, dark: Boolean): Pair<Color, Color> =
    classicPrimary(accent, dark).let { it.primary to it.onPrimary }

private data class ClassicNeutral(
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
)

private val LightNeutral =
    ClassicNeutral(
        background = Color(0xFFF5F6F8),
        onBackground = Color(0xFF111214),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111214),
        surfaceVariant = Color(0xFFEDEEF0),
        onSurfaceVariant = Color(0xFF666B73),
        surfaceContainer = Color(0xFFF7F8FA),
        surfaceContainerHigh = Color(0xFFEFF1F3),
        outline = Color(0xFFD8DBDF),
        outlineVariant = Color(0xFFE6E8EB),
        error = Color(0xFFD63A40),
        onError = Color(0xFFFFFFFF),
    )

private val DarkNeutral =
    ClassicNeutral(
        background = Color(0xFF0E0F12),
        onBackground = Color(0xFFF2F3F5),
        surface = Color(0xFF1C1D21),
        onSurface = Color(0xFFF2F3F5),
        surfaceVariant = Color(0xFF2A2B30),
        onSurfaceVariant = Color(0xFFA8ADB4),
        surfaceContainer = Color(0xFF17181B),
        surfaceContainerHigh = Color(0xFF26272C),
        outline = Color(0xFF3C3E44),
        outlineVariant = Color(0xFF303238),
        error = Color(0xFFFF8A8F),
        onError = Color(0xFF4A0A10),
    )

private val AmoledNeutral =
    DarkNeutral.copy(
        background = Color(0xFF000000),
        surface = Color(0xFF131417),
        surfaceVariant = Color(0xFF232429),
        surfaceContainer = Color(0xFF0A0B0D),
        surfaceContainerHigh = Color(0xFF1D1E22),
        outlineVariant = Color(0xFF2A2C31),
    )

fun classicColors(
    dark: Boolean,
    amoled: Boolean = false,
    accent: AccentId = AccentId.COBALT,
    accentColor: Color? = null,
): PersonalityColors {
    val primary = accentColor?.let { classicPrimaryFromSeed(it, dark) } ?: classicPrimary(accent, dark)
    val neutral =
        when {
            !dark -> LightNeutral
            amoled -> AmoledNeutral
            else -> DarkNeutral
        }
    return PersonalityColors(
        primary = primary.primary,
        onPrimary = primary.onPrimary,
        primaryContainer = primary.primaryContainer,
        onPrimaryContainer = primary.onPrimaryContainer,
        background = neutral.background,
        onBackground = neutral.onBackground,
        surface = neutral.surface,
        onSurface = neutral.onSurface,
        surfaceVariant = neutral.surfaceVariant,
        onSurfaceVariant = neutral.onSurfaceVariant,
        surfaceContainer = neutral.surfaceContainer,
        surfaceContainerHigh = neutral.surfaceContainerHigh,
        outline = neutral.outline,
        outlineVariant = neutral.outlineVariant,
        error = neutral.error,
        onError = neutral.onError,
        shadow = Color(0xFF000000),
        scrim = Color(0xFF000000),
        screentoneOpacity = 0f,
        gridOpacity = 0f,
    )
}
