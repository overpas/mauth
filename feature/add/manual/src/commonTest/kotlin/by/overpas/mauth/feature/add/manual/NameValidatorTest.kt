package by.overpas.mauth.feature.add.manual

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NameValidatorTest {

    private val validator = NameValidator.Impl()

    @Test
    fun `name is valid`() {
        val name = "GitHub"

        val error = validator.validate(name)

        assertNull(error)
    }

    @Test
    fun `name is empty`() {
        val name = ""

        val error = validator.validate(name)

        assertEquals(NameError.Empty, error)
    }

    @Test
    fun `name is blank`() {
        val name = "   "

        val error = validator.validate(name)

        assertEquals(NameError.Empty, error)
    }
}
