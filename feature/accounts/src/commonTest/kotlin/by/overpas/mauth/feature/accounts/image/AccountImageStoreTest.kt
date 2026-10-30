package by.overpas.mauth.feature.accounts.image

import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountImageStoreTest {

    private val sut = AccountImageStore.reducer

    @Test
    fun `picker request is set`() {
        val state = State()
        val expected = State(isPickerRequested = true)

        val actual = sut(state, Message.PickerRequested)

        assertEquals(expected, actual)
    }

    @Test
    fun `picker answer clears the request`() {
        val state = State(isPickerRequested = true)
        val expected = State(isPickerRequested = false)

        val actual = sut(state, Message.PickerAnswered)

        assertEquals(expected, actual)
    }

    @Test
    fun `reading start clears the old problem`() {
        val state = State(problem = ImageProblem.NoCode)
        val expected = State(isReading = true, problem = null)

        val actual = sut(state, Message.ReadingStarted)

        assertEquals(expected, actual)
    }

    @Test
    fun `reading is shown while it lasts`() {
        val state = State(isReading = true)
        val expected = State(isReading = true, isReadingShown = true)

        val actual = sut(state, Message.ReadingShown)

        assertEquals(expected, actual)
    }

    @Test
    fun `reading is not shown after it ended`() {
        val state = State(isReading = false)
        val expected = State(isReading = false, isReadingShown = false)

        val actual = sut(state, Message.ReadingShown)

        assertEquals(expected, actual)
    }

    @Test
    fun `reading end hides the reading`() {
        val state = State(isReading = true, isReadingShown = true)
        val expected = State(isReading = false, isReadingShown = false)

        val actual = sut(state, Message.ReadingFinished)

        assertEquals(expected, actual)
    }

    @Test
    fun `failed reading hides the reading and keeps the problem`() {
        val state = State(isReading = true, isReadingShown = true)
        val expected = State(isReading = false, isReadingShown = false, problem = ImageProblem.Unreadable)

        val actual = sut(state, Message.ReadingFailed(ImageProblem.Unreadable))

        assertEquals(expected, actual)
    }

    @Test
    fun `problem is cleared`() {
        val state = State(problem = ImageProblem.SaveFailed)
        val expected = State(problem = null)

        val actual = sut(state, Message.ProblemCleared)

        assertEquals(expected, actual)
    }
}
