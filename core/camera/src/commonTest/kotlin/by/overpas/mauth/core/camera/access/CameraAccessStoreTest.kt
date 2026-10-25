package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class CameraAccessStoreTest {

    private val sut = CameraAccessStore.reducer

    @Test
    fun `sheet shows`() {
        val state = State()
        val expected = State(sheet = CameraAccessSheet.Off)

        val actual = sut(state, Message.SheetShown(CameraAccessSheet.Off))

        assertEquals(expected, actual)
    }

    @Test
    fun `sheet closes`() {
        val state = State(sheet = CameraAccessSheet.Rationale)
        val expected = State(sheet = null)

        val actual = sut(state, Message.SheetClosed)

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
