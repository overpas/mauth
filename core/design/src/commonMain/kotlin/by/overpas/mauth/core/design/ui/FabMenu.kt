package by.overpas.mauth.core.design.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.ic_plus
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private const val ITEM_STAGGER_MILLIS = 24
private const val ITEM_INITIAL_SCALE = 0.96f

@Composable
fun FabMenu(
    label: String,
    closeLabel: String,
    isOpen: Boolean,
    isExtended: Boolean,
    items: List<FabMenuItem>,
    onOpenChange: (Boolean) -> Unit,
    buttonTag: String,
    scrimTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(tween(motion.durationBase, easing = motion.easeStandard)),
            exit = fadeOut(tween(motion.durationQuick, easing = motion.easeExit)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onOpenChange(false) },
                    )
                    .testTag(scrimTag),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .padding(
                    end = FloatingActionButtonDefaults.endSpacing,
                    bottom = FloatingActionButtonDefaults.bottomSpacing,
                ),
            horizontalAlignment = Alignment.End,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                horizontalAlignment = Alignment.End,
            ) {
                items.forEachIndexed { index, item ->
                    FabMenuEntry(
                        item = item,
                        isOpen = isOpen,
                        delayMillis = (items.lastIndex - index) * ITEM_STAGGER_MILLIS,
                    )
                }
            }
            Spacer(modifier = Modifier.height(Dimens.space4))
            FloatingActionButton(
                label = if (isOpen) closeLabel else label,
                icon = if (isOpen) Res.drawable.ic_close else Res.drawable.ic_plus,
                isExtended = isExtended && !isOpen,
                onClick = { onOpenChange(!isOpen) },
                modifier = Modifier.testTag(buttonTag),
            )
        }
    }
}

@Composable
private fun FabMenuEntry(
    item: FabMenuItem,
    isOpen: Boolean,
    delayMillis: Int,
) {
    val colors = FlatbirdTheme.colors
    val motion = FlatbirdTheme.motion
    val shape = FlatbirdTheme.shapes.full
    val riseOffset = with(LocalDensity.current) { Dimens.menuItemRise.roundToPx() }
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(
            tween(
                durationMillis = motion.durationBase,
                delayMillis = delayMillis,
                easing = motion.easeStandard,
            ),
        ) +
            if (motion.isReduced) {
                EnterTransition.None
            } else {
                slideInVertically(
                    tween(
                        durationMillis = motion.durationBase,
                        delayMillis = delayMillis,
                        easing = motion.easeStandard,
                    ),
                ) { riseOffset } +
                    scaleIn(
                        tween(
                            durationMillis = motion.durationBase,
                            delayMillis = delayMillis,
                            easing = motion.easeStandard,
                        ),
                        ITEM_INITIAL_SCALE,
                    )
            },
        exit = fadeOut(tween(motion.durationQuick, easing = motion.easeExit)),
    ) {
        Row(
            modifier = Modifier
                .shadow(Dimens.shadowFloat, shape)
                .background(colors.surfaceRaised, shape)
                .border(BorderStroke(Dimens.hairline, colors.lineStrong), shape)
                .height(Dimens.controlLarge)
                .clickable(role = Role.Button, onClick = item.onSelect)
                .padding(horizontal = Dimens.space5)
                .testTag(item.tag),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlatbirdText(
                text = item.label,
                style = FlatbirdTheme.typography.bodyStrong,
                maxLines = 1,
            )
            FlatbirdIcon(icon = item.icon, tone = FlatbirdTone.Secondary)
        }
    }
}
