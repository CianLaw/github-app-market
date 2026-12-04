package zed.rainxch.core.presentation.components.bars

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableList
import top.yukonga.miuix.kmp.blur.Backdrop
import zed.rainxch.core.presentation.components.badge.KomiBadge
import zed.rainxch.core.presentation.components.badge.KomiBadgedBox
import zed.rainxch.core.presentation.components.badge.KomiBadgeSize
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.liquid.LocalLiquidBackdrop
import zed.rainxch.githubstore.core.presentation.liquid.component.FloatingBottomBar
import zed.rainxch.githubstore.core.presentation.liquid.component.FloatingBottomBarItem
import zed.rainxch.githubstore.core.presentation.liquid.component.LiquidBottomBarColors
import zed.rainxch.core.presentation.locals.LocalBottomBarAppearance
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.personality.ClassicPersonality

@Composable
internal actual fun PlatformClassicBottomBar(
    items: ImmutableList<KomiNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier,
) {
    val backdrop = LocalLiquidBackdrop.current?.platformBackdrop as? Backdrop
    val personality = LocalPersonality.current as? ClassicPersonality
    val barAppearance = LocalBottomBarAppearance.current
    if (backdrop == null || personality == null || !barAppearance.floating) {
        ClassicBottomBarFallback(items, selectedId, onSelect, modifier)
        return
    }

    val colors = personality.colors
    val idleTint = if (colors.isDark) Color(0xFF9B9BA1) else Color(0xFF8A8A8E)
    val selectedIndex = items.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)

    Box(
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        FloatingBottomBar(
            selectedIndex = selectedIndex,
            onSelected = { index -> items.getOrNull(index)?.let { onSelect(it.id) } },
            backdrop = backdrop,
            tabsCount = items.size,
            colors = LiquidBottomBarColors(
                accentColor = colors.primary,
                contentColor = colors.onSurface,
                containerColor = colors.surfaceContainer,
                isDark = colors.isDark,
            ),
            isBlurEnabled = barAppearance.glass,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                FloatingBottomBarItem(
                    modifier = Modifier.defaultMinSize(minWidth = 80.dp),
                    selected = selected,
                    onClick = { onSelect(item.id) },
                ) {
                    KomiBadgedBox(
                        badge = {
                            if (barAppearance.badges) {
                                KomiBadge(count = item.badgeCount, size = KomiBadgeSize.Sm)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon ?: item.icon else item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp),
                            tint = if (selected) colors.primary else idleTint,
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    KomiText(
                        text = item.label,
                        role = KomiTextRole.Label,
                        color = if (selected) colors.primary else idleTint,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
