package by.overpas.mauth.feature.add.manual

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Preview
@Composable
fun AddManualUi(
    modifier: Modifier = Modifier,
    component: AddManualComponent = PreviewAddManualComponent(),
) {
    val state by component.state.collectAsStateWithLifecycle()
    AddManualContent(
        state = state,
        onNameChange = component::onNameChanged,
        onIssuerChange = component::onIssuerChanged,
        onSecretChange = component::onSecretChanged,
        modifier = modifier,
    )
}

@Composable
private fun AddManualContent(
    state: AddManualState,
    onNameChange: (String) -> Unit,
    onIssuerChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.testTag("add-manual-root-container"),
    ) {
        TextField(
            value = state.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-name-field"),
        )
        TextField(
            value = state.issuer,
            onValueChange = onIssuerChange,
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-issuer-field"),
        )
        TextField(
            value = state.secret,
            onValueChange = onSecretChange,
            visualTransformation = PasswordVisualTransformation('*'),
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-secret-field"),
        )
    }
}
