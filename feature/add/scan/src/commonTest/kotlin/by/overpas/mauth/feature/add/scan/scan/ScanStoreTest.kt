package by.overpas.mauth.feature.add.scan.scan

import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class ScanStoreTest {

    private val sut = ScanStore.reducer

    @Test
    fun `a read code is remembered`() {
        val state = State()
        val expected = State(lastReadText = "code")

        val actual = sut(state, Message.CodeRead("code"))

        assertEquals(expected, actual)
    }

    @Test
    fun `saving started marks the store as saving`() {
        val state = State()
        val expected = State(isSaving = true)

        val actual = sut(state, Message.SavingStarted)

        assertEquals(expected, actual)
    }

    @Test
    fun `a shown notice ends the saving`() {
        val state = State(isSaving = true, lastReadText = "code")
        val expected = State(
            notice = ScanNotice.NotAnAccount,
            isSaving = false,
            lastReadText = "code",
        )

        val actual = sut(state, Message.NoticeShown(ScanNotice.NotAnAccount))

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed save shows its notice and forgets the read code`() {
        val state = State(isSaving = true, lastReadText = "code")
        val expected = State(notice = ScanNotice.SaveFailed, isSaving = false, lastReadText = null)

        val actual = sut(state, Message.SaveFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `the torch turns on`() {
        val state = State(isTorchOn = false)
        val expected = State(isTorchOn = true)

        val actual = sut(state, Message.TorchToggled)

        assertEquals(expected, actual)
    }

    @Test
    fun `the torch turns off`() {
        val state = State(isTorchOn = true)
        val expected = State(isTorchOn = false)

        val actual = sut(state, Message.TorchToggled)

        assertEquals(expected, actual)
    }

    @Test
    fun `an available torch is remembered`() {
        val state = State()
        val expected = State(isTorchAvailable = true)

        val actual = sut(state, Message.TorchAvailabilityChanged(isAvailable = true))

        assertEquals(expected, actual)
    }

    @Test
    fun `a torch that goes away turns off`() {
        val state = State(isTorchAvailable = true, isTorchOn = true)
        val expected = State(isTorchAvailable = false, isTorchOn = false)

        val actual = sut(state, Message.TorchAvailabilityChanged(isAvailable = false))

        assertEquals(expected, actual)
    }
}
