package by.overpas.mauth.main

import by.overpas.mauth.FakeAccountsAddComponent
import by.overpas.mauth.FakeAccountsComponent
import by.overpas.mauth.FakeAccountsImageComponent
import by.overpas.mauth.FakeAddManualComponent
import by.overpas.mauth.FakeCameraAccessComponent
import by.overpas.mauth.FakeConfirmationComponent
import by.overpas.mauth.FakeEditAccountComponent
import by.overpas.mauth.FakeImportComponent
import by.overpas.mauth.FakeImportScannerComponent
import by.overpas.mauth.FakeScanComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import by.overpas.mauth.main.di.MainFlowChildBuilder
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

internal class DefaultMainFlowChildFactoryTest {

    private val graphContext = DefaultComponentContext(LifecycleRegistry())
    private val mainFlowGraphProviders = createGraphFactory<TestMainFlowNavigationGraph.Factory>()
        .create(
            componentContext = graphContext,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    private val accountsChild = MainFlowComponent.Child.Accounts(
        component = FakeAccountsComponent(),
        accountsAddComponent = FakeAccountsAddComponent(),
        accountsImageComponent = FakeAccountsImageComponent(),
        cameraAccessComponent = FakeCameraAccessComponent(),
        confirmationComponent = FakeConfirmationComponent(),
    )
    private val addManualChild = MainFlowComponent.Child.AddManual(
        component = FakeAddManualComponent(),
    )
    private val scanChild = MainFlowComponent.Child.Scan(
        component = FakeScanComponent(navigator = mainFlowGraphProviders.scanNavigator),
    )

    private val importChild = MainFlowComponent.Child.Import(
        component = FakeImportComponent(navigator = mainFlowGraphProviders.importNavigator),
        importScannerComponent = FakeImportScannerComponent(),
        cameraAccessComponent = FakeCameraAccessComponent(),
    )

    private val editAccountChild = MainFlowComponent.Child.EditAccount(
        component = FakeEditAccountComponent(
            navigator = mainFlowGraphProviders.editAccountNavigator,
        ),
    )

    private var receivedConfig: Config? = null

    private val sut = DefaultMainFlowChildFactory(
        childBuilders = mapOf(
            Config.Accounts::class to MainFlowChildBuilder { _, _, _ -> accountsChild },
            Config.AddManual::class to MainFlowChildBuilder { _, _, _ -> addManualChild },
            Config.Scan::class to MainFlowChildBuilder { _, _, _ -> scanChild },
            Config.Import::class to MainFlowChildBuilder { _, _, _ -> importChild },
            Config.EditAccount::class to MainFlowChildBuilder { config, _, _ ->
                receivedConfig = config
                editAccountChild
            },
        ),
    )

    @Test
    fun `Accounts config builds the accounts child`() {
        val actual = sut.create(
            config = Config.Accounts,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )

        assertSame(accountsChild, actual)
    }

    @Test
    fun `AddManual config builds the add manual child`() {
        val actual = sut.create(
            config = Config.AddManual,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )

        assertSame(addManualChild, actual)
    }

    @Test
    fun `Scan config builds the scan child`() {
        val actual = sut.create(
            config = Config.Scan,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )

        assertSame(scanChild, actual)
    }

    @Test
    fun `Import config builds the import child`() {
        val actual = sut.create(
            config = Config.Import,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )

        assertSame(importChild, actual)
    }

    @Test
    fun `EditAccount config builds the edit account child`() {
        val actual = sut.create(
            config = Config.EditAccount("github-id"),
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )

        assertSame(editAccountChild, actual)
    }

    @Test
    fun `the child builder gets the config`() {
        val expected = Config.EditAccount("github-id")

        sut.create(
            config = expected,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            mainFlowGraphProviders = mainFlowGraphProviders,
        )
        val actual = receivedConfig

        assertEquals(expected, actual)
    }

    @Test
    fun `an unregistered config fails`() {
        val sut = DefaultMainFlowChildFactory(
            childBuilders = emptyMap(),
        )

        val actual = runCatching {
            sut.create(
                config = Config.AddManual,
                componentContext = DefaultComponentContext(LifecycleRegistry()),
                mainFlowGraphProviders = mainFlowGraphProviders,
            )
        }.exceptionOrNull()

        assertIs<NoSuchElementException>(actual)
    }
}
