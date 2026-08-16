package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun ValidatedTextField(
    value: String,
    errorText: String?,
    onValueChange: (String) -> Unit,
    fieldTag: String,
    errorTag: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column(
        modifier = modifier,
    ) {
        TextField(
            value = value,
            isError = errorText != null,
            onValueChange = onValueChange,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth()
                .testTag(fieldTag),
        )
        if (errorText != null) {
            Text(
                text = errorText,
                modifier = Modifier.fillMaxWidth()
                    .testTag(errorTag),
            )
        }
    }
}
