package by.overpas.mauth.core.design.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_check
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

internal const val TOAST_PROGRESS_TAG = "flatbird-toast-progress"

private val EnterOffset = 8.dp
private val ExitOffset = 4.dp

private data class ShownToast(
    val text: String,
    val icon: FlatbirdToastIcon,
    val testTag: String?,
)

@Composable
fun FlatbirdToast(
    text: String?,
    modifier: Modifier = Modifier,
    icon: FlatbirdToastIcon = FlatbirdToastIcon.Check,
    testTag: String? = null,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    val density = LocalDensity.current
    val shown by produceState(
        initialValue = ShownToast(text = text.orEmpty(), icon = icon, testTag = testTag),
        key1 = text,
        key2 = icon,
        key3 = testTag,
    ) {
        if (text != null) {
            value = ShownToast(text = text, icon = icon, testTag = testTag)
        }
    }
    val enterOffset = with(density) { EnterOffset.roundToPx() }
    val exitOffset = with(density) { ExitOffset.roundToPx() }
    AnimatedVisibility(
        visible = text != null,
        modifier = modifier
            .let { base -> shown.testTag?.let { tag -> base.testTag(tag) } ?: base }
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        enter = fadeIn(tween(motion.durationBase, easing = motion.easeStandard)) +
            if (motion.isReduced) {
                EnterTransition.None
            } else {
                slideInVertically(
                    tween(motion.durationBase, easing = motion.easeStandard),
                ) { -enterOffset }
            },
        exit = fadeOut(tween(motion.durationQuick, easing = motion.easeExit)) +
            if (motion.isReduced) {
                ExitTransition.None
            } else {
                slideOutVertically(
                    tween(motion.durationQuick, easing = motion.easeExit),
                ) { -exitOffset }
            },
    ) {
        Row(
            modifier = Modifier
                .shadow(Dimens.shadowFloat, FlatbirdTheme.shapes.full)
                .background(colors.surfaceRaised, FlatbirdTheme.shapes.full)
                .border(BorderStroke(Dimens.hairline, colors.lineStrong), FlatbirdTheme.shapes.full)
                .heightIn(min = Dimens.touch)
                .wrapContentWidth()
                .padding(horizontal = Dimens.space5),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (shown.icon) {
                FlatbirdToastIcon.Check -> FlatbirdIcon(
                    icon = Res.drawable.ic_check,
                    tone = FlatbirdTone.Default,
                )

                FlatbirdToastIcon.Progress -> FlatbirdSpinner(
                    modifier = Modifier.testTag(TOAST_PROGRESS_TAG),
                )
            }
            FlatbirdText(text = shown.text, style = FlatbirdTheme.typography.button)
        }
    }
}
