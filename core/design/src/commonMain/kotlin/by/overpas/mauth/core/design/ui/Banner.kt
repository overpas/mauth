package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_info
import by.overpas.mauth.core.design.ic_warning
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun Banner(
    title: String,
    message: String,
    tone: BannerTone,
    toneDescription: String,
    textTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val ground = when (tone) {
        BannerTone.Info -> colors.infoSoft
        BannerTone.Warning -> colors.warningSoft
    }
    val iconTone = when (tone) {
        BannerTone.Info -> FlatbirdTone.Info
        BannerTone.Warning -> FlatbirdTone.Warning
    }
    val icon = when (tone) {
        BannerTone.Info -> Res.drawable.ic_info
        BannerTone.Warning -> Res.drawable.ic_warning
    }
    val ruleColor = colors.line
    val ruleWidth = Dimens.hairline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ground)
            .drawBehind {
                drawLine(
                    color = ruleColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = ruleWidth.toPx(),
                )
            }
            .padding(horizontal = Dimens.space4, vertical = Dimens.space3)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(
            icon = icon,
            modifier = Modifier.padding(top = Dimens.spaceHalf),
            tone = iconTone,
            contentDescription = toneDescription,
        )
        BasicText(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(title) }
                append(" ")
                append(message)
            },
            modifier = Modifier.testTag(textTag),
            style = FlatbirdTheme.typography.bodySmall.merge(color = FlatbirdTone.Default.color()),
        )
    }
}
