package zed.rainxch.core.presentation.personality

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The device wallpaper accent (Android 12+ Monet palette). Null means the platform has no
 * system accent colour, in which case the app keeps its own accent palette.
 */
@Composable
expect fun rememberSystemAccentColor(dark: Boolean): Color?
