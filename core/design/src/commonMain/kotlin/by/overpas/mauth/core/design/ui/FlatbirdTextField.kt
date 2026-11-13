package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import androidx.compose.ui.semantics.error as semanticsError

@Composable
fun FlatbirdTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    fieldTag: String,
    modifier: Modifier = Modifier,
    errorTag: String? = null,
    kind: FlatbirdTextFieldKind = FlatbirdTextFieldKind.Plain,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    normalizeInput: (String) -> String? = { input -> input },
    content: (@Composable () -> Unit)? = null,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.medium
    var isFocused by remember { mutableStateOf(false) }
    val fieldText = remember { FieldText(value) }
    LaunchedEffect(value) { fieldText.onValue(value) }
    val borderColor = when {
        error != null -> colors.error
        isFocused -> colors.ink
        else -> colors.line
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.space1),
    ) {
        FlatbirdFieldLabel(text = label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(kind.height)
                .clip(shape)
                .background(colors.surfaceRaised)
                .border(width = Dimens.hairline, color = borderColor, shape = shape)
                .padding(
                    start = Dimens.space4,
                    end = if (content == null) Dimens.space4 else Dimens.space1,
                ),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = fieldText.text,
                onValueChange = { input ->
                    normalizeInput(input)?.let { text ->
                        fieldText.onInput(text)
                        onValueChange(text)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = kind.verticalPadding)
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused }
                    .semantics {
                        contentDescription = label
                        error?.let { message -> semanticsError(message) }
                    }
                    .testTag(fieldTag),
                textStyle = FlatbirdTheme.typography.body.merge(
                    color = colors.ink,
                    fontFeatureSettings = kind.fontFeatureSettings,
                ),
                keyboardOptions = kind.keyboardOptions(imeAction),
                singleLine = kind.lines == 1,
                minLines = kind.lines,
                maxLines = kind.lines,
                visualTransformation = kind.visualTransformation,
                cursorBrush = SolidColor(colors.ink),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = kind.alignment,
                    ) {
                        if (fieldText.text.isEmpty() && placeholder != null) {
                            FlatbirdText(
                                text = placeholder,
                                tone = FlatbirdTone.Muted,
                                maxLines = kind.lines,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            content?.invoke()
        }
        if (error != null) {
            FlatbirdFieldError(text = error, textTag = errorTag)
        } else if (hint != null) {
            FlatbirdFieldHint(text = hint)
        }
    }
}
