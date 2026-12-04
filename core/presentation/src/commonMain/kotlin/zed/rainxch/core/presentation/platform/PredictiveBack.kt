package zed.rainxch.core.presentation.platform

import androidx.compose.runtime.Composable

/**
 * Predictive back is an opt-in manifest flag on Android 14+. The flag can be flipped at
 * runtime through ApplicationInfo, then the activity is recreated so the window picks it up.
 */
expect fun isPredictiveBackSupported(): Boolean

@Composable
expect fun ApplyPredictiveBackPreference(enabled: Boolean)
