package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_check
import by.overpas.mauth.core.design.ic_chevron_down
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun <T> FlatbirdSelect(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: String,
    optionText: @Composable (T) -> String,
    fieldTag: String,
    optionTag: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.medium
    var isExpanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.space1),
    ) {
        FlatbirdFieldLabel(text = label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.controlLarge)
                .clip(shape)
                .background(colors.surfaceRaised)
                .border(Dimens.hairline, if (isExpanded) colors.ink else colors.line, shape)
                .clickable(role = Role.DropdownList) { isExpanded = true }
                .padding(start = Dimens.space4, end = Dimens.space2)
                .testTag(fieldTag),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlatbirdText(text = optionText(selected))
            FlatbirdIcon(icon = Res.drawable.ic_chevron_down)
        }
        FlatbirdMenu(
            isExpanded = isExpanded,
            onDismissRequest = { isExpanded = false },
            modifier = Modifier.fillMaxWidth(),
            isAnchorWidth = true,
        ) {
            options.forEach { option ->
                SelectOption(
                    text = optionText(option),
                    isSelected = option == selected,
                    onClick = {
                        isExpanded = false
                        onSelect(option)
                    },
                    modifier = Modifier.testTag(optionTag(option)),
                )
            }
        }
    }
}

@Composable
private fun SelectOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.controlLarge)
            .background(if (isSelected) colors.emberSoft else colors.surfaceRaised)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.space4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdText(text = text, tone = if (isSelected) FlatbirdTone.Ember else FlatbirdTone.Default)
        if (isSelected) {
            FlatbirdIcon(icon = Res.drawable.ic_check, tone = FlatbirdTone.Ember)
        }
    }
}
