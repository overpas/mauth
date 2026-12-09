package by.overpas.mauth.core.ui.test

import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.test.ExperimentalTestApi
import com.arkivanov.mvikotlin.core.utils.assertOnMainThread
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onCompletion
import org.junit.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
internal class E2eTestTest {

    @Test
    fun mainThreadAssertionFailsOffTheMainThreadDuringTheTest() {
        val sut = { runE2eTest<ComponentActivity> { assertOnMainThread() } }

        val exception = runCatching(sut).exceptionOrNull()

        assertIs<IllegalArgumentException>(exception)
    }

    @Test
    fun effectThatAssertsTheMainThreadWhenTheTestEndsDoesNotFailTheTest() {
        val sut = {
            runE2eTest<ComponentActivity> {
                setContent {
                    LaunchedEffect(Unit) {
                        snapshotFlow {}
                            .onCompletion { assertOnMainThread() }
                            .collect()
                    }
                }
            }
        }

        val exception = runCatching(sut).exceptionOrNull()

        assertNull(exception)
    }
}
