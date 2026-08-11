package by.overpas.mauth.feature.add.manual

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun AddManualUi(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.testTag("add-manual-root-container")
    ) {
        TextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-secret-field")
        )
        TextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-name-field")
        )
        TextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth()
                .testTag("add-manual-issuer-field")
        )
    }
}
