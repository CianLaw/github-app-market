package zed.rainxch.core.presentation.liquid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope

/**
 * Opaque bridge between common UI and the Android-only Miuix backdrop implementation.
 * [sourceModifier] records the page content into [platformBackdrop]'s graphics layer.
 */
class LiquidBackdropHandle(
    val sourceModifier: Modifier,
    val platformBackdrop: Any,
)

val LocalLiquidBackdrop = staticCompositionLocalOf<LiquidBackdropHandle?> { null }

@Composable
expect fun rememberLiquidBackdrop(onDraw: ContentDrawScope.() -> Unit): LiquidBackdropHandle?
