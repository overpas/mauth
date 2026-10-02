package by.overpas.mauth.feature.otp

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteOtpStoreTest {

    private val testDispatcher = StandardTestDispatcher()

    @Inject
    private lateinit var factory: DeleteOtpStore.Factory
    private lateinit var sut: Store<DeleteOtpStore.Intent, DeleteOtpStore.State, Nothing>

    @BeforeTest
    fun setup() {
        createGraphFactory<TestOtpGraph.Factory>()
            .create(
                dependencies = createGraphFactory<TestOtpDependenciesGraph.Factory>()
                    .create(
                        otpDb = FakeOtpDb(),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
            )
            .inject(this)
        sut = factory.create()
    }

    @Test
    fun `initial state idle`() {
        val expected = DeleteOtpStore.State.Idle

        val actual = sut.stateFlow.value

        assertEquals(expected, actual)
    }

    @Test
    fun `menu opened on otp long click`() {
        val expected = DeleteOtpStore.State.Menu(otpId = "id")

        sut.accept(DeleteOtpStore.Intent.OnLongClick(otpId = "id"))
        val actual = sut.stateFlow.value

        assertEquals(expected, actual)
    }

    @Test
    fun `confirmation opened on delete click in the menu`() {
        val expected = DeleteOtpStore.State.Confirmation(otpId = "id")

        sut.accept(DeleteOtpStore.Intent.OnLongClick(otpId = "id"))
        sut.accept(DeleteOtpStore.Intent.OnDeleteClick)
        val actual = sut.stateFlow.value

        assertEquals(expected, actual)
    }

    @Test
    fun `menu closed on dismiss`() {
        val expected = DeleteOtpStore.State.Idle

        sut.accept(DeleteOtpStore.Intent.OnLongClick(otpId = "id"))
        sut.accept(DeleteOtpStore.Intent.OnDismiss)
        val actual = sut.stateFlow.value

        assertEquals(expected, actual)
    }
}
