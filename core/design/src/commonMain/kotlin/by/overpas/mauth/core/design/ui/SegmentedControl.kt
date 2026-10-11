package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: String,
    optionText: @Composable (T) -> String,
    optionTag: (T) -> String,
    modifier: Modifier = Modifier,
    hint: String? = null,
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
                .selectableGroup(),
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
    val shape = FlatbirdTheme.shapes.small
    Box(
        modifier = modifier
            .weight(1f)
            .height(Dimens.touch)
            .clip(shape)
            .background(if (isSelected) colors.surfaceRaised else Color.Transparent)
            .border(Dimens.hairline, if (isSelected) colors.lineStrong else Color.Transparent, shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdText(
            text = text,
            style = FlatbirdTheme.typography.button,
            tone = if (isSelected) FlatbirdTone.Ember else FlatbirdTone.Secondary,
        )
    }
}
