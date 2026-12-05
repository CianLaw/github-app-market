package zed.rainxch.details.presentation.utils

/**
 * The README of a GitHub repository is usually long and often starts with a logo or
 * badges. The detail screen only needs a small, representative subset of it:
 * a hero image, a few real screenshots and a short plain-text summary.
 */
fun extractReadmeImages(
    markdown: String?,
    owner: String,
    repo: String,
    branch: String,
    limit: Int = 8,
): List<String> {
    if (markdown.isNullOrBlank()) return emptyList()
    val result = linkedSetOf<String>()

    // Markdown images: ![alt](url "title")
    Regex("""!\[[^\]]*]\(\s*([^)\s]+)(?:\s+"[^"]*")?\s*\)""")
        .findAll(markdown)
        .forEach { match ->
            normalizeReadmeImageUrl(match.groupValues[1], owner, repo, branch)
                ?.let(result::add)
        }

    // HTML images, common in generated READMEs: <img src="..." />
    Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .findAll(markdown)
        .forEach { match ->
            normalizeReadmeImageUrl(match.groupValues[1], owner, repo, branch)
                ?.let(result::add)
        }

    return result
        .filterNot(::isClearlyDecorativeImage)
        .sortedByDescending(::imagePreferenceScore)
        .take(limit)
}

fun buildReadmeSummary(markdown: String?, fallback: String?, maxChars: Int = 320): String? {
    val fallbackText = fallback?.trim().orEmpty()
    if (fallbackText.isNotBlank()) return fallbackText.take(maxChars)

    val plain = markdown?.let(::markdownToPlainText)?.trim().orEmpty()
    return plain.take(maxChars).takeIf { it.isNotBlank() }
}

fun buildReleaseNotesSummary(markdown: String?, maxChars: Int = 260): String? {
    val plain = markdown?.let(::markdownToPlainText)?.trim().orEmpty()
    return plain.take(maxChars).takeIf { it.isNotBlank() }
}

private fun markdownToPlainText(markdown: String): String {
    var text = markdown

    // Remove HTML comments and fenced code blocks entirely.
    text = text.replace(Regex("""<!--[\s\S]*?-->"""), " ")
    text = text.replace(Regex("""```[\s\S]*?```"""), " ")

    // Images and linked images should not leak URLs into the summary.
    text = text.replace(Regex("""!\[([^\]]*)]\([^)]*\)"""), " ")
    text = text.replace(Regex("""\[([^\]]*)]\([^)]*\)"""), "$1")

    // Headings, blockquotes and list markers.
    text = text.replace(Regex("""^\s{0,3}#{1,6}\s*""", RegexOption.MULTILINE), "")
    text = text.replace(Regex("""^\s{0,3}>\s*""", RegexOption.MULTILINE), "")
    text = text.replace(Regex("""^\s{0,3}[-*+]\s+""", RegexOption.MULTILINE), "")
    text = text.replace(Regex("""^\s{0,3}\d+\.\s+""", RegexOption.MULTILINE), "")

    // Decorative badge lines are useless in a summary.
    text = text
        .lineSequence()
        .filterNot { line ->
            val trimmed = line.trim()
            trimmed.startsWith("[![") ||
                trimmed.startsWith("![") ||
                trimmed.startsWith("<p") ||
                trimmed.startsWith("</p") ||
                trimmed.startsWith("<div") ||
                trimmed.startsWith("</div") ||
                trimmed.startsWith("---") ||
                trimmed.startsWith("===")
        }
        .joinToString("\n")

    text = text
        .replace(Regex("""[*_~`|]"""), "")
        .replace(Regex("""<[^>]+>"""), " ")
        .replace(Regex("""[ \t]+"""), " ")
        .replace(Regex("""\n{2,}"""), "\n")

    return text.lines().joinToString(" ").trim()
}

private fun normalizeReadmeImageUrl(
    raw: String,
    owner: String,
    repo: String,
    branch: String,
): String? {
    var url = raw.trim().trim('<', '>')
    if (url.isBlank()) return null

    // GitHub camo / user-attachments are real and usable, but README-relative links are not.
    if (url.startsWith("//")) url = "https:$url"

    val base = "https://raw.githubusercontent.com/$owner/$repo/$branch/"
    return when {
        url.startsWith("http://") || url.startsWith("https://") -> url
        url.startsWith("data:") -> null
        url.startsWith("www.") -> "https://$url"
        url.startsWith("/") -> "https://raw.githubusercontent.com$url"
        url.startsWith("./") -> base + url.removePrefix("./")
        url.startsWith("../") -> null
        else -> base + url
    }
}

private fun imagePreferenceScore(url: String): Int {
    val value = url.substringBefore('?').lowercase()
    var score = 0
    if (LIST_OF_SCREENSHOT_WORDS.any(value::contains)) score += 2
    if (LIST_OF_DESKTOP_WORDS.any(value::contains)) score += 2
    if (LIST_OF_MOBILE_WORDS.any(value::contains)) score -= 3
    return score
}

private val LIST_OF_SCREENSHOT_WORDS = listOf("screenshot", "preview", "demo", "feature", "hero", "banner", "cover")
private val LIST_OF_DESKTOP_WORDS = listOf("desktop", "pc", "macos", "windows", "linux", "tablet")
private val LIST_OF_MOBILE_WORDS = listOf("iphone", "phone", "mobile", "android", "ios", "ipad")

private fun isClearlyDecorativeImage(url: String): Boolean {
    val value = url.lowercase()
    return value.contains("badge") ||
        value.contains("shields.io") ||
        value.contains("travis-ci") ||
        value.contains("github-actions") ||
        value.contains("codecov") ||
        value.contains("coveralls") ||
        value.contains("discord") ||
        value.contains("contrib.rocks") ||
        value.contains("contributors") ||
        value.contains("sponsors") ||
        value.contains("logo") ||
        value.contains("icon") ||
        value.endsWith(".svg") ||
        value.endsWith(".gif")
}
