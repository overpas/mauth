package by.overpas.mauth.feature.add.manual

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class AddManualSavedInputTest {

    private val sut = Json

    @Test
    fun `serialized input does not hold the secret`() {
        val secret = "JBSWY3DPFQQHO33SNRSCC"
        val input = AddManualSavedInput(AddManualStore.State(name = "GitHub", secret = secret))

        val json = sut.encodeToString(AddManualSavedInput.serializer(), input)
        val hasSecret = json.contains(secret)

        assertEquals(false, hasSecret)
    }

    @Test
    fun `serialized input holds the name`() {
        val input = AddManualSavedInput(AddManualStore.State(name = "GitHub"))

        val json = sut.encodeToString(AddManualSavedInput.serializer(), input)
        val hasName = json.contains("GitHub")

        assertEquals(true, hasName)
    }
}
