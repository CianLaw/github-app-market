@file:OptIn(ExperimentalTime::class)

package zed.rainxch.apps.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.apps.presentation.components.InstalledAppIcon
import zed.rainxch.apps.presentation.components.UpdatesBanner
import zed.rainxch.apps.presentation.model.AppItem
import zed.rainxch.apps.presentation.model.InstalledAppUi
import zed.rainxch.apps.presentation.model.UpdateState
import zed.rainxch.core.presentation.components.bars.KomiTopBar
import zed.rainxch.core.presentation.components.bars.KomiTopBarSize
import zed.rainxch.core.presentation.components.buttons.KomiButton
import zed.rainxch.core.presentation.components.buttons.KomiButtonSize
import zed.rainxch.core.presentation.components.buttons.KomiButtonVariant
import zed.rainxch.core.presentation.components.buttons.KomiIconButton
import zed.rainxch.core.presentation.components.icon.KomiIcon
import zed.rainxch.core.presentation.components.overlays.KomiToastState
import zed.rainxch.core.presentation.components.overlays.rememberKomiToastState
import zed.rainxch.core.presentation.components.progress.KomiLinearProgress
import zed.rainxch.core.presentation.components.refresh.KomiPullToRefresh
import zed.rainxch.core.presentation.components.scaffold.KomiScaffold
import zed.rainxch.core.presentation.components.surfaces.KomiSurface
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.utils.ObserveAsEvents
import zed.rainxch.core.presentation.utils.constrainedContentWidth
import zed.rainxch.core.presentation.utils.formatLastChecked
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.app_updates_back
import zed.rainxch.githubstore.core.presentation.res.app_updates_checking
import zed.rainxch.githubstore.core.presentation.res.app_updates_empty_subtitle
import zed.rainxch.githubstore.core.presentation.res.app_updates_empty_title
import zed.rainxch.githubstore.core.presentation.res.app_updates_last_checked
import zed.rainxch.githubstore.core.presentation.res.app_updates_manage_all
import zed.rainxch.githubstore.core.presentation.res.app_updates_pending_hint
import zed.rainxch.githubstore.core.presentation.res.app_updates_pending_title
import zed.rainxch.githubstore.core.presentation.res.app_updates_scope
import zed.rainxch.githubstore.core.presentation.res.app_updates_scope_body
import zed.rainxch.githubstore.core.presentation.res.app_updates_scan_phone
import zed.rainxch.githubstore.core.presentation.res.app_updates_section
import zed.rainxch.githubstore.core.presentation.res.app_updates_subtitle
import zed.rainxch.githubstore.core.presentation.res.app_updates_title
import zed.rainxch.githubstore.core.presentation.res.app_updates_up_to_date_count
import zed.rainxch.githubstore.core.presentation.res.cancel
import zed.rainxch.githubstore.core.presentation.res.check_for_updates
import zed.rainxch.githubstore.core.presentation.res.install
import zed.rainxch.githubstore.core.presentation.res.installing
import zed.rainxch.githubstore.core.presentation.res.update

@Composable
fun AppUpdatesRoot(
    onNavigateBack: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToExternalImport: () -> Unit,
    viewModel: AppsViewModel,
    state: AppsState,
) {
    val toastState = rememberKomiToastState()
    val coroutineScope = rememberCoroutineScope()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.onAction(AppsAction.OnLifecycleResume)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is AppsEvent.ShowError -> {
                coroutineScope.launch { toastState.danger(event.message) }
            }

            is AppsEvent.ShowSuccess -> {
                coroutineScope.launch { toastState.success(event.message) }
            }

            AppsEvent.NavigateToExternalImport -> onNavigateToExternalImport()

            is AppsEvent.NavigateToRepo -> Unit
        }
    }

    AppUpdatesScreen(
        state = state,
        onAction = viewModel::onAction,
        toastState = toastState,
        onNavigateBack = onNavigateBack,
        onNavigateToApps = onNavigateToApps,
        onNavigateToExternalImport = onNavigateToExternalImport,
    )
}

@Composable
fun AppUpdatesScreen(
    state: AppsState,
    onAction: (AppsAction) -> Unit,
    toastState: KomiToastState,
    onNavigateBack: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToExternalImport: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val shape = LocalPersonality.current.shape

    val allApps = state.apps
    val pendingApps =
        allApps.filter {
            it.installedApp.isPendingInstall &&
                it.installedApp.pendingInstallFilePath != null
        }
    val updateApps =
        allApps.filter {
            it.installedApp.isUpdateAvailable &&
                it.installedApp.updateCheckEnabled &&
                !it.installedApp.isPendingInstall
        }
    val idleApps =
        allApps.filter {
            !it.installedApp.isUpdateAvailable &&
                !it.installedApp.isPendingInstall
        }

    val subtitle =
        when {
            state.isCheckingForUpdates -> stringResource(Res.string.app_updates_checking)
            state.lastCheckedTimestamp != null ->
                stringResource(
                    Res.string.app_updates_last_checked,
                    formatLastChecked(state.lastCheckedTimestamp!!),
                )
            else -> stringResource(Res.string.app_updates_subtitle)
        }

    KomiScaffold(
        topBar = {
            KomiTopBar(
                title = stringResource(Res.string.app_updates_title),
                subtitle = subtitle,
                size = KomiTopBarSize.Compact,
                leading = {
                    KomiIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.app_updates_back),
                        onClick = onNavigateBack,
                        variant = KomiButtonVariant.Tonal,
                    )
                },
                actions = {
                    KomiIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = stringResource(Res.string.check_for_updates),
                        onClick = { onAction(AppsAction.OnCheckAllForUpdates) },
                        variant = KomiButtonVariant.Tonal,
                        enabled = !state.isCheckingForUpdates,
                    )
                },
            )
        },
        toastState = toastState,
    ) { innerPadding ->
        KomiPullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(AppsAction.OnRefresh) },
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier =
                        Modifier
                            .constrainedContentWidth()
                            .fillMaxHeight()
                            .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (updateApps.isNotEmpty()) {
                        item(key = "updates-banner") {
                            UpdatesBanner(
                                count = updateApps.size,
                                isExpanded = state.isUpdatesSectionExpanded,
                                isUpdatingAll = state.isUpdatingAll,
                                updateAllProgress = state.updateAllProgress,
                                updateAllEnabled = updateApps.isNotEmpty(),
                                onUpdateAll = { onAction(AppsAction.OnUpdateAll) },
                                onCancelUpdateAll = { onAction(AppsAction.OnCancelUpdateAll) },
                                onToggleExpanded = { onAction(AppsAction.OnToggleUpdatesSection) },
                            )
                        }
                    }

                    if (pendingApps.isNotEmpty()) {
                        item(key = "pending-header") {
                            AppUpdatesSectionHeader(
                                title = stringResource(Res.string.app_updates_pending_title),
                                count = pendingApps.size,
                            )
                        }

                        items(
                            items = pendingApps,
                            key = { "pending-${it.installedApp.packageName}" },
                        ) { appItem ->
                            PendingInstallCard(
                                appItem = appItem,
                                onInstall = {
                                    onAction(AppsAction.OnInstallPendingApp(appItem.installedApp))
                                },
                            )
                        }
                    }

                    if (updateApps.isNotEmpty() && state.isUpdatesSectionExpanded) {
                        item(key = "updates-header") {
                            AppUpdatesSectionHeader(
                                title = stringResource(Res.string.app_updates_section),
                                count = updateApps.size,
                            )
                        }

                        items(
                            items = updateApps,
                            key = { "update-${it.installedApp.packageName}" },
                        ) { appItem ->
                            UpdateAppCard(
                                appItem = appItem,
                                onUpdate = {
                                    onAction(AppsAction.OnUpdateApp(appItem.installedApp))
                                },
                                onCancel = {
                                    onAction(AppsAction.OnCancelUpdate(appItem.installedApp.packageName))
                                },
                            )
                        }
                    }

                    if (pendingApps.isEmpty() && updateApps.isEmpty() && !state.isLoading) {
                        item(key = "empty") {
                            EmptyUpdatesCard(
                                onCheck = { onAction(AppsAction.OnCheckAllForUpdates) },
                                onScan = onNavigateToExternalImport,
                            )
                        }
                    } else if (idleApps.isNotEmpty()) {
                        item(key = "up-to-date-summary") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                KomiIcon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                KomiText(
                                    text = stringResource(
                                        Res.string.app_updates_up_to_date_count,
                                        idleApps.size,
                                    ),
                                    role = KomiTextRole.Body,
                                    fontSize = 13.sp,
                                    uppercase = false,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (pendingApps.isNotEmpty() || updateApps.isNotEmpty()) {
                        item(key = "scope-card") {
                            ScopeCard(
                                onManageAll = onNavigateToApps,
                                onScanPhone = onNavigateToExternalImport,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppUpdatesSectionHeader(
    title: String,
    count: Int,
) {
    val colors = LocalPersonality.current.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KomiText(
            text = title,
            role = KomiTextRole.Title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            uppercase = false,
            color = colors.onBackground,
        )
        KomiText(
            text = count.toString(),
            role = KomiTextRole.Body,
            fontSize = 12.sp,
            uppercase = false,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun PendingInstallCard(
    appItem: AppItem,
    onInstall: () -> Unit,
) {
    val app = appItem.installedApp
    val colors = LocalPersonality.current.colors
    val shape = LocalPersonality.current.shape

    KomiSurface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InstalledAppIcon(
                packageName = app.packageName,
                appName = app.appName,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(shape.corner)),
                apkFilePath = app.pendingInstallFilePath,
            )
            Column(modifier = Modifier.weight(1f)) {
                KomiText(
                    text = app.appName,
                    role = KomiTextRole.Title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    uppercase = false,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                KomiText(
                    text = stringResource(Res.string.app_updates_pending_hint),
                    role = KomiTextRole.Body,
                    fontSize = 12.sp,
                    uppercase = false,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            KomiButton(
                onClick = onInstall,
                label = stringResource(Res.string.install),
                variant = KomiButtonVariant.Primary,
                size = KomiButtonSize.Sm,
                leadingIcon = Icons.Default.Update,
            )
        }
    }
}

@Composable
private fun UpdateAppCard(
    appItem: AppItem,
    onUpdate: () -> Unit,
    onCancel: () -> Unit,
) {
    val app = appItem.installedApp
    val colors = LocalPersonality.current.colors
    val shape = LocalPersonality.current.shape
    val isBusy =
        appItem.updateState is UpdateState.Downloading ||
            appItem.updateState is UpdateState.Installing ||
            appItem.updateState is UpdateState.CheckingUpdate

    KomiSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InstalledAppIcon(
                    packageName = app.packageName,
                    appName = app.appName,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(shape.corner)),
                    apkFilePath = app.pendingInstallFilePath,
                )

                Column(modifier = Modifier.weight(1f)) {
                    KomiText(
                        text = app.appName,
                        role = KomiTextRole.Title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        uppercase = false,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    KomiText(
                        text = appItem.versionLabel,
                        role = KomiTextRole.Body,
                        fontSize = 12.sp,
                        uppercase = false,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                when {
                    isBusy -> {
                        KomiButton(
                            onClick = onCancel,
                            label = stringResource(Res.string.cancel),
                            variant = KomiButtonVariant.Outline,
                            size = KomiButtonSize.Sm,
                        )
                    }

                    else -> {
                        KomiButton(
                            onClick = onUpdate,
                            label = stringResource(Res.string.update),
                            variant = KomiButtonVariant.Primary,
                            size = KomiButtonSize.Sm,
                            leadingIcon = Icons.Default.Update,
                        )
                    }
                }
            }

            when (val updateState = appItem.updateState) {
                UpdateState.CheckingUpdate -> {
                    UpdateProgressLine(
                        text = stringResource(Res.string.check_for_updates),
                        progress = null,
                    )
                }

                UpdateState.Downloading -> {
                    UpdateProgressLine(
                        text = appItem.downloadProgress?.let { "$it%" }.orEmpty(),
                        progress = appItem.downloadProgress?.toFloat()?.div(100f),
                    )
                }

                UpdateState.Installing -> {
                    UpdateProgressLine(
                        text = stringResource(Res.string.installing),
                        progress = null,
                    )
                }

                is UpdateState.Error -> {
                    KomiText(
                        text = updateState.message,
                        role = KomiTextRole.Body,
                        fontSize = 12.sp,
                        uppercase = false,
                        color = colors.error,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun UpdateProgressLine(
    text: String,
    progress: Float?,
) {
    val colors = LocalPersonality.current.colors
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        if (text.isNotBlank()) {
            KomiText(
                text = text,
                role = KomiTextRole.Body,
                fontSize = 12.sp,
                uppercase = false,
                color = colors.onSurfaceVariant,
            )
        }
        if (progress != null) {
            Spacer(Modifier.height(6.dp))
            KomiLinearProgress(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun EmptyUpdatesCard(
    onCheck: () -> Unit,
    onScan: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KomiIcon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(48.dp),
        )
        KomiText(
            text = stringResource(Res.string.app_updates_empty_title),
            role = KomiTextRole.Title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            uppercase = false,
            color = colors.onBackground,
        )
        KomiText(
            text = stringResource(Res.string.app_updates_empty_subtitle),
            role = KomiTextRole.Body,
            fontSize = 13.sp,
            uppercase = false,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        KomiButton(
            onClick = onCheck,
            label = stringResource(Res.string.check_for_updates),
            variant = KomiButtonVariant.Primary,
            leadingIcon = Icons.Default.Refresh,
            fullWidth = true,
        )
        KomiButton(
            onClick = onScan,
            label = stringResource(Res.string.app_updates_scan_phone),
            variant = KomiButtonVariant.Outline,
            fullWidth = true,
        )
    }
}

@Composable
private fun ScopeCard(
    onManageAll: () -> Unit,
    onScanPhone: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val shape = LocalPersonality.current.shape

    KomiSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KomiText(
                text = stringResource(Res.string.app_updates_scope),
                role = KomiTextRole.Title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                uppercase = false,
                color = colors.onSurface,
            )
            KomiText(
                text = stringResource(Res.string.app_updates_scope_body),
                role = KomiTextRole.Body,
                fontSize = 12.sp,
                uppercase = false,
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KomiButton(
                    onClick = onManageAll,
                    label = stringResource(Res.string.app_updates_manage_all),
                    variant = KomiButtonVariant.Outline,
                    size = KomiButtonSize.Sm,
                    modifier = Modifier.weight(1f),
                )
                KomiButton(
                    onClick = onScanPhone,
                    label = stringResource(Res.string.app_updates_scan_phone),
                    variant = KomiButtonVariant.Tonal,
                    size = KomiButtonSize.Sm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
