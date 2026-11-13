package by.overpas.mauth.core.design.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_error
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun Callout(
    isVisible: Boolean,
    title: String,
    body: String,
    toneDescription: String,
    titleTag: String,
    bodyTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    val shape = FlatbirdTheme.shapes.medium
    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = fadeIn(tween(motion.durationBase, easing = motion.easeStandard)) +
            if (motion.isReduced) {
                EnterTransition.None
            } else {
                expandVertically(tween(motion.durationBase, easing = motion.easeStandard))
            },
        exit = fadeOut(tween(motion.durationBase, easing = motion.easeExit)) +
            if (motion.isReduced) {
                ExitTransition.None
            } else {
                shrinkVertically(tween(motion.durationBase, easing = motion.easeExit))
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.errorSoft)
                .border(width = Dimens.hairline, color = colors.line, shape = shape)
                .padding(horizontal = Dimens.space5, vertical = Dimens.space4)
                .semantics { liveRegion = LiveRegionMode.Assertive },
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
            verticalAlignment = Alignment.Top,
        ) {
            FlatbirdIcon(
                icon = Res.drawable.ic_error,
                modifier = Modifier.padding(top = Dimens.spaceHalf),
                tone = FlatbirdTone.Error,
                contentDescription = toneDescription,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.space1)) {
                FlatbirdText(
                    text = title,
                    modifier = Modifier.testTag(titleTag),
                    style = FlatbirdTheme.typography.title3,
                )
                FlatbirdText(text = body, modifier = Modifier.testTag(bodyTag))
            }
        }
    }
}
