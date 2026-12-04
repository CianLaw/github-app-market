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
    fun items(): List<BottomNavigationItem> =
        listOf(
            BottomNavigationItem(
                titleRes = Res.string.bottom_nav_home_title,
                iconOutlined = Icons.Outlined.Home,
                iconFilled = Icons.Filled.Home,
                screen = GithubStoreGraph.ExploreScreen,
            ),
            BottomNavigationItem(
                titleRes = Res.string.bottom_nav_github_title,
                iconOutlined = Icons.Outlined.Code,
                iconFilled = Icons.Filled.Code,
                screen = GithubStoreGraph.LeaderboardScreen,
            ),
            BottomNavigationItem(
                titleRes = Res.string.bottom_nav_profile_title,
                iconOutlined = Icons.Outlined.Person,
                iconFilled = Icons.Filled.Person,
                screen = GithubStoreGraph.ProfileGraph.ProfileScreen,
            ),
        )

    fun allowedScreens(): List<BottomNavigationItem> = items()
}
