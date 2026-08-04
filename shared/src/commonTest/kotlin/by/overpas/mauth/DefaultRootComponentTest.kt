package by.overpas.mauth

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlin.test.Test
import kotlin.test.assertIs

class DefaultRootComponentTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    @Suppress("UNCHECKED_CAST")
    private val rootChildFactory =
        DefaultRootChildFactory(FakeOtpDependencies()) as RootChildFactory<Any>

    private val component = DefaultRootComponent(
        context = context,
        childFactory = rootChildFactory,
    )

    @Test
    fun `initial child equals main menu`() {
        val actual = component.stack.value
            .items
            .first()
            .instance

        assertIs<RootComponent.Child.MainMenu>(actual)
    }
}
