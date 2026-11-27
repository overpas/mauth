package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootChildBuilder
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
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

    private val accountsChild = RootComponent.Child.Accounts(
        component = FakeAccountsComponent(),
        accountsAddComponent = FakeAccountsAddComponent(),
        accountsImageComponent = FakeAccountsImageComponent(),
        cameraAccessComponent = FakeCameraAccessComponent(),
        confirmationComponent = FakeConfirmationComponent(),
    )
    private val addManualChild = RootComponent.Child.AddManual(
        component = FakeAddManualComponent(),
    )
    private val scanChild = RootComponent.Child.Scan(
        component = FakeScanComponent(navigator = rootGraphProviders.scanNavigator),
    )

    private val importChild = RootComponent.Child.Import(
        component = FakeImportComponent(navigator = rootGraphProviders.importNavigator),
        importScannerComponent = FakeImportScannerComponent(),
        cameraAccessComponent = FakeCameraAccessComponent(),
    )

    private val sut = DefaultRootChildFactory(
        childBuilders = mapOf(
            Config.Accounts::class to RootChildBuilder { _, _ -> accountsChild },
            Config.AddManual::class to RootChildBuilder { _, _ -> addManualChild },
            Config.Scan::class to RootChildBuilder { _, _ -> scanChild },
            Config.Import::class to RootChildBuilder { _, _ -> importChild },
        ),
    )

    @Test
    fun `Accounts config builds the accounts child`() {
        val actual = sut.create(
            config = Config.Accounts,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(accountsChild, actual)
    }

    @Test
    fun `AddManual config builds the add manual child`() {
        val actual = sut.create(
            config = Config.AddManual,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(addManualChild, actual)
    }

    @Test
    fun `Scan config builds the scan child`() {
        val actual = sut.create(
            config = Config.Scan,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(scanChild, actual)
    }

    @Test
    fun `Import config builds the import child`() {
        val actual = sut.create(
            config = Config.Import,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(importChild, actual)
    }

    @Test
    fun `an unregistered config fails`() {
        val sut = DefaultRootChildFactory(
            childBuilders = emptyMap(),
        )

        val actual = runCatching {
            sut.create(
                config = Config.AddManual,
                componentContext = DefaultComponentContext(LifecycleRegistry()),
                rootGraphProviders = rootGraphProviders,
            )
        }.exceptionOrNull()

        assertIs<NoSuchElementException>(actual)
    }
}
