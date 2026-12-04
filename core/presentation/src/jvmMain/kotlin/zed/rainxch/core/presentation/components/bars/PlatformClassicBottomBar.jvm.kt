package zed.rainxch.core.presentation.components.bars

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.ImmutableList

@Composable
internal actual fun PlatformClassicBottomBar(
    items: ImmutableList<KomiNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier,
) {
    ClassicBottomBarFallback(items, selectedId, onSelect, modifier)
}
