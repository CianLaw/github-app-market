package zed.rainxch.core.presentation.locals

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

@Immutable
data class BottomBarAppearance(
    val floating: Boolean = true,
    val glass: Boolean = true,
    val badges: Boolean = true,
)

val LocalBottomBarAppearance = compositionLocalOf { BottomBarAppearance() }
