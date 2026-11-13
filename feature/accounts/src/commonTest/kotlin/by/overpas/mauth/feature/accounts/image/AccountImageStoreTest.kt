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
    fun `picker launch clears the request and opens the picker`() {
        val state = State(isPickerRequested = true)
        val expected = State(isPickerRequested = false, isPickerOpen = true)

        val actual = sut(state, Message.PickerLaunched)

        assertEquals(expected, actual)
    }

    @Test
    fun `reading start clears the old problem`() {
        val state = State(problem = ImageProblem.NoCode)
        val expected = State(isReading = true, readingId = 1, problem = null)

        val actual = sut(state, Message.ReadingStarted(1))

        assertEquals(expected, actual)
    }

    @Test
    fun `reading is shown while it lasts`() {
        val state = State(isReading = true, readingId = 2)
        val expected = State(isReading = true, isReadingShown = true, readingId = 2)

        val actual = sut(state, Message.ReadingShown(2))

        assertEquals(expected, actual)
    }

    @Test
    fun `reading is not shown after it ended`() {
        val state = State(isReading = false)
        val expected = State(isReading = false, isReadingShown = false)

        val actual = sut(state, Message.ReadingShown(0))

        assertEquals(expected, actual)
    }

    @Test
    fun `reading is not shown by the timer of an older reading`() {
        val state = State(isReading = true, readingId = 2)
        val expected = State(isReading = true, isReadingShown = false, readingId = 2)

        val actual = sut(state, Message.ReadingShown(1))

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
        val expected = State(
            isReading = false,
            isReadingShown = false,
            problem = ImageProblem.Unreadable,
        )

        val actual = sut(state, Message.ReadingFailed(ImageProblem.Unreadable))

        assertEquals(expected, actual)
    }

    @Test
    fun `problem is cleared`() {
        val state = State(problem = ImageProblem.Unreadable)
        val expected = State(problem = null)

        val actual = sut(state, Message.ProblemCleared)

        assertEquals(expected, actual)
    }
}
