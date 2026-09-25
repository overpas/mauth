package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.test.collectOnBackground
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
                    secret = Secret("Hello, world!".encodeToByteArray()),
                    counter = 42L,
                ),
            ),
        ),
    )

    private val testDispatcher = StandardTestDispatcher()

    @Inject
    private lateinit var factory: OtpStore.Factory
    private lateinit var sut: Store<Nothing, OtpStore.State, Nothing>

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
        sut = factory.create(autoInit = false)
    }

    @Test
    fun `initial state empty`() {
        val expected = OtpStore.State(emptyList())

        val actual = sut.stateFlow.value

        assertEquals(expected, actual)
    }

    @Test
    fun `otp is computed`() =
        runTest(testDispatcher) {
            val expected = listOf(
                OtpStore.State(emptyList()),
                OtpStore.State(listOf(OtpItem(id = "id", code = "439256"))),
            )

            val actual = sut.stateFlow.collectOnBackground {
                sut.init()
                runCurrent()
            }

            assertContentEquals(expected, actual)
        }
}
