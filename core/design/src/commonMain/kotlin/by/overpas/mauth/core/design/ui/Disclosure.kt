package by.overpas.mauth.core.design.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_chevron_down
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private const val HALF_TURN = 180f

@Composable
fun Disclosure(
    title: String,
    summary: String,
    isOpen: Boolean,
    onToggle: () -> Unit,
    headerTag: String,
    expandedDescription: String,
    collapsedDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    val chevronRotation by animateFloatAsState(
        targetValue = if (isOpen) HALF_TURN else 0f,
        animationSpec = tween(
            if (motion.isReduced) 0 else motion.durationBase,
            easing = motion.easeStandard,
        ),
        label = "chevronRotation",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeWidth = Dimens.hairline.toPx()
                drawLine(
                    color = colors.line,
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = strokeWidth,
                )
                drawLine(
                    color = colors.line,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokeWidth,
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.listRow)
                .focusRing(color = colors.focus, shape = FlatbirdTheme.shapes.medium)
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics {
                    stateDescription = if (isOpen) expandedDescription else collapsedDescription
                    if (isOpen) {
                        collapse {
                            onToggle()
                            true
                        }
                    } else {
                        expand {
                            onToggle()
                            true
                        }
                    }
                }
                .padding(vertical = Dimens.space3)
                .testTag(headerTag),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlatbirdText(text = title, style = FlatbirdTheme.typography.bodyStrong)
                FlatbirdText(
                    text = summary,
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                )
            }
            FlatbirdIcon(
                icon = Res.drawable.ic_chevron_down,
                modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
            )
        }
        if (isOpen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.space2, bottom = Dimens.space6),
                verticalArrangement = Arrangement.spacedBy(Dimens.space5),
                content = content,
            )
        }
    }
}
