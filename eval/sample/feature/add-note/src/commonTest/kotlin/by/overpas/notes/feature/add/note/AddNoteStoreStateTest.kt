package by.overpas.notes.feature.add.note

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AddNoteStoreStateTest {

    @Test
    fun `save is disabled for blank content`() {
        val sut = AddNoteStore.State(content = "  ")

        val isSaveEnabled = sut.isSaveEnabled

        assertFalse(isSaveEnabled)
    }

    @Test
    fun `save is enabled for non-blank content`() {
        val sut = AddNoteStore.State(content = "Buy milk")

        val isSaveEnabled = sut.isSaveEnabled

        assertTrue(isSaveEnabled)
    }
}
