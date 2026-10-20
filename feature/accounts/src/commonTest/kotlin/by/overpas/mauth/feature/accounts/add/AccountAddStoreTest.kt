package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountAddStoreTest {

    private val sut = AccountAddStore.reducer

    @Test
    fun `menu opens`() {
        val state = State()
        val expected = State(isMenuOpen = true)

        val actual = sut(state, Message.MenuOpened)

        assertEquals(expected, actual)
    }

    @Test
    fun `menu closes`() {
        val state = State(isMenuOpen = true)
        val expected = State(isMenuOpen = false)

        val actual = sut(state, Message.MenuClosed)

        assertEquals(expected, actual)
    }

    @Test
    fun `sheet shows`() {
        val state = State()
        val expected = State(sheet = AddSheet.CameraOff)

        val actual = sut(state, Message.SheetShown(AddSheet.CameraOff))

        assertEquals(expected, actual)
    }

    @Test
    fun `sheet closes`() {
        val state = State(sheet = AddSheet.CameraRationale)
        val expected = State(sheet = null)

        val actual = sut(state, Message.SheetClosed)

        assertEquals(expected, actual)
    }

    @Test
    fun `camera access is requested`() {
        val state = State()
        val expected = State(isCameraAccessRequested = true)

        val actual = sut(state, Message.CameraAccessRequested)

        assertEquals(expected, actual)
    }

    @Test
    fun `camera access request is answered`() {
        val state = State(isCameraAccessRequested = true)
        val expected = State(isCameraAccessRequested = false)

        val actual = sut(state, Message.CameraAccessAnswered)

        assertEquals(expected, actual)
    }
}
