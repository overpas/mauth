package by.overpas.mauth.feature.lock.settings

import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AppLockSettingsStoreTest {

    private val sut = AppLockSettingsStore.reducer

    @Test
    fun `status loads`() {
        val state = State()
        val expected = State(isOn = true, hasScreenLock = false)

        val actual = sut(state, Message.StatusLoaded(isOn = true, hasScreenLock = false))

        assertEquals(expected, actual)
    }

    @Test
    fun `enabled changes`() {
        val state = State(isOn = false)
        val expected = State(isOn = true)

        val actual = sut(state, Message.IsOnChanged(true))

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
