package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class CameraAccessStoreTest {

    private val sut = CameraAccessStore.reducer

    @Test
    fun `step shows`() {
        val state = State()
        val expected = State(step = CameraAccessStep.Off)

        val actual = sut(state, Message.StepShown(CameraAccessStep.Off))

        assertEquals(expected, actual)
    }

    @Test
    fun `step closes`() {
        val state = State(step = CameraAccessStep.Rationale)
        val expected = State(step = null)

        val actual = sut(state, Message.StepClosed)

        assertEquals(expected, actual)
    }

    @Test
    fun `access is requested`() {
        val state = State()
        val expected = State(isAccessRequested = true)

        val actual = sut(state, Message.AccessRequested)

        assertEquals(expected, actual)
    }

    @Test
    fun `access request is answered`() {
        val state = State(isAccessRequested = true)
        val expected = State(isAccessRequested = false)

        val actual = sut(state, Message.AccessAnswered)

        assertEquals(expected, actual)
    }

    @Test
    fun `request key changes`() {
        val state = State()
        val expected = State(requestKey = "scan")

        val actual = sut(state, Message.RequestKeyChanged("scan"))

        assertEquals(expected, actual)
    }
}
