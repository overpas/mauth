package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    placeholder: String,
    clearDescription: String,
    fieldTag: String,
    clearTag: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.medium
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.controlMedium)
            .clip(shape)
            .background(colors.surfaceRaised)
            .border(
                width = Dimens.hairline,
                color = if (isFocused) colors.ink else colors.line,
                shape = shape,
            )
            .padding(start = Dimens.space3, end = Dimens.space1),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIcon(icon = Res.drawable.ic_search)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused }
                .testTag(fieldTag),
            textStyle = FlatbirdTheme.typography.body.merge(color = colors.ink),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            singleLine = true,
            cursorBrush = SolidColor(colors.ink),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        FlatbirdText(text = placeholder, tone = FlatbirdTone.Muted, maxLines = 1)
                    }
                    innerTextField()
                }
            },
        )
        if (value.isNotEmpty()) {
            FlatbirdIconButton(
                icon = Res.drawable.ic_close,
                contentDescription = clearDescription,
                onClick = onClear,
                modifier = Modifier.testTag(clearTag),
                tone = FlatbirdTone.Secondary,
                size = FlatbirdIconButtonSize.Small,
            )
        }
    }
}
