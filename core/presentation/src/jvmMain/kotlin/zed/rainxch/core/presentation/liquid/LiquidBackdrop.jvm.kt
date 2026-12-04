package zed.rainxch.core.presentation.liquid

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.drawscope.ContentDrawScope

@Composable
actual fun rememberLiquidBackdrop(onDraw: ContentDrawScope.() -> Unit): LiquidBackdropHandle? = null
