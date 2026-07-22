package by.overpass.mauth.feature.otp

import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OtpStoreTest {

    private val factory = OtpStore.Factory(DefaultStoreFactory())

    private val store = factory.create()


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
