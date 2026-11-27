package by.overpas.mauth.core.lock.confirmation

import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class ConfirmationStoreTest {

    private val sut = ConfirmationStore.reducer

    @Test
    fun `prompt is requested with the key`() {
        val state = State()
        val expected = State(requestKey = "export", isPromptRequested = true)

        val actual = sut(state, Message.PromptRequested("export"))

        assertEquals(expected, actual)
    }

    @Test
    fun `request is cleared`() {
        val state = State(requestKey = "export", isPromptRequested = true)
        val expected = State()

        val actual = sut(state, Message.RequestCleared)

        assertEquals(expected, actual)
    }
}
