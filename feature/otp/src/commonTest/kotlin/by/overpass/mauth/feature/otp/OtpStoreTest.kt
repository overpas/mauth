package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.otp.HashingAlgorithm
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpInfo
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OtpStoreTest {

    private val fakeOtpDb = FakeOtpDb(
        listOf(
            OtpInfo(
                id = "id",
                name = "name",
                issuer = "issuer",
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    key = "Hello, world!".encodeToByteArray(),
                    counter = 42L,
                ),
            ),
        ),
    )

    private val testDispatcher = StandardTestDispatcher()

    @Inject
    private lateinit var factory: OtpStore.Factory
    private val store by lazy { factory.create() }

    @BeforeTest
    fun setup() {
        createGraphFactory<TestOtpGraph.Factory>()
            .create(
                dependencies = createGraphFactory<TestOtpDependenciesGraph.Factory>()
                    .create(
                        otpDb = fakeOtpDb,
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
            )
            .inject(this)
    }

    @Test
    fun testInitialStateEmpty() {
        val actual = store.stateFlow.value

        assertEquals(OtpStore.State(""), actual)
    }

    @Test
    fun testOtpIsComputed() = runTest(testDispatcher) {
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
