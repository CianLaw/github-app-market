package zed.rainxch.tweaks.presentation.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import zed.rainxch.core.domain.isAndroid
import zed.rainxch.core.presentation.components.buttons.KomiIconButton
import zed.rainxch.core.presentation.components.buttons.KomiIconButtonSize
import zed.rainxch.core.presentation.components.buttons.KomiSegmented
import zed.rainxch.core.presentation.components.buttons.KomiSegmentedItem
import zed.rainxch.core.presentation.components.bars.KomiTopBar
import zed.rainxch.core.presentation.components.inputs.KomiSwitch
import zed.rainxch.core.presentation.components.scaffold.KomiScaffold
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.platform.isPredictiveBackSupported
import zed.rainxch.core.presentation.utils.constrainedContentWidth
import zed.rainxch.githubstore.core.presentation.res.*
import zed.rainxch.tweaks.presentation.TweaksAction
import zed.rainxch.tweaks.presentation.TweaksState
import zed.rainxch.tweaks.presentation.TweaksViewModel
import zed.rainxch.tweaks.presentation.components.shell.SettingsDrillRow
import zed.rainxch.tweaks.presentation.components.shell.SettingsGroup
import zed.rainxch.tweaks.presentation.components.shell.SettingsRow
import zed.rainxch.tweaks.presentation.components.shell.SettingsSectionHead
import zed.rainxch.tweaks.presentation.components.shell.TweaksDecorSlot
import zed.rainxch.tweaks.presentation.components.shell.tweaksKicker

private enum class DarkModeChoice { SYSTEM, LIGHT, DARK }

private fun Boolean?.toDarkModeChoice(): DarkModeChoice =
    when (this) {
        true -> DarkModeChoice.DARK
        false -> DarkModeChoice.LIGHT
        null -> DarkModeChoice.SYSTEM
    }

private fun DarkModeChoice.toIsDark(): Boolean? =
    when (this) {
        DarkModeChoice.DARK -> true
        DarkModeChoice.LIGHT -> false
        DarkModeChoice.SYSTEM -> null
    }

@Composable
fun ThemeSettingsRoot(
    onNavigateBack: () -> Unit,
    viewModel: TweaksViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    KomiScaffold(
        topBar = {
            KomiTopBar(
                title = stringResource(Res.string.theme_settings_title),
                titleAccent = tweaksKicker(TweaksDecorSlot.Settings),
                leading = {
                    KomiIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.navigate_back),
                        onClick = onNavigateBack,
                    )
                },
            )
        },
        grid = true,
        screentone = true,
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .constrainedContentWidth()
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsSectionHead(
                    label = stringResource(Res.string.theme_section_appearance),
                    slot = TweaksDecorSlot.LookAndFeel,
                )
                appearanceGroup(state = state, onAction = viewModel::onAction)

                if (isAndroid()) {
                    SettingsSectionHead(
                        label = stringResource(Res.string.theme_section_navigation),
                        slot = TweaksDecorSlot.Settings,
                    )
                    navigationGroup(state = state, onAction = viewModel::onAction)
                }

                SettingsSectionHead(
                    label = stringResource(Res.string.theme_section_interaction),
                    slot = TweaksDecorSlot.Settings,
                )
                scaleGroup(state = state, onAction = viewModel::onAction)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun appearanceGroup(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    val modeItems =
        persistentListOf(
            KomiSegmentedItem(value = DarkModeChoice.SYSTEM, title = stringResource(Res.string.theme_system)),
            KomiSegmentedItem(value = DarkModeChoice.LIGHT, title = stringResource(Res.string.theme_light)),
            KomiSegmentedItem(value = DarkModeChoice.DARK, title = stringResource(Res.string.theme_dark)),
        )
    val android = isAndroid()

    SettingsGroup {
        SettingsRow(
            title = stringResource(Res.string.theme_dark_mode),
            last = !state.isAmoledThemeEnabled && !android,
            trailing = {
                KomiSegmented(
                    selected = state.isDarkTheme.toDarkModeChoice(),
                    onSelect = { onAction(TweaksAction.OnDarkThemeChange(it.toIsDark())) },
                    size = KomiIconButtonSize.Sm,
                    items = modeItems,
                )
            },
        )
        SettingsRow(
            title = stringResource(Res.string.amoled_black_theme),
            subtitle = stringResource(Res.string.amoled_black_description),
            last = !android,
            trailing = {
                KomiSwitch(
                    checked = state.isAmoledThemeEnabled,
                    onCheckedChange = { onAction(TweaksAction.OnAmoledThemeToggled(it)) },
                )
            },
        )
        if (android) {
            SettingsRow(
                title = stringResource(Res.string.theme_use_monet),
                last = false,
                trailing = {
                    KomiSwitch(
                        checked = state.isMonetEnabled,
                        onCheckedChange = { onAction(TweaksAction.OnMonetToggled(it)) },
                    )
                },
            )
            SettingsRow(
                title = stringResource(Res.string.theme_blur),
                subtitle = stringResource(Res.string.theme_blur_summary),
                last = false,
                trailing = {
                    KomiSwitch(
                        checked = state.isBlurEnabled,
                        onCheckedChange = { onAction(TweaksAction.OnBlurToggled(it)) },
                    )
                },
            )
            SettingsRow(
                title = stringResource(Res.string.theme_floating_bar),
                subtitle = stringResource(Res.string.theme_floating_bar_summary),
                last = false,
                trailing = {
                    KomiSwitch(
                        checked = state.isFloatingBottomBarEnabled,
                        onCheckedChange = { onAction(TweaksAction.OnFloatingBottomBarToggled(it)) },
                    )
                },
            )
            if (state.isFloatingBottomBarEnabled) {
                SettingsRow(
                    title = stringResource(Res.string.theme_glass),
                    subtitle = stringResource(Res.string.theme_glass_summary),
                    last = false,
                    trailing = {
                        KomiSwitch(
                            checked = state.isFloatingBottomBarGlassEnabled,
                            onCheckedChange = { onAction(TweaksAction.OnFloatingBottomBarGlassToggled(it)) },
                        )
                    },
                )
            }
            SettingsRow(
                title = stringResource(Res.string.theme_nav_badge),
                subtitle = stringResource(Res.string.theme_nav_badge_summary),
                last = true,
                trailing = {
                    KomiSwitch(
                        checked = state.isNavigationBadgeEnabled,
                        onCheckedChange = { onAction(TweaksAction.OnNavigationBadgeToggled(it)) },
                    )
                },
            )
        }
    }
}

@Composable
private fun navigationGroup(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    SettingsGroup {
        SettingsRow(
            title = stringResource(Res.string.bottom_nav_home_title),
            subtitle = stringResource(Res.string.theme_nav_home_summary),
            last = false,
            trailing = {
                KomiSwitch(
                    checked = "home" in state.enabledNavTabs,
                    onCheckedChange = { onAction(TweaksAction.OnNavigationTabToggled("home", it)) },
                )
            },
        )
        SettingsRow(
            title = stringResource(Res.string.bottom_nav_github_title),
            subtitle = stringResource(Res.string.theme_nav_github_summary),
            last = false,
            trailing = {
                KomiSwitch(
                    checked = "github" in state.enabledNavTabs,
                    onCheckedChange = { onAction(TweaksAction.OnNavigationTabToggled("github", it)) },
                )
            },
        )
        SettingsRow(
            title = stringResource(Res.string.bottom_nav_profile_title),
            subtitle = stringResource(Res.string.theme_nav_profile_fixed),
            last = true,
            trailing = {
                KomiSwitch(
                    checked = true,
                    onCheckedChange = null,
                    enabled = false,
                )
            },
        )
    }
}

@Composable
private fun scaleGroup(
    state: TweaksState,
    onAction: (TweaksAction) -> Unit,
) {
    val colors = LocalPersonality.current.colors
    var sliderValue by remember(state.pageScale) { mutableFloatStateOf(state.pageScale) }

    SettingsGroup {
        if (isPredictiveBackSupported()) {
            SettingsRow(
                title = stringResource(Res.string.theme_predictive_back),
                subtitle = stringResource(Res.string.theme_predictive_back_summary),
                last = false,
                trailing = {
                    KomiSwitch(
                        checked = state.isPredictiveBackEnabled,
                        onCheckedChange = { onAction(TweaksAction.OnPredictiveBackToggled(it)) },
                    )
                },
            )
        }
        SettingsRow(
            title = stringResource(Res.string.theme_page_scale),
            subtitle = stringResource(Res.string.theme_page_scale_summary),
            last = true,
            trailing = {
                KomiText(
                    text = "${(sliderValue * 100).toInt()}%",
                    role = KomiTextRole.Label,
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    uppercase = false,
                )
            },
        )
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onAction(TweaksAction.OnPageScaleChanged(sliderValue)) },
            valueRange = 0.8f..1.1f,
            steps = 5,
            colors =
                SliderDefaults.colors(
                    thumbColor = colors.primary,
                    activeTrackColor = colors.primary,
                    inactiveTrackColor = colors.surfaceVariant,
                ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )
    }
}
