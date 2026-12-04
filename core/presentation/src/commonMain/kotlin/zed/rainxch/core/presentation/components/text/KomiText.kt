package zed.rainxch.core.presentation.components.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import zed.rainxch.core.domain.isDesktop
import zed.rainxch.core.presentation.locals.LocalPersonality
import zed.rainxch.core.presentation.personality.classicPersonality
import zed.rainxch.core.presentation.personality.manga.MangaAccent
import zed.rainxch.core.presentation.personality.manga.MangaPaper
import zed.rainxch.core.presentation.personality.utils.PersonalityPreview

private val KomiTextRole.isHeading: Boolean
    get() =
        this == KomiTextRole.Display ||
            this == KomiTextRole.Title ||
            this == KomiTextRole.Stamp ||
            this == KomiTextRole.Label

@Composable
fun KomiText(
    text: String,
    modifier: Modifier = Modifier,
    role: KomiTextRole = KomiTextRole.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
    uppercase: Boolean? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val personality = LocalPersonality.current
    val style = komiTextStyle(personality.type, role, fontSize, fontWeight, letterSpacing, lineHeight)
    val resolvedUppercase = uppercase ?: (role.isHeading && personality.type.uppercaseHeadings)
    Text(
        text = if (resolvedUppercase) text.uppercase() else text,
        modifier = modifier,
        color = if (color != Color.Unspecified) color else personality.colors.onSurface,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        onTextLayout = onTextLayout ?: {},
        style = style,
    )
}

@Composable
fun KomiText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    role: KomiTextRole = KomiTextRole.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val personality = LocalPersonality.current
    val style = komiTextStyle(personality.type, role, fontSize, fontWeight, letterSpacing, lineHeight)
    Text(
        text = text,
        modifier = modifier,
        color = if (color != Color.Unspecified) color else personality.colors.onSurface,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        onTextLayout = onTextLayout ?: {},
        style = style,
    )
}

// Desktop uses one fixed type scale so similar pieces of UI never render at
// wildly different sizes. Mobile keeps the denser per-screen sizes.
private val desktopTypeScaleSp = floatArrayOf(12f, 13f, 14f, 16f, 20f, 24f, 30f)

private fun nearestDesktopTypeSize(sizeSp: Float): Float =
    desktopTypeScaleSp.minByOrNull { abs(it - sizeSp) } ?: sizeSp

private fun komiTextStyle(
    type: zed.rainxch.core.presentation.personality.model.PersonalityType,
    role: KomiTextRole,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    letterSpacing: TextUnit,
    lineHeight: TextUnit,
): TextStyle {
    var style: TextStyle =
        when (role) {
            KomiTextRole.Display -> type.display
            KomiTextRole.Title -> type.title
            KomiTextRole.Stamp -> type.stamp
            KomiTextRole.Body -> type.body
            KomiTextRole.Label -> type.label
            KomiTextRole.Mono -> type.mono
        }
    if (fontSize.isSpecified) style = style.copy(fontSize = fontSize)
    if (fontWeight != null) style = style.copy(fontWeight = fontWeight)
    if (letterSpacing.isSpecified) style = style.copy(letterSpacing = letterSpacing)
    if (lineHeight.isSpecified) style = style.copy(lineHeight = lineHeight)
    if (isDesktop()) {
        val snapped = nearestDesktopTypeSize(style.fontSize.value)
        val lineHeightRatio =
            when (role) {
                KomiTextRole.Display -> 1.25f
                KomiTextRole.Title -> 1.3f
                KomiTextRole.Body -> 1.5f
                else -> 1.35f
            }
        style =
            style.copy(
                fontSize = snapped.sp,
                lineHeight = (snapped * lineHeightRatio).sp,
            )
    }
    return style
}

@Preview
@Composable
private fun KomiTextRolesPreview() {
    PersonalityPreview {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KomiText("Discover", role = KomiTextRole.Display)
            KomiText("Trending Now", role = KomiTextRole.Title)
            KomiText("No. 01", role = KomiTextRole.Stamp)
            KomiText(
                "Get up and running with large language models locally, in a single command.",
                role = KomiTextRole.Body,
            )
            KomiText("New Release", role = KomiTextRole.Label, color = LocalPersonality.current.colors.primary)
            KomiText("v0.5.4 · 174M", role = KomiTextRole.Mono)
        }
    }
}

@Preview
@Composable
private fun KomiTextNightPreview() {
    PersonalityPreview(paper = MangaPaper.NIGHT, accent = MangaAccent.SUN) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KomiText("Discover", role = KomiTextRole.Display)
            KomiText("Trending Now", role = KomiTextRole.Title)
            KomiText("Get up and running with large language models locally.", role = KomiTextRole.Body)
            KomiText("v0.5.4", role = KomiTextRole.Mono)
        }
    }
}

@Preview
@Composable
private fun KomiTextNordPreview() {
    PersonalityPreview(paper = MangaPaper.NORD, accent = MangaAccent.FROST) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KomiText("Discover", role = KomiTextRole.Display)
            KomiText("Trending Now", role = KomiTextRole.Title)
            KomiText("Get up and running with large language models locally.", role = KomiTextRole.Body)
        }
    }
}

@Preview
@Composable
private fun KomiTextEllipsisPreview() {
    PersonalityPreview {
        KomiText(
            "OllamaSuperLongRepositoryNameThatOverflowsTheLine",
            role = KomiTextRole.Title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun KomiTextClassicPreview() {
    PersonalityPreview(classicPersonality()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KomiText("Discover", role = KomiTextRole.Display)
            KomiText("Trending Now", role = KomiTextRole.Title)
            KomiText(
                "Get up and running with large language models locally, in a single command.",
                role = KomiTextRole.Body,
            )
            KomiText("v0.5.4 · 174M", role = KomiTextRole.Mono)
        }
    }
}

@Preview
@Composable
private fun KomiTextClassicDarkPreview() {
    PersonalityPreview(classicPersonality(dark = true)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KomiText("Discover", role = KomiTextRole.Display)
            KomiText("Trending Now", role = KomiTextRole.Title)
            KomiText("Get up and running with large language models locally.", role = KomiTextRole.Body)
        }
    }
}
