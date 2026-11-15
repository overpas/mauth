package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

private const val DIMMED_ALPHA = 0.6f

@Composable
fun ChoiceRow(
    icon: DrawableResource,
    title: String,
    description: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Dimens.space20 - Dimens.space2)
            .alpha(if (onClick == null) DIMMED_ALPHA else 1f)
            .then(
                if (onClick == null) {
                    Modifier.semantics(mergeDescendants = true) {}
                } else {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                },
            )
            .padding(
                start = Dimens.space4,
                end = Dimens.space3,
                top = Dimens.space3,
                bottom = Dimens.space3,
            ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAvatar(icon = icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf),
        ) {
            FlatbirdText(text = title, style = FlatbirdTheme.typography.bodyStrong)
            if (description != null) {
                FlatbirdText(
                    text = description,
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                )
            }
        }
        trailing()
    }
}
