package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootChildBuilder
import by.overpas.mauth.feature.add.manual.PreviewAddManualComponent
import by.overpas.mauth.feature.main.menu.PreviewMainMenuComponent
import by.overpas.mauth.feature.otp.PreviewOtpComponent
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertSame

internal class DefaultRootChildFactoryTest {

    private val graphContext = DefaultComponentContext(LifecycleRegistry())
    private val rootGraphProviders = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = graphContext,
            rootDependencies = FakeRootDependencies(),
        )

    private val mainMenuChild = RootComponent.Child.MainMenu(
        component = PreviewMainMenuComponent(),
        otpComponent = PreviewOtpComponent(),
    )
    private val addManualChild = RootComponent.Child.AddManual(
        component = PreviewAddManualComponent(),
    )

    private val sut = DefaultRootChildFactory(
        childBuilders = mapOf<KClass<*>, RootChildBuilder>(
            Config.MainMenu::class to RootChildBuilder { _, _ -> mainMenuChild },
            Config.AddManual::class to RootChildBuilder { _, _ -> addManualChild },
        ),
    )

    @Test
    fun `MainMenu config builds the main menu child`() {
        val actual = sut.createChild(
            config = Config.MainMenu,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(mainMenuChild, actual)
    }

    @Test
    fun `AddManual config builds the add manual child`() {
        val actual = sut.createChild(
            config = Config.AddManual,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(addManualChild, actual)
    }

    @Test
    fun `an unregistered config fails`() {
        val sut = DefaultRootChildFactory(
            childBuilders = emptyMap(),
        )

        val actual = runCatching {
            sut.createChild(
                config = Config.AddManual,
                componentContext = DefaultComponentContext(LifecycleRegistry()),
                rootGraphProviders = rootGraphProviders,
            )
        }.exceptionOrNull()

        assertIs<NoSuchElementException>(actual)
    }
}
