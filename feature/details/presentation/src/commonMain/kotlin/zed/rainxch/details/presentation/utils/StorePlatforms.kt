package zed.rainxch.details.presentation.utils

import zed.rainxch.core.domain.model.account.github.GithubRelease
import zed.rainxch.core.domain.model.account.github.GithubRepoSummary
import zed.rainxch.core.domain.model.repository.DiscoveryPlatform

/**
 * Repository platform metadata from the backend is not available for every project
 * (and it has no iOS flag at all), so combine it with release asset names and topics.
 */
fun resolveDetailPlatforms(
    repository: GithubRepoSummary?,
    releases: List<GithubRelease>,
): List<DiscoveryPlatform> {
    if (repository == null) return emptyList()
    val result = linkedSetOf<DiscoveryPlatform>()
    result += repository.availablePlatforms

    val assetNames = releases
        .flatMap { release -> release.assets.map { it.name.lowercase() } }

    val meaningfulText = buildList {
        add(repository.name.lowercase())
        add(repository.description?.lowercase().orEmpty())
        repository.topics?.forEach { add(it.lowercase()) }
    }.joinToString(" ")

    assetNames.forEach { name ->
        when {
            name.endsWith(".apk") ||
                name.endsWith(".aab") ||
                name.contains("android") -> result += DiscoveryPlatform.Android
            name.endsWith(".exe") ||
                name.endsWith(".msi") ||
                name.contains("windows") ||
                name.contains("win64") ||
                name.contains("win32") -> result += DiscoveryPlatform.Windows
            name.endsWith(".dmg") ||
                name.endsWith(".pkg") ||
                name.contains("macos") ||
                name.contains("osx") ||
                name.contains("darwin") -> result += DiscoveryPlatform.Macos
            name.endsWith(".deb") ||
                name.endsWith(".rpm") ||
                name.endsWith(".appimage") ||
                name.contains("linux") -> result += DiscoveryPlatform.Linux
            name.endsWith(".ipa") ||
                name.contains("ios") ||
                name.contains("iphone") ||
                name.contains("ipad") -> result += DiscoveryPlatform.Ios
        }
    }

    val words = meaningfulText.split(Regex("[^a-z0-9]+")).toSet()
    if (
        "ios" in words ||
        "iphone" in words ||
        "ipad" in words ||
        "swiftui" in words
    ) {
        result += DiscoveryPlatform.Ios
    }

    if ("windows" in words) result += DiscoveryPlatform.Windows
    if ("android" in words) result += DiscoveryPlatform.Android
    if ("macos" in words || "mac os" in meaningfulText) result += DiscoveryPlatform.Macos
    if ("linux" in words) result += DiscoveryPlatform.Linux

    return DiscoveryPlatform.entries
        .filter { it != DiscoveryPlatform.All && it in result }
}
