package zed.rainxch.githubstore.app.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import githubappmarket.composeapp.generated.resources.Res as AppRes
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import zed.rainxch.core.presentation.components.bars.KomiTopBar
import zed.rainxch.core.presentation.components.bars.KomiTopBarSize
import zed.rainxch.core.presentation.components.chips.KomiChip
import zed.rainxch.core.presentation.components.chips.KomiChipKind
import zed.rainxch.core.presentation.components.scaffold.KomiScaffold
import zed.rainxch.core.presentation.components.surfaces.KomiSurface
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.spacing.Spacing
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.leaderboard_error
import zed.rainxch.githubstore.core.presentation.res.leaderboard_forks
import zed.rainxch.githubstore.core.presentation.res.leaderboard_hero_count
import zed.rainxch.githubstore.core.presentation.res.leaderboard_hero_updated
import zed.rainxch.githubstore.core.presentation.res.leaderboard_loading
import zed.rainxch.githubstore.core.presentation.res.leaderboard_note
import zed.rainxch.githubstore.core.presentation.res.leaderboard_retry
import zed.rainxch.githubstore.core.presentation.res.leaderboard_stars
import zed.rainxch.githubstore.core.presentation.res.leaderboard_subtitle
import zed.rainxch.githubstore.core.presentation.res.leaderboard_title
import kotlin.math.roundToInt

@Serializable
data class LeaderboardData(
    val updatedAt: String = "",
    val coverage: String = "",
    val categories: List<LeaderboardCategory> = emptyList(),
)

@Serializable
data class LeaderboardCategory(
    val id: String = "",
    val nameZh: String = "",
    val nameEn: String = "",
    val total: Int = 0,
    val entries: List<LeaderboardEntry> = emptyList(),
) {
    val displayName: String get() = nameZh.ifBlank { nameEn }
}

@Serializable
data class LeaderboardEntry(
    val rank: Int = 0,
    val name: String = "",
    val fullName: String = "",
    val owner: String = "",
    val avatar: String = "",
    val description: String = "",
    val stars: Long = 0,
    val forks: Long = 0,
    val language: String = "",
    val topics: List<String> = emptyList(),
    val url: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
)

@OptIn(ExperimentalResourceApi::class)
@Composable
fun LeaderboardRoot(
    onOpenRepository: (owner: String, repo: String) -> Unit,
    onSearchClick: () -> Unit,
) {
    KomiScaffold(
        topBar = {
            KomiTopBar(
                title = stringResource(Res.string.leaderboard_title),
                subtitle = stringResource(Res.string.leaderboard_subtitle),
                size = KomiTopBarSize.Masthead,
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            val colors = LocalPersonality.current.colors
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(colors.surfaceVariant)
                        .clickable(onClick = onSearchClick)
                        .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                KomiText(
                    text = "搜索开源项目",
                    role = KomiTextRole.Body,
                    color = colors.onSurfaceVariant,
                    fontSize = 14.sp,
                    maxLines = 1,
                )
            }
            LeaderboardContent(
                onOpenRepository = onOpenRepository,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun LeaderboardContent(
    onOpenRepository: (owner: String, repo: String) -> Unit,
    modifier: Modifier = Modifier,
    showHero: Boolean = true,
) {
    var data by remember { mutableStateOf<LeaderboardData?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedCategoryId by remember { mutableStateOf("all") }
    val scope = rememberCoroutineScope()

    suspend fun load() {
        error = null
        runCatching {
            Json { ignoreUnknownKeys = true }
                .decodeFromString<LeaderboardData>(
                    AppRes.readBytes("files/leaderboard.json").decodeToString(),
                )
        }.onSuccess { loaded ->
            data = loaded
            if (loaded.categories.none { it.id == selectedCategoryId }) {
                selectedCategoryId = loaded.categories.firstOrNull()?.id ?: "all"
            }
        }.onFailure { failure ->
            println("Leaderboard load failed: $failure")
            error = failure.message ?: "decode error"
        }
    }

    LaunchedEffect(Unit) { load() }

    val colors = LocalPersonality.current.colors
    val selectedCategory =
        data?.categories?.firstOrNull { it.id == selectedCategoryId }
            ?: data?.categories?.firstOrNull()

    Column(modifier = modifier.fillMaxSize()) {
        when {
            error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KomiText(stringResource(Res.string.leaderboard_error), role = KomiTextRole.Label)
                        Spacer(Modifier.height(Spacing.sm))
                        KomiText(
                            text = error.orEmpty(),
                            role = KomiTextRole.Mono,
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                        Spacer(Modifier.height(Spacing.md))
                        KomiText(
                            text = stringResource(Res.string.leaderboard_retry),
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.primaryContainer)
                                    .clickable { scope.launch { load() } }
                                    .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                        )
                    }
                }
            }

            data == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    KomiText(stringResource(Res.string.leaderboard_loading), role = KomiTextRole.Body)
                }
            }

            else -> {
                val loaded = data ?: return@Column
                if (showHero) {
                    HeroCard(
                        projectCount =
                            loaded.categories
                                .flatMap { it.entries }
                                .distinctBy { it.fullName }
                                .size,
                        updatedAt = loaded.updatedAt,
                        coverage = loaded.coverage,
                    )
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    items(loaded.categories, key = { it.id }) { category ->
                        KomiChip(
                            label = category.displayName,
                            kind = KomiChipKind.Filter,
                            selected = category.id == selectedCategory?.id,
                            onClick = { selectedCategoryId = category.id },
                        )
                    }
                }

                val entries = selectedCategory?.entries.orEmpty()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.xs, bottom = Spacing.xxl),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    itemsIndexed(entries, key = { _, entry -> entry.fullName }) { index, entry ->
                        LeaderboardRow(
                            entry = entry,
                            position = index + 1,
                            onClick = { onOpenRepository(entry.owner, entry.name) },
                        )
                    }

                    item {
                        KomiText(
                            text = stringResource(Res.string.leaderboard_note),
                            role = KomiTextRole.Mono,
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = Spacing.md, bottom = Spacing.lg),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(projectCount: Int, updatedAt: String, coverage: String) {
    val colors = LocalPersonality.current.colors

    KomiSurface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        contentPadding = PaddingValues(Spacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(colors.primary, colors.primaryContainer),
                            ),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(Modifier.width(Spacing.md))

            Column(modifier = Modifier.weight(1f)) {
                val countText = stringResource(Res.string.leaderboard_hero_count, projectCount)
                val updatedText =
                    if (updatedAt.isNotBlank()) {
                        stringResource(Res.string.leaderboard_hero_updated, updatedAt)
                    } else {
                        ""
                    }
                KomiText(
                    text = if (updatedText.isNotBlank()) "$countText · $updatedText" else countText,
                    role = KomiTextRole.Label,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(Spacing.xs))
                KomiText(
                    text = coverage.ifBlank { "GitHub public repositories ranked by stars" },
                    role = KomiTextRole.Body,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: LeaderboardEntry,
    position: Int,
    onClick: () -> Unit,
) {
    val colors = LocalPersonality.current.colors
    val rankColor =
        when (position) {
            1 -> Color(0xFFD4A017)
            2 -> Color(0xFF9AA6B2)
            3 -> Color(0xFFB87333)
            else -> colors.onSurfaceVariant
        }

    KomiSurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.md),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (position <= 3) rankColor.copy(alpha = 0.16f) else colors.surfaceVariant,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$position",
                    color = rankColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.width(Spacing.md))

            AsyncImage(
                model = entry.avatar,
                contentDescription = entry.fullName,
                modifier = Modifier.size(44.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
            )

            Spacer(Modifier.width(Spacing.md))

            Column(modifier = Modifier.weight(1f)) {
                KomiText(
                    text = entry.fullName,
                    role = KomiTextRole.Body,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    KomiText(
                        text = entry.description,
                        role = KomiTextRole.Body,
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(Res.string.leaderboard_stars),
                        tint = Color(0xFFD4A017),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatCount(entry.stars),
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Icon(
                        imageVector = Icons.Filled.CallSplit,
                        contentDescription = stringResource(Res.string.leaderboard_forks),
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatCount(entry.forks),
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                    entry.language.takeIf { it.isNotBlank() }?.let { language ->
                        Spacer(Modifier.width(Spacing.sm))
                        Text(
                            text = language,
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(Modifier.width(Spacing.xs))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun formatCount(value: Long): String {
    if (value < 1_000) return value.toString()
    val thousands = value / 1_000.0
    return if (thousands >= 1_000) {
        "${(thousands / 1_000).roundToInt()}M"
    } else {
        "${thousands.roundToInt()}k"
    }
}
