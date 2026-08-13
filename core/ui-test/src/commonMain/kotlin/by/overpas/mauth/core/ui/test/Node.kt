package by.overpas.mauth.core.ui.test

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
fun node(tag: String): (ComposeUiTest).() -> SemanticsNodeInteraction = {
    onNodeWithTag(tag)
}
