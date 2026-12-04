package zed.rainxch.core.presentation.liquid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

@Composable
actual fun rememberLiquidBackdrop(onDraw: ContentDrawScope.() -> Unit): LiquidBackdropHandle? {
    if (!isRuntimeShaderSupported()) return null
    val backdrop = rememberLayerBackdrop { onDraw() }
    return remember(backdrop) {
        LiquidBackdropHandle(
            sourceModifier = Modifier.layerBackdrop(backdrop),
            platformBackdrop = backdrop,
        )
    }
}
