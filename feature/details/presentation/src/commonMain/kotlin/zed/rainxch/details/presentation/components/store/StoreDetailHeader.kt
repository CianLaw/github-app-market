package zed.rainxch.details.presentation.components.store

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.core.domain.model.account.github.GithubRepoSummary
import zed.rainxch.core.domain.model.installation.InstallSource
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform
import zed.rainxch.core.presentation.components.GitHubStoreImage
import zed.rainxch.core.presentation.components.icon.KomiIcon
import zed.rainxch.core.presentation.components.overlays.KomiDropdown
import zed.rainxch.core.presentation.components.overlays.KomiMenuDivider
import zed.rainxch.core.presentation.components.overlays.KomiMenuEntry
import zed.rainxch.core.presentation.components.overlays.KomiMenuItem
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.utils.formatCount
import zed.rainxch.core.presentation.utils.toIcon
import zed.rainxch.core.presentation.utils.toLabel
import zed.rainxch.details.domain.model.RepoStats
import zed.rainxch.details.presentation.DetailsAction
import zed.rainxch.details.presentation.DetailsState
import zed.rainxch.githubstore.core.presentation.res.*

private val HeroHeight = 316.dp
private val HeroShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

@Composable
fun StoreDetailHeader(
    state: DetailsState,
    heroImage: String?,
    platforms: List<DiscoveryPlatform>,
    onAction: (DetailsAction) -> Unit,
) {
    val repository = state.repository ?: return
    val colors = LocalPersonality.current.colors
    val authorName = state.userProfile?.name?.trim()?.takeIf { it.isNotBlank() }
        ?: repository.owner.login
    val byline = stringResource(Res.string.details_store_byline, authorName)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val heroHeight = (maxWidth * 0.62f).coerceIn(252.dp, HeroHeight)
        Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .clip(HeroShape),
        ) {
            if (heroImage != null) {
                GitHubStoreImage(
                    imageModel = { heroImage },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(heroHeight),
                )
            } else {
                HeroGradientBackdrop(height = heroHeight)
                GitHubStoreImage(
                    imageModel = { repository.owner.avatarUrl },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 46.dp, y = (-28).dp)
                        .size(238.dp)
                        .alpha(0.16f)
                        .clip(CircleShape),
                )
            }

            // Keep the text and controls readable on any README image.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.30f),
                                0.36f to Color.Transparent,
                                0.60f to Color.Black.copy(alpha = 0.58f),
                                0.80f to Color.Black.copy(alpha = 0.86f),
                                1.0f to Color.Black.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroGlassButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.details_store_back),
                    onClick = { onAction(DetailsAction.OnNavigateBackClick) },
                )
                Spacer(Modifier.weight(1f))
                HeroGlassButton(
                    icon = if (state.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = stringResource(
                        if (state.isFavourite) Res.string.details_store_unfavorite else Res.string.details_store_favorite,
                    ),
                    onClick = { onAction(DetailsAction.OnToggleFavorite) },
                )
                Spacer(Modifier.width(8.dp))
                HeroMoreMenu(state = state, onAction = onAction)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(10.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface),
                    ) {
                        GitHubStoreImage(
                            imageModel = { repository.owner.avatarUrl },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(76.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KomiText(
                                text = byline,
                                role = KomiTextRole.Label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                uppercase = false,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clickable {
                                        onAction(
                                            DetailsAction.OpenDeveloperProfile(repository.owner.login),
                                        )
                                    },
                            )
                            if (repository.isFork) {
                                Spacer(Modifier.width(8.dp))
                                MiniHeroBadge(text = stringResource(Res.string.details_store_open_source))
                            }
                        }
                        KomiText(
                            text = repository.name,
                            role = KomiTextRole.Display,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            uppercase = false,
                        )
                    }
                }

                PlatformChipRow(
                    platforms = platforms,
                    onPlatformClick = { platform ->
                        onAction(DetailsAction.OnPlatformChipClick(platform))
                    },
                )
            }
        }

        StoreStatsStrip(
            stats = state.stats,
            repository = repository,
            installed = state.installedApp != null,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        }
    }
}

@Composable
private fun HeroGradientBackdrop(height: Dp) {
    val primary = LocalPersonality.current.colors.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.95f),
                        Color(0xFF243D72),
                        Color(0xFF0E1322),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 900f),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.88f, size.height * 0.22f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.12f, size.height * 0.7f),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.16f),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.8f, size.height * 0.92f),
            )
        }
    }
}

@Composable
private fun HeroGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun HeroMoreMenu(
    state: DetailsState,
    onAction: (DetailsAction) -> Unit,
) {
    val openLabel = stringResource(Res.string.open_repository)
    val starLabel = stringResource(
        if (state.isStarred) Res.string.details_store_unstar else Res.string.details_store_star,
    )
    val favouriteLabel = stringResource(
        if (state.isFavourite) Res.string.details_store_unfavorite else Res.string.details_store_favorite,
    )
    val shareLabel = stringResource(Res.string.share_repository)
    val refreshLabel = stringResource(Res.string.details_refresh)
    val unlinkLabel = stringResource(Res.string.details_unlink_external_app_menu)

    val entries = remember(
        state.isStarred,
        state.isFavourite,
        state.isRefreshing,
        state.installedApp?.installSource,
        openLabel,
        starLabel,
        favouriteLabel,
        shareLabel,
        refreshLabel,
        unlinkLabel,
    ) {
        buildList<KomiMenuEntry> {
            add(
                KomiMenuItem(
                    id = "open",
                    label = openLabel,
                    icon = Icons.Default.OpenInBrowser,
                ),
            )
            add(
                KomiMenuItem(
                    id = "star",
                    label = starLabel,
                    icon = if (state.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                ),
            )
            add(
                KomiMenuItem(
                    id = "favorite",
                    label = favouriteLabel,
                    icon = if (state.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                ),
            )
            add(
                KomiMenuItem(
                    id = "share",
                    label = shareLabel,
                    icon = Icons.Default.Share,
                ),
            )
            add(
                KomiMenuItem(
                    id = "refresh",
                    label = refreshLabel,
                    icon = Icons.Default.Refresh,
                    enabled = !state.isRefreshing,
                ),
            )
            if (state.installedApp?.installSource == InstallSource.MANUAL) {
                add(KomiMenuDivider)
                add(
                    KomiMenuItem(
                        id = "unlink",
                        label = unlinkLabel,
                        icon = Icons.Default.LinkOff,
                    ),
                )
            }
        }.toImmutableList()
    }

    KomiDropdown(
        entries = entries,
        onSelect = { item ->
            when (item.id) {
                "open" -> onAction(DetailsAction.OpenRepoInBrowser)
                "star" -> onAction(DetailsAction.OnToggleStar)
                "favorite" -> onAction(DetailsAction.OnToggleFavorite)
                "share" -> onAction(DetailsAction.OnShareClick)
                "refresh" -> onAction(DetailsAction.Refresh)
                "unlink" -> onAction(DetailsAction.OnUnlinkExternalApp)
            }
        },
        trigger = { onClick ->
            HeroGlassButton(
                icon = Icons.Default.MoreVert,
                contentDescription = stringResource(Res.string.details_store_more),
                onClick = onClick,
            )
        },
    )
}

@Composable
private fun MiniHeroBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        KomiText(
            text = text,
            role = KomiTextRole.Label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            uppercase = false,
        )
    }
}

@Composable
private fun PlatformChipRow(
    platforms: List<DiscoveryPlatform>,
    onPlatformClick: (DiscoveryPlatform) -> Unit,
) {
    if (platforms.isEmpty()) {
        KomiText(
            text = stringResource(Res.string.details_store_no_platforms),
            role = KomiTextRole.Label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            uppercase = false,
        )
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        platforms.forEach { platform ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                    .clickable { onPlatformClick(platform) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val icon = platform.toIcon()
                if (icon != null) {
                    KomiIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
                KomiText(
                    text = platform.toLabel(),
                    role = KomiTextRole.Label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    uppercase = false,
                )
            }
        }
    }
}

@Composable
fun StoreStatsStrip(
    stats: RepoStats?,
    repository: GithubRepoSummary,
    installed: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPersonality.current.colors
    val shape = RoundedCornerShape(20.dp)
    val stars = stats?.stars ?: repository.stargazersCount
    val forks = stats?.forks ?: repository.forksCount
    val openIssues = stats?.openIssues
    val downloads = stats?.totalDownloads?.takeIf { it > 0 } ?: repository.downloadCount
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = 0.7f), shape)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StoreStatCell(
            value = formatCount(stars),
            label = stringResource(Res.string.stars),
            modifier = Modifier.weight(1f),
        )
        StoreStatDivider()
        StoreStatCell(
            value = formatCount(forks),
            label = stringResource(Res.string.forks),
            modifier = Modifier.weight(1f),
        )
        StoreStatDivider()
        StoreStatCell(
            value = openIssues?.let { formatCount(it) } ?: "—",
            label = stringResource(Res.string.details_store_issues),
            modifier = Modifier.weight(1f),
        )
        StoreStatDivider()
        StoreStatCell(
            value = formatCount(downloads),
            label = stringResource(Res.string.downloads),
            modifier = Modifier.weight(1f),
        )
        if (installed) {
            StoreStatDivider()
            StoreStatCell(
                value = "✓",
                label = stringResource(Res.string.installed),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StoreStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPersonality.current.colors
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        KomiText(
            text = value,
            role = KomiTextRole.Title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = colors.onSurface,
            maxLines = 1,
            uppercase = false,
        )
        KomiText(
            text = label,
            role = KomiTextRole.Label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            uppercase = false,
        )
    }
}

@Composable
private fun StoreStatDivider() {
    val colors = LocalPersonality.current.colors
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(colors.outline.copy(alpha = 0.6f)),
    )
}
