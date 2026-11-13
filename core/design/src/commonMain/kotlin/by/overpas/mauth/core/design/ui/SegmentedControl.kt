package by.overpas.mauth.core.design.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: String,
    optionTag: (T) -> String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    optionText: @Composable (T) -> String,
) {
    val colors = FlatbirdTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.space1),
    ) {
        FlatbirdFieldLabel(text = label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FlatbirdTheme.shapes.medium)
                .background(colors.surfaceSunken)
                .padding(Dimens.space1)
                .selectableGroup()
                .semantics { contentDescription = label },
            horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
        ) {
            options.forEach { option ->
                Segment(
                    text = optionText(option),
                    isSelected = option == selected,
                    onClick = { onSelect(option) },
                    modifier = Modifier.testTag(optionTag(option)),
                )
            }
        }
        if (hint != null) {
            FlatbirdFieldHint(text = hint)
        }
    }
}

@Composable
private fun RowScope.Segment(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    val shape = FlatbirdTheme.shapes.small
    val transition = updateTransition(targetState = isSelected, label = "segment")
    val colorSpec = tween<Color>(motion.durationQuick, easing = motion.easeStandard)
    val fillColor by transition.animateColor(
        transitionSpec = { colorSpec },
        label = "fill",
    ) { selected ->
        if (selected) colors.surfaceRaised else colors.surfaceRaised.copy(alpha = 0f)
    }
    val edgeColor by transition.animateColor(
        transitionSpec = { colorSpec },
        label = "edge",
    ) { selected ->
        if (selected) colors.lineStrong else colors.lineStrong.copy(alpha = 0f)
    }
    val textColor by transition.animateColor(
        transitionSpec = { colorSpec },
        label = "text",
    ) { selected ->
        if (selected) colors.ember else colors.inkSecondary
    }
    Box(
        modifier = modifier
            .weight(1f)
            .height(Dimens.touch)
            .focusRing(color = colors.focus, shape = shape)
            .clip(shape)
            .drawBehind {
                val outline = shape.createOutline(
                    size = size,
                    layoutDirection = layoutDirection,
                    density = this,
                )
                drawOutline(outline = outline, color = fillColor)
                drawOutline(
                    outline = outline,
                    color = edgeColor,
                    style = Stroke(width = Dimens.hairline.toPx() * 2),
                )
            }
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = FlatbirdTheme.typography.button,
            color = { textColor },
        )
    }
}
