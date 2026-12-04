package zed.rainxch.githubstore.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import zed.rainxch.githubstore.core.presentation.res.*

/**
 * Three-tab mobile navigation:
 *  - 首页   -> ExploreScreen    (personalised release feed + top search)
 *  - GitHub -> LeaderboardScreen (open-source project rankings + top search)
 *  - 我的   -> ProfileScreen     (account, downloads, favourites and settings shortcuts)
 * Search is embedded at the top of the Home and GitHub pages; it is not a tab.
 */
object BottomNavigationUtils {
    val DefaultEnabledTabs: Set<String> = setOf("home", "github", "profile")

    fun items(): List<BottomNavigationItem> =
        listOf(
            BottomNavigationItem(
                key = "home",
                titleRes = Res.string.bottom_nav_home_title,
                iconOutlined = Icons.Outlined.Home,
                iconFilled = Icons.Filled.Home,
                screen = GithubStoreGraph.ExploreScreen,
            ),
            BottomNavigationItem(
                key = "github",
                titleRes = Res.string.bottom_nav_github_title,
                iconOutlined = Icons.Outlined.Code,
                iconFilled = Icons.Filled.Code,
                screen = GithubStoreGraph.LeaderboardScreen,
            ),
            BottomNavigationItem(
                key = "profile",
                titleRes = Res.string.bottom_nav_profile_title,
                iconOutlined = Icons.Outlined.Person,
                iconFilled = Icons.Filled.Person,
                screen = GithubStoreGraph.ProfileGraph.ProfileScreen,
            ),
        )

    fun allowedScreens(enabledTabs: Set<String> = DefaultEnabledTabs): List<BottomNavigationItem> {
        val normalized = enabledTabs.intersect(DefaultEnabledTabs)
        if (normalized.isEmpty()) return items()
        val filtered = items().filter { it.key in normalized }
        return filtered.ifEmpty { items() }
    }
}
