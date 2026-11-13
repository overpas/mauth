package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

private const val DASH_LENGTH = 4f
private const val CORNER_RADIUS = 12f
private val DescriptionMaxWidth = 280.dp
private val IconSize = Dimens.space8

@Composable
fun EmptyState(
    title: String,
    description: String,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    titleMaxLines: Int = Int.MAX_VALUE,
    content: (@Composable () -> Unit)? = null,
) {
    val frameColor = FlatbirdTheme.colors.lineStrong
    Column(
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    color = frameColor,
                    cornerRadius = CornerRadius(CORNER_RADIUS.dp.toPx()),
                    style = Stroke(
                        width = Dimens.hairline.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(DASH_LENGTH.dp.toPx(), DASH_LENGTH.dp.toPx()),
                        ),
                    ),
                )
            }
            .padding(horizontal = Dimens.space6, vertical = Dimens.space10),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.space2, Alignment.CenterVertically),
    ) {
        FlatbirdIcon(icon = icon, size = IconSize)
        FlatbirdText(
            text = title,
            style = FlatbirdTheme.typography.title3,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            maxLines = titleMaxLines,
        )
        FlatbirdText(
            text = description,
            modifier = Modifier.widthIn(max = DescriptionMaxWidth),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
            textAlign = TextAlign.Center,
        )
        if (content != null) {
            Box(
                modifier = Modifier.padding(top = Dimens.space3).widthIn(max = DescriptionMaxWidth),
            ) {
                content()
            }
        }
    }
}
