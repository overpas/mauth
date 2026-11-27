package by.overpas.mauth.feature.lock.unlock

import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class LockScreenStoreTest {

    private val sut = LockScreenStore.reducer

    @Test
    fun `checking changes`() {
        val state = State(isChecking = true)
        val expected = State(isChecking = false)

        val actual = sut(state, Message.CheckingChanged(isChecking = false))

        assertEquals(expected, actual)
    }

    @Test
    fun `screen lock changes`() {
        val state = State(hasScreenLock = true)
        val expected = State(hasScreenLock = false)

        val actual = sut(state, Message.ScreenLockChanged(hasScreenLock = false))

        assertEquals(expected, actual)
    }

    @Test
    fun `prompt is requested`() {
        val state = State()
        val expected = State(isPromptRequested = true)

        val actual = sut(state, Message.PromptRequested)

        assertEquals(expected, actual)
    }

    @Test
    fun `prompt is answered`() {
        val state = State(isPromptRequested = true)
        val expected = State(isPromptRequested = false)

        val actual = sut(state, Message.PromptAnswered)

        assertEquals(expected, actual)
    }
}
