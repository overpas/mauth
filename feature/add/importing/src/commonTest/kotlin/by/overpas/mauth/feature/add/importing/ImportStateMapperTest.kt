package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import kotlin.test.Test
import kotlin.test.assertEquals

class ImportStateMapperTest {

    @Test
    fun `app choice step becomes the import step`() {
        val sut = State(step = Step.Pick)
        val expected = ImportStep.Pick

        val actual = sut.toImportState().step

        assertEquals(expected, actual)
    }

    @Test
    fun `steps step becomes the import step`() {
        val sut = State(step = Step.GoogleSteps)
        val expected = ImportStep.GoogleSteps

        val actual = sut.toImportState().step

        assertEquals(expected, actual)
    }

    @Test
    fun `scanner step becomes the import step`() {
        val sut = State(step = Step.TransferScanner)
        val expected = ImportStep.TransferScanner

        val actual = sut.toImportState().step

        assertEquals(expected, actual)
    }

    @Test
    fun `review step becomes the import step`() {
        val sut = State(step = Step.Review)
        val expected = ImportStep.Review

        val actual = sut.toImportState().step

        assertEquals(expected, actual)
    }
}
