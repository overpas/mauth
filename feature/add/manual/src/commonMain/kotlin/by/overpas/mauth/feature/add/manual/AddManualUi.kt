package by.overpas.mauth.feature.add.manual

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun AddManualUi(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.testTag("add-manual-root-container")
    )
}
