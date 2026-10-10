package by.overpas.mauth.core.design.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun FloatingActionButton(
    label: String,
    icon: DrawableResource,
    isExtended: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.full
    val motion = FlatbirdTheme.motion
    val duration = if (motion.isReduced) 0 else motion.durationBase
    val startPadding by animateDpAsState(
        targetValue = if (isExtended) Dimens.space5 else Dimens.space4,
        animationSpec = tween(duration, easing = motion.easeStandard),
    )
    val endPadding by animateDpAsState(
        targetValue = if (isExtended) Dimens.space6 else Dimens.space4,
        animationSpec = tween(duration, easing = motion.easeStandard),
    )
    val iconSize by animateDpAsState(
        targetValue = if (isExtended) Dimens.icon else Dimens.iconStandalone,
        animationSpec = tween(duration, easing = motion.easeStandard),
    )
    Row(
        modifier = modifier
            .shadow(Dimens.shadowFloat, shape)
            .background(colors.ink)
            .height(Dimens.fab)
            .widthIn(min = Dimens.fab)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .padding(start = startPadding, end = endPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIcon(icon = icon, tone = FlatbirdTone.Inverse, size = iconSize)
        AnimatedVisibility(
            visible = isExtended,
            enter = fadeIn(tween(motion.durationBase, easing = motion.easeStandard)) +
                if (motion.isReduced) {
                    EnterTransition.None
                } else {
                    expandHorizontally(tween(motion.durationBase, easing = motion.easeStandard))
                },
            exit = fadeOut(tween(motion.durationQuick, easing = motion.easeExit)) +
                if (motion.isReduced) {
                    ExitTransition.None
                } else {
                    shrinkHorizontally(tween(motion.durationBase, easing = motion.easeStandard))
                },
        ) {
            FlatbirdText(
                text = label,
                modifier = Modifier.padding(start = Dimens.space2),
                style = FlatbirdTheme.typography.button,
                tone = FlatbirdTone.Inverse,
                maxLines = 1,
            )
        }
    }
}
