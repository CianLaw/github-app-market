package zed.rainxch.details.presentation.components.store

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.core.domain.model.account.github.GithubRelease
import zed.rainxch.core.domain.model.account.github.GithubRepoSummary
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.domain.utils.AssetVariant
import zed.rainxch.core.domain.utils.assetPlatformOf
import zed.rainxch.core.presentation.components.GitHubStoreImage
import zed.rainxch.core.presentation.components.buttons.KomiButton
import zed.rainxch.core.presentation.components.buttons.KomiButtonSize
import zed.rainxch.core.presentation.components.buttons.KomiButtonVariant
import zed.rainxch.core.presentation.components.icon.KomiIcon
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.utils.formatCount
import zed.rainxch.core.presentation.utils.formatReleasedAgo
import zed.rainxch.core.presentation.utils.toIcon
import zed.rainxch.core.presentation.utils.toLabel
import zed.rainxch.details.domain.model.RepoStats
import zed.rainxch.details.presentation.DetailsAction
import zed.rainxch.details.presentation.DetailsState
import zed.rainxch.details.presentation.components.ReleaseAssetsPicker
import zed.rainxch.details.presentation.components.ReleasesStatus
import zed.rainxch.details.presentation.components.ReleasesStatusCard
import zed.rainxch.details.presentation.components.VersionPicker
import zed.rainxch.details.presentation.components.VersionTypePicker
import zed.rainxch.details.presentation.components.sections.logs
import zed.rainxch.details.presentation.components.sections.releaseChannel
import zed.rainxch.details.presentation.utils.buildReleaseNotesSummary
import zed.rainxch.githubstore.core.presentation.res.*

enum class StoreDetailTab {
    OVERVIEW,
    RELEASES,
    STATS,
}

@Composable
fun StoreDetailTabBar(
    selected: StoreDetailTab,
    onSelect: (StoreDetailTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPersonality.current.colors
    val labels = listOf(
        StoreDetailTab.OVERVIEW to stringResource(Res.string.details_store_overview),
        StoreDetailTab.RELEASES to stringResource(Res.string.details_store_releases),
        StoreDetailTab.STATS to stringResource(Res.string.details_store_stats),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labels.forEach { (tab, label) ->
                val isSelected = tab == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(tab) }
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    KomiText(
                        text = label,
                        role = KomiTextRole.Title,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                        color = if (isSelected) colors.onBackground else colors.onSurfaceVariant,
                        maxLines = 1,
                        uppercase = false,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) colors.primary else androidx.compose.ui.graphics.Color.Transparent),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outline.copy(alpha = 0.55f)),
        )
    }
}

fun LazyListScope.storeOverviewTab(
    state: DetailsState,
    summary: String?,
    images: List<String>,
    platforms: List<DiscoveryPlatform>,
    onOpenReadme: (() -> Unit)?,
    onAction: (DetailsAction) -> Unit,
) {
    item(key = "overview_spacer") { Spacer(Modifier.height(16.dp)) }
    item(key = "overview_about_title") {
        StoreSectionTitle(stringResource(Res.string.details_store_project_about))
    }
    item(key = "overview_about_card") {
        StoreCard {
            if (summary.isNullOrBlank()) {
                KomiText(
                    text = stringResource(Res.string.details_store_no_summary),
                    role = KomiTextRole.Body,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = LocalPersonality.current.colors.onSurfaceVariant,
                    uppercase = false,
                )
            } else {
                KomiText(
                    text = summary,
                    role = KomiTextRole.Body,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = LocalPersonality.current.colors.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    uppercase = false,
                )
            }
            if (onOpenReadme != null) {
                Spacer(Modifier.height(2.dp))
                TextAction(
                    text = stringResource(Res.string.details_store_view_full_readme),
                    onClick = onOpenReadme,
                )
            }
        }
    }

    item(key = "overview_platform_title") {
        StoreSectionTitle(stringResource(Res.string.details_store_supported_platforms))
    }
    item(key = "overview_platform_card") {
        StoreCard {
            if (platforms.isEmpty()) {
                KomiText(
                    text = stringResource(Res.string.details_store_no_platforms),
                    role = KomiTextRole.Body,
                    fontSize = 13.sp,
                    color = LocalPersonality.current.colors.onSurfaceVariant,
                    uppercase = false,
                )
            } else {
                platforms.forEach { platform ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onAction(DetailsAction.OnPlatformChipClick(platform)) }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val icon = platform.toIcon()
                        if (icon != null) {
                            KomiIcon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = LocalPersonality.current.colors.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        KomiText(
                            text = platform.toLabel(),
                            role = KomiTextRole.Body,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = LocalPersonality.current.colors.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            uppercase = false,
                        )
                        KomiText(
                            text = stringResource(Res.string.details_store_supported),
                            role = KomiTextRole.Label,
                            fontSize = 11.sp,
                            color = LocalPersonality.current.colors.primary,
                            maxLines = 1,
                            uppercase = false,
                        )
                    }
                }
            }
        }
    }

    val screenshots = if (images.size > 1) images else emptyList()
    if (screenshots.isNotEmpty()) {
        item(key = "overview_screenshots_title") {
            StoreSectionTitle(stringResource(Res.string.details_store_screenshots))
        }
        item(key = "overview_screenshots") {
            BoxWithConstraints {
                val wideLayout = maxWidth >= 720.dp
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(screenshots) { image ->
                        val portrait = isLikelyPortraitScreenshot(image)
                        val cardHeight = if (wideLayout) 280.dp else 200.dp
                        val cardWidth = when {
                            portrait && wideLayout -> 160.dp
                            portrait -> 120.dp
                            wideLayout -> 340.dp
                            else -> 232.dp
                        }
                        Box(
                        modifier = Modifier
                            .width(cardWidth)
                            .height(cardHeight)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.dp,
                                LocalPersonality.current.colors.outline.copy(alpha = 0.6f),
                                RoundedCornerShape(16.dp),
                            )
                            .background(LocalPersonality.current.colors.surface),
                    ) {
                        GitHubStoreImage(
                            imageModel = { image },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(cardHeight),
                        )
                    }
                }
            }
        }
    }
    }

    item(key = "overview_info_title") {
        state.repository?.let {
            StoreSectionTitle(stringResource(Res.string.details_store_project_info))
        }
    }
    item(key = "overview_info_card") {
        val repository = state.repository
        if (repository != null) {
            ProjectInfoCard(
                repository = repository,
                stats = state.stats,
                authorName = state.userProfile?.name?.trim()?.takeIf { it.isNotBlank() },
                onAuthorClick = {
                    onAction(DetailsAction.OpenDeveloperProfile(repository.owner.login))
                },
            )
        }
    }
    item(key = "overview_bottom_space") { Spacer(Modifier.height(8.dp)) }
}

fun LazyListScope.storeReleasesTab(
    state: DetailsState,
    onAction: (DetailsAction) -> Unit,
    onOpenFullReleaseNotes: (() -> Unit)?,
) {
    releaseChannel(state = state, onAction = onAction)

    val status = when {
        state.releasesLoadFailed -> ReleasesStatus.FAILED
        state.isRetryingReleases -> ReleasesStatus.RETRYING
        !state.isLoading && state.allReleases.isEmpty() -> ReleasesStatus.EMPTY
        else -> null
    }

    item(key = "releases_status") {
        status?.let {
            ReleasesStatusCard(
                status = it,
                onRetry = { onAction(DetailsAction.RetryReleases) },
            )
        }
    }

    if (status != null) return

    item(key = "releases_selector_title") { Spacer(Modifier.height(16.dp)) }
    item(key = "releases_selector") {
        val selectedRelease = state.selectedRelease
        val crossPlatformAssets = remember(selectedRelease) {
            selectedRelease
                ?.assets
                ?.filter { assetPlatformOf(it.name) != null }
                .orEmpty()
                .toImmutableList()
        }
        val pinnedVariantLabel =
            state.installedApp?.preferredAssetVariant?.let { stored ->
                state.primaryAsset?.name?.let { name ->
                    AssetVariant.extract(name)?.takeIf { it.isNotBlank() }
                } ?: stored
            }
        StoreCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)) {
            VersionTypePicker(
                selectedCategory = state.selectedReleaseCategory,
                onAction = onAction,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReleaseAssetsPicker(
                    assetsList = state.installableAssets,
                    selectedAsset = state.primaryAsset,
                    isPickerVisible = state.isReleaseSelectorVisible,
                    pinnedVariant = pinnedVariantLabel,
                    showAllPlatforms = state.showAllPlatforms,
                    crossPlatformAssets = crossPlatformAssets,
                    onAction = onAction,
                    modifier = Modifier.weight(.62f),
                )
                VersionPicker(
                    selectedRelease = state.selectedRelease,
                    filteredReleases = state.filteredReleases,
                    isPickerVisible = state.isVersionPickerVisible,
                    onAction = onAction,
                    modifier = Modifier.weight(.38f),
                )
            }
        }
    }

    state.selectedRelease?.let { release ->
        item(key = "releases_notes_title") {
            StoreSectionTitle(stringResource(Res.string.details_store_release_notes))
        }
        item(key = "releases_notes_card") {
            ReleaseNotesCard(
                release = release,
                onOpenFullNotes = onOpenFullReleaseNotes,
            )
        }
    }

    if (state.allReleases.isNotEmpty()) {
        item(key = "releases_history_title") {
            StoreSectionTitle(stringResource(Res.string.details_store_release_history))
        }
        item(key = "releases_history_card") {
            StoreCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
                state.allReleases.take(8).forEach { release ->
                    ReleaseHistoryRow(
                        release = release,
                        selected = release.id == state.selectedRelease?.id,
                        onClick = { onAction(DetailsAction.SelectRelease(release)) },
                    )
                }
            }
        }
    }
    item(key = "releases_bottom_space") { Spacer(Modifier.height(8.dp)) }
}

fun LazyListScope.storeStatsTab(
    state: DetailsState,
    onOpenIssues: (() -> Unit)?,
    onOpenSecurity: (() -> Unit)?,
    onAction: (DetailsAction) -> Unit,
) {
    val repository = state.repository ?: return
    val stats = state.stats
    val stars = stats?.stars ?: repository.stargazersCount
    val forks = stats?.forks ?: repository.forksCount
    val issues = stats?.openIssues
    val downloads = stats?.totalDownloads?.takeIf { it > 0 } ?: repository.downloadCount
    item(key = "stats_spacer") { Spacer(Modifier.height(16.dp)) }
    item(key = "stats_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoreStatCard(
                    value = formatCount(stars),
                    label = stringResource(Res.string.stars),
                    modifier = Modifier.weight(1f),
                )
                StoreStatCard(
                    value = formatCount(forks),
                    label = stringResource(Res.string.forks),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoreStatCard(
                    value = issues?.let { formatCount(it) } ?: "—",
                    label = stringResource(Res.string.details_store_issues),
                    modifier = Modifier.weight(1f),
                )
                StoreStatCard(
                    value = formatCount(downloads),
                    label = stringResource(Res.string.downloads),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (onOpenIssues != null || onOpenSecurity != null) {
        item(key = "stats_actions") {
            StoreCard {
                if (onOpenIssues != null) {
                    ProjectLinkRow(
                        icon = Icons.Default.WarningAmber,
                        label = stringResource(Res.string.details_store_issues),
                        onClick = onOpenIssues,
                    )
                }
                if (onOpenSecurity != null) {
                    ProjectLinkRow(
                        icon = Icons.Default.Security,
                        label = stringResource(Res.string.repo_pages_details_security_button),
                        onClick = onOpenSecurity,
                    )
                }
            }
        }
    }

    if (state.installLogs.isNotEmpty()) {
        logs(state)
    }
    item(key = "stats_bottom_space") { Spacer(Modifier.height(8.dp)) }
}

@Composable
fun StoreSectionTitle(text: String) {
    val colors = LocalPersonality.current.colors
    KomiText(
        text = text,
        role = KomiTextRole.Title,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = colors.onBackground,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        maxLines = 1,
        uppercase = false,
    )
}

@Composable
fun StoreCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = 0.65f), shape)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        content()
    }
}

@Composable
private fun TextAction(
    text: String,
    onClick: () -> Unit,
) {
    val primary = LocalPersonality.current.colors.primary
    KomiText(
        text = text,
        role = KomiTextRole.Label,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = primary,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        maxLines = 1,
        uppercase = false,
    )
}

@Composable
private fun ProjectInfoCard(
    repository: GithubRepoSummary,
    stats: RepoStats?,
    authorName: String?,
    onAuthorClick: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val lastPush = formatReleasedAgo(repository.pushedAt ?: repository.updatedAt)
    val authorLabel = authorName ?: repository.owner.login
    StoreCard {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onAuthorClick).padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InfoLabel(stringResource(Res.string.details_store_author))
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(50))) {
                GitHubStoreImage(
                    imageModel = { repository.owner.avatarUrl },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(24.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            KomiText(
                text = authorLabel,
                role = KomiTextRole.Body,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                uppercase = false,
            )
            KomiText(
                text = "@${repository.owner.login}",
                role = KomiTextRole.Label,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                uppercase = false,
            )
        }
        StoreInfoRow(
            label = stringResource(Res.string.details_store_language),
            value = repository.language ?: "—",
        )
        StoreInfoRow(
            label = stringResource(Res.string.license),
            value = stats?.license ?: "—",
        )
        StoreInfoRow(
            label = stringResource(Res.string.details_store_default_branch),
            value = repository.defaultBranch,
        )
        if (lastPush != null) {
            StoreInfoRow(
                label = stringResource(Res.string.details_store_last_push),
                value = lastPush,
            )
        }
    }
}

@Composable
private fun InfoLabel(text: String) {
    KomiText(
        text = text,
        role = KomiTextRole.Label,
        fontSize = 12.sp,
        color = LocalPersonality.current.colors.onSurfaceVariant,
        modifier = Modifier.width(84.dp),
        maxLines = 1,
        uppercase = false,
    )
}

@Composable
private fun StoreInfoRow(
    label: String,
    value: String,
) {
    val colors = LocalPersonality.current.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InfoLabel(label)
        KomiText(
            text = value,
            role = KomiTextRole.Body,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            uppercase = false,
        )
    }
}

@Composable
private fun ReleaseNotesCard(
    release: GithubRelease,
    onOpenFullNotes: (() -> Unit)?,
) {
    val colors = LocalPersonality.current.colors
    val summary = remember(release.id, release.description) {
        buildReleaseNotesSummary(release.description)
    }
    StoreCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KomiText(
                text = release.tagName,
                role = KomiTextRole.Title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                uppercase = false,
            )
            KomiText(
                text = release.publishedAt.take(10),
                role = KomiTextRole.Label,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                uppercase = false,
            )
        }
        Spacer(Modifier.height(6.dp))
        KomiText(
            text = summary ?: stringResource(Res.string.no_release_notes),
            role = KomiTextRole.Body,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = colors.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            uppercase = false,
        )
        if (onOpenFullNotes != null) {
            Spacer(Modifier.height(2.dp))
            TextAction(
                text = stringResource(Res.string.details_store_full_release_notes),
                onClick = onOpenFullNotes,
            )
        }
    }
}

@Composable
private fun ReleaseHistoryRow(
    release: GithubRelease,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.primary.copy(alpha = 0.1f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KomiText(
            text = release.tagName,
            role = KomiTextRole.Label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) colors.primary else colors.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            uppercase = false,
        )
        if (release.isPrerelease) {
            KomiText(
                text = stringResource(Res.string.details_store_pre_release),
                role = KomiTextRole.Label,
                fontSize = 10.sp,
                color = colors.primary,
                maxLines = 1,
                uppercase = false,
            )
        }
        KomiText(
            text = release.publishedAt.take(10),
            role = KomiTextRole.Label,
            fontSize = 10.sp,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            uppercase = false,
        )
        if (selected) {
            KomiIcon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun StoreStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPersonality.current.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = 0.65f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        KomiText(
            text = value,
            role = KomiTextRole.Title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = colors.onSurface,
            maxLines = 1,
            uppercase = false,
        )
        KomiText(
            text = label,
            role = KomiTextRole.Label,
            fontSize = 11.sp,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            uppercase = false,
        )
    }
}

@Composable
private fun ProjectLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KomiIcon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(22.dp),
        )
        KomiText(
            text = label,
            role = KomiTextRole.Body,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            uppercase = false,
        )
        KomiIcon(
            imageVector = Icons.Default.OpenInBrowser,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }
}

private fun isLikelyPortraitScreenshot(url: String): Boolean {
    val value = url.substringBefore('?').lowercase()
    return MOBILE_SCREENSHOT_WORDS.any(value::contains)
}

private val MOBILE_SCREENSHOT_WORDS = listOf("iphone", "phone", "mobile", "android", "ios", "ipad")
