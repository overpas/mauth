package by.overpass.mauth.feature.codes

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultCodesComponentTest {

    private val component = DefaultCodesComponent()

    @Test
    fun stateContainsCode() {
        val expected = CodesState("123456")

        val actual = component.state.value

        assertEquals(expected, actual)
    }
}
