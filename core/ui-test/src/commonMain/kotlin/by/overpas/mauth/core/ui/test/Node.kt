package by.overpas.mauth.core.ui.test

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.waitUntilExactlyOneExists

@OptIn(ExperimentalTestApi::class)
fun node(tag: String): (ComposeUiTest).() -> SemanticsNodeInteraction = {
    waitUntilExactlyOneExists(hasTestTag(tag))
    onNodeWithTag(tag)
}
