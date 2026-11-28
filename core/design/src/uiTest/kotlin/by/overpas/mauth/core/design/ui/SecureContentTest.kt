package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.lifecycle.Lifecycle
import by.overpas.mauth.core.design.ui.SecureContentPage.setContent
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SecureContentTest : ComposeUiTestBase() {

    @Test
    fun contentIsDisplayedWhenResumed() =
        runUltronUiTest {
            val lifecycleOwner = FakeLifecycleOwner(Lifecycle.State.RESUMED)

            setContent(lifecycleOwner)

            SecureContentPage.assertContentIsDisplayed()
        }

    @Test
    fun coverIsNotDisplayedWhenResumed() =
        runUltronUiTest {
            val lifecycleOwner = FakeLifecycleOwner(Lifecycle.State.RESUMED)

            setContent(lifecycleOwner)

            SecureContentPage.assertCoverDoesNotExist()
        }

    @Test
    fun coverIsDisplayedWhenOnlyStarted() =
        runUltronUiTest {
            val lifecycleOwner = FakeLifecycleOwner(Lifecycle.State.STARTED)

            setContent(lifecycleOwner)

            SecureContentPage.assertCoverIsDisplayed()
        }

    @Test
    fun contentIsNotComposedWhenOnlyStarted() =
        runUltronUiTest {
            val lifecycleOwner = FakeLifecycleOwner(Lifecycle.State.STARTED)

            setContent(lifecycleOwner)

            SecureContentPage.assertContentDoesNotExist()
        }

    @Test
    fun contentReturnsWhenResumedAgain() =
        runUltronUiTest {
            val lifecycleOwner = FakeLifecycleOwner(Lifecycle.State.RESUMED)
            setContent(lifecycleOwner)

            runOnUiThread { lifecycleOwner.moveTo(Lifecycle.State.STARTED) }
            runOnUiThread { lifecycleOwner.moveTo(Lifecycle.State.RESUMED) }

            SecureContentPage.assertContentIsDisplayed()
        }
}
