package zed.rainxch.core.presentation.personality

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberSystemAccentColor(dark: Boolean): Color? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return remember(context, dark) {
        val candidates =
            if (dark) {
                listOf("system_accent1_300", "system_accent1_400", "system_accent1_500")
            } else {
                listOf("system_accent1_600", "system_accent1_500", "system_accent1_400")
            }
        candidates.firstNotNullOfOrNull { name ->
            val id = context.resources.getIdentifier(name, "color", "android")
            if (id == 0) null else Color(context.resources.getColor(id, null))
        }
    }
}
