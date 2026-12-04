package zed.rainxch.core.presentation.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual fun isPredictiveBackSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

@Composable
actual fun ApplyPredictiveBackPreference(enabled: Boolean) {
    if (!isPredictiveBackSupported()) return
    val context = LocalContext.current
    val activity = context.findActivity()
    val applied = remember { mutableStateOf(enabled) }
    LaunchedEffect(enabled) {
        if (enabled == applied.value) return@LaunchedEffect
        runCatching {
            val method =
                ApplicationInfo::class.java.getDeclaredMethod(
                    "setEnableOnBackInvokedCallback",
                    Boolean::class.javaPrimitiveType,
                )
            method.isAccessible = true
            method.invoke(context.applicationContext.applicationInfo, enabled)
        }
        applied.value = enabled
        activity?.recreate()
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
