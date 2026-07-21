package by.overpass.mauth.feature.otp

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultOtpComponentTest {

    private val component = DefaultOtpComponent(
        componentContext = DefaultComponentContext(LifecycleRegistry()),
        storeFactory = DefaultStoreFactory(),
    )

    @Test
    fun stateContainsCode() {
        val expected = OtpState("123456")

        val actual = component.state.value

        assertEquals(expected, actual)
    }
}
