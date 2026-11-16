package by.overpas.mauth.core.design.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun CollapsingTitleScaffold(
    title: String,
    scrollState: ScrollState,
    barTag: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    titleAction: (@Composable (isCollapsed: Boolean) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    var titleHeight by remember { mutableIntStateOf(Int.MAX_VALUE) }
    val isCollapsed by remember { derivedStateOf { scrollState.value >= titleHeight } }
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = Dimens.space4),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size -> titleHeight = size.height }
                    .padding(top = Dimens.space6, bottom = Dimens.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlatbirdText(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = FlatbirdTheme.typography.title1,
                )
                titleAction?.invoke(isCollapsed)
            }
            content()
        }
        AnimatedVisibility(
            visible = isCollapsed,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = if (motion.isReduced) {
                EnterTransition.None
            } else {
                fadeIn(tween(motion.durationBase, easing = motion.easeStandard))
            },
            exit = if (motion.isReduced) {
                ExitTransition.None
            } else {
                fadeOut(tween(motion.durationQuick, easing = motion.easeExit))
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.touch)
                    .background(colors.surface)
                    .drawBehind {
                        drawLine(
                            color = colors.line,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = Dimens.hairline.toPx(),
                        )
                    }
                    .testTag(barTag),
            ) {
                FlatbirdText(
                    text = title,
                    modifier = Modifier.align(Alignment.Center),
                    style = FlatbirdTheme.typography.title3,
                )
                if (action != null) {
                    Box(
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = Dimens.space2),
                    ) {
                        action()
                    }
                }
            }
        }
    }
}
