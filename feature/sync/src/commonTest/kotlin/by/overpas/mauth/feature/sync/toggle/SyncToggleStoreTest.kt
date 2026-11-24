package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class SyncToggleStoreTest {

    private val sut = SyncToggleStore.reducer

    @Test
    fun `a failed deletion is an error of the open sheet`() {
        val state = State(sheet = SyncSheet.Delete)
        val expected = State(sheet = SyncSheet.Delete, isDeletionFailed = true)

        val actual = state.sut(Message.DeletionFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `another try clears the error of the deletion`() {
        val state = State(sheet = SyncSheet.Delete, isDeletionFailed = true)
        val expected = State(sheet = SyncSheet.Delete, isDeleting = true)

        val actual = state.sut(Message.DeletingChanged(isDeleting = true))

        assertEquals(expected, actual)
    }

    @Test
    fun `a closed sheet clears the error of the deletion`() {
        val state = State(sheet = SyncSheet.Delete, isDeletionFailed = true)
        val expected = State()

        val actual = state.sut(Message.SheetChanged(null))

        assertEquals(expected, actual)
    }
}
