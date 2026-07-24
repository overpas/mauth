package by.overpass.mauth.feature.otp

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OtpStoreTest {

    @Inject
    private lateinit var factory: OtpStore.Factory

    private val store by lazy { factory.create() }

    @BeforeTest
    fun setup() {
        createGraphFactory<TestOtpGraph.Factory>()
            .create(dependencies = FakeOtpDependencies())
            .inject(this)
    }

    @Test
    fun testInitialStateEmpty() {
        val actual = store.stateFlow.value

        assertEquals(OtpStore.State(""), actual)
    }

    @Test
    fun testOtpIsComputed() = runTest {
        val expected = listOf(
            OtpStore.State(""),
            OtpStore.State("439256"),
        )

        val actual = mutableListOf<OtpStore.State>()
        backgroundScope.launch {
            store.stateFlow.toCollection(actual)
        }
        runCurrent()

        assertContentEquals(expected, actual)
    }
}
