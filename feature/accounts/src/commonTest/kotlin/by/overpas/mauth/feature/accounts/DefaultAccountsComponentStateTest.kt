package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.camera.access.CameraAccessStep
import by.overpas.mauth.core.camera.access.CameraAccessStore
import by.overpas.mauth.core.camera.access.CameraAccessStoreFactory
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.core.test.collectOnBackground
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.AccountAddStoreFactory
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.image.AccountImageStore
import by.overpas.mauth.feature.accounts.image.AccountImageStoreFactory
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.list.AccountListStoreFactory
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStoreFactory
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStoreFactory
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createDynamicGraphFactory
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultAccountsComponentStateTest {

    private val testDispatcher = StandardTestDispatcher()
    private val storeFactory = DefaultStoreFactory()
    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val githubItem = AccountItem(
        id = "github-id",
        issuer = "GitHub",
        name = "octocat@example.com",
        code = "482913",
        kind = AccountItem.Kind.Totp(secondsLeft = 18, periodSeconds = 30),
    )
    private val vpnItem = AccountItem(
        id = "vpn-id",
        issuer = "Office VPN",
        name = "ana",
        code = "640285",
        kind = AccountItem.Kind.Hotp(counter = 12L),
    )

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains the items of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        foundItems = listOf(githubItem, vpnItem),
                        isLoaded = true,
                        hasAccounts = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem, vpnItem),
                isLoaded = true,
                hasAccounts = true,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the menu account of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        foundItems = listOf(githubItem, vpnItem),
                        hasAccounts = true,
                    ),
                    menuState = AccountMenuStore.State(menuAccountId = "vpn-id"),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem, vpnItem),
                hasAccounts = true,
                menuAccount = vpnItem,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the confirmation account of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        foundItems = listOf(githubItem, vpnItem),
                        hasAccounts = true,
                    ),
                    menuState = AccountMenuStore.State(confirmationAccountId = "github-id"),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem, vpnItem),
                hasAccounts = true,
                confirmationAccount = githubItem,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the notification of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem),
                        foundItems = listOf(githubItem),
                        hasAccounts = true,
                    ),
                    notificationState = AccountNotificationStore.State(
                        notification = AccountNotificationStore.Notification(
                            id = 1L,
                            content = AccountsNotification.EditComingSoon,
                        ),
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem),
                hasAccounts = true,
                notification = AccountsNotification.EditComingSoon,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state is loaded and empty when the store is loaded without items`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(isLoaded = true),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = emptyList(), isLoaded = true)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the notification published by the list store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                NotifyingListBindings(
                    storeFactory = storeFactory,
                    notification = AccountsNotification.CodeCopied(title = "GitHub"),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = AccountsNotification.CodeCopied(title = "GitHub")

            val actual = sut.state
                .collectOnBackground {
                    runCurrent()
                    sut.onAccountClick(accountId = "github-id")
                    runCurrent()
                }
                .last()
                .notification

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the found items and the search query of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        query = "git",
                        trimmedQuery = "git",
                        foundItems = listOf(githubItem),
                        hasAccounts = true,
                        isSearching = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem),
                hasAccounts = true,
                searchQuery = "git",
                trimmedSearchQuery = "git",
                isSearching = true,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state is not searching when the search query is blank`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        query = "  ",
                        foundItems = listOf(githubItem, vpnItem),
                        hasAccounts = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = listOf(githubItem, vpnItem),
                hasAccounts = true,
                searchQuery = "  ",
                isSearching = false,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state is not searching when no accounts exist and the search query is set`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = emptyList(),
                        query = "git",
                        trimmedQuery = "git",
                        foundItems = emptyList(),
                        isLoaded = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = emptyList(),
                isLoaded = true,
                hasAccounts = false,
                searchQuery = "git",
                trimmedSearchQuery = "git",
                isSearching = false,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state has accounts but no items when nothing is found`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        query = "zzz",
                        trimmedQuery = "zzz",
                        foundItems = emptyList(),
                        isLoaded = true,
                        hasAccounts = true,
                        isSearching = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = emptyList(),
                isLoaded = true,
                hasAccounts = true,
                searchQuery = "zzz",
                trimmedSearchQuery = "zzz",
                isSearching = true,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the menu account that the search does not find`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        query = "git",
                        foundItems = listOf(githubItem),
                    ),
                    menuState = AccountMenuStore.State(menuAccountId = "vpn-id"),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = vpnItem

            val actual = sut.state.collectCurrentOnBackground().last().menuAccount

            assertEquals(expected, actual)
        }

    @Test
    fun `search query of the state changes on onQueryChange`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                SearchingListBindings(storeFactory = storeFactory),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = "git"

            val actual = sut.state
                .collectOnBackground {
                    runCurrent()
                    sut.onQueryChange(query = "git")
                    runCurrent()
                }
                .last()
                .searchQuery

            assertEquals(expected, actual)
        }

    @Test
    fun `search query of the state is empty after onClear`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                SearchingListBindings(storeFactory = storeFactory),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = ""

            val actual = sut.state
                .collectOnBackground {
                    runCurrent()
                    sut.onQueryChange(query = "git")
                    runCurrent()
                    sut.onClear()
                    runCurrent()
                }
                .last()
                .searchQuery

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the trimmed search query of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    listState = AccountListStore.State(
                        items = listOf(githubItem, vpnItem),
                        query = " git ",
                        trimmedQuery = "git",
                        foundItems = listOf(githubItem),
                        hasAccounts = true,
                        isSearching = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = "git"

            val actual = sut.state.collectCurrentOnBackground().last().trimmedSearchQuery

            assertEquals(expected, actual)
        }

    @Test
    fun `trimmed search query of the state changes on onQueryChange`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                SearchingListBindings(storeFactory = storeFactory),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = "git"

            val actual = sut.state
                .collectOnBackground {
                    runCurrent()
                    sut.onQueryChange(query = " git  ")
                    runCurrent()
                }
                .last()
                .trimmedSearchQuery

            assertEquals(expected, actual)
        }

    @Test
    fun `state requests the camera access after a click on use the camera`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onUseCameraClick()
            advanceUntilIdle()
            val isCameraAccessRequested = sut.state.value.isCameraAccessRequested

            assertTrue(isCameraAccessRequested)
        }

    @Test
    fun `state stops the camera access request after the prompt answers`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onUseCameraClick()
            advanceUntilIdle()

            sut.onCameraAccessResult(isGranted = false)
            advanceUntilIdle()
            val isCameraAccessRequested = sut.state.value.isCameraAccessRequested

            assertFalse(isCameraAccessRequested)
        }

    @Test
    fun `added account is announced`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = AccountsNotification.AccountAdded("github-id")
            sut.state.collectCurrentOnBackground()

            sut.onAccountAdded("github-id")
            runCurrent()
            val actual = sut.state.value.notification

            assertEquals(expected, actual)
        }

    @Test
    fun `imported accounts are announced`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = AccountsNotification.AccountsImported(count = 22)
            sut.state.collectCurrentOnBackground()

            sut.onImported(22)
            runCurrent()
            val actual = sut.state.value.notification

            assertEquals(expected, actual)
        }

    @Test
    fun `imported accounts mark no account`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onImported(22)
            runCurrent()
            val actual = sut.state.value.markedAccountId

            assertNull(actual)
        }

    @Test
    fun `import is available where the camera is supported`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            val isCameraAvailable = sut.state.value.isCameraAvailable

            assertTrue(isCameraAvailable)
        }

    @Test
    fun `added account is marked`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = "github-id"
            sut.state.collectCurrentOnBackground()

            sut.onAccountAdded("github-id")
            runCurrent()
            val actual = sut.state.value.markedAccountId

            assertEquals(expected, actual)
        }

    @Test
    fun `mark goes away with the announcement`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onAccountAdded("github-id")
            runCurrent()
            advanceTimeBy(3.seconds)
            runCurrent()
            val actual = sut.state.value.markedAccountId

            assertNull(actual)
        }

    @Test
    fun `state contains the add menu and the camera access of the stores`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    addState = AccountAddStore.State(isMenuOpen = true),
                    cameraAccessState = CameraAccessStore.State(
                        step = CameraAccessStep.Rationale,
                        isAccessRequested = true,
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(
                items = emptyList(),
                isAddMenuOpen = true,
                cameraAccessStep = CameraAccessStep.Rationale,
                isCameraAccessRequested = true,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @BindingContainer
    class FakeBindings(
        private val storeFactory: StoreFactory,
        private val listState: AccountListStore.State = AccountListStore.State(),
        private val menuState: AccountMenuStore.State = AccountMenuStore.State(),
        private val notificationState: AccountNotificationStore.State =
            AccountNotificationStore.State(),
        private val addState: AccountAddStore.State = AccountAddStore.State(),
        private val cameraAccessState: CameraAccessStore.State = CameraAccessStore.State(),
    ) {

        @Provides
        fun testCameraAccessStoreFactory(): CameraAccessStoreFactory =
            CameraAccessStoreFactory {
                storeFactory.create(
                    name = "TestCameraAccessStore",
                    initialState = cameraAccessState,
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountImageStoreFactory(): AccountImageStoreFactory =
            AccountImageStoreFactory {
                storeFactory.create(
                    name = "TestAccountImageStore",
                    initialState = AccountImageStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountAddStoreFactory(): AccountAddStoreFactory =
            AccountAddStoreFactory {
                storeFactory.create(
                    name = "TestAccountAddStore",
                    initialState = addState,
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountListStoreFactory(): AccountListStoreFactory =
            AccountListStoreFactory {
                storeFactory.create(
                    name = "TestAccountListStore",
                    initialState = listState,
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountMenuStoreFactory(): AccountMenuStoreFactory =
            AccountMenuStoreFactory {
                storeFactory.create(
                    name = "TestAccountMenuStore",
                    initialState = menuState,
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountNotificationStoreFactory(): AccountNotificationStoreFactory =
            AccountNotificationStoreFactory {
                storeFactory.create(
                    name = "TestAccountNotificationStore",
                    initialState = notificationState,
                    executorFactory = coroutineExecutorFactory { },
                )
            }
    }

    @BindingContainer
    class NotifyingListBindings(
        private val storeFactory: StoreFactory,
        private val notification: AccountsNotification,
    ) {

        @Provides
        fun testAccountImageStoreFactory(): AccountImageStoreFactory =
            AccountImageStoreFactory {
                storeFactory.create(
                    name = "TestAccountImageStore",
                    initialState = AccountImageStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountAddStoreFactory(): AccountAddStoreFactory =
            AccountAddStoreFactory {
                storeFactory.create(
                    name = "TestAccountAddStore",
                    initialState = AccountAddStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountListStoreFactory(): AccountListStoreFactory =
            AccountListStoreFactory {
                storeFactory.create(
                    name = "TestAccountListStore",
                    initialState = AccountListStore.State(),
                    executorFactory = coroutineExecutorFactory {
                        onIntent<AccountListStore.Intent.OnAccountClick> {
                            publish(AccountListStore.Label.Notify(notification))
                        }
                    },
                )
            }

        @Provides
        fun testAccountMenuStoreFactory(): AccountMenuStoreFactory =
            AccountMenuStoreFactory {
                storeFactory.create(
                    name = "TestAccountMenuStore",
                    initialState = AccountMenuStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountNotificationStoreFactory(): AccountNotificationStoreFactory =
            AccountNotificationStoreFactory {
                storeFactory.create(
                    name = "TestAccountNotificationStore",
                    initialState = AccountNotificationStore.State(),
                    executorFactory = coroutineExecutorFactory {
                        onIntent<AccountNotificationStore.Intent.Post> { intent ->
                            dispatch(
                                AccountNotificationStore.Message.NotificationPosted(
                                    AccountNotificationStore.Notification(
                                        id = 1L,
                                        content = intent.content,
                                    ),
                                ),
                            )
                        }
                    },
                    reducer = AccountNotificationStore.reducer,
                )
            }
    }

    @BindingContainer
    class SearchingListBindings(private val storeFactory: StoreFactory) {

        @Provides
        fun testAccountImageStoreFactory(): AccountImageStoreFactory =
            AccountImageStoreFactory {
                storeFactory.create(
                    name = "TestAccountImageStore",
                    initialState = AccountImageStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountAddStoreFactory(): AccountAddStoreFactory =
            AccountAddStoreFactory {
                storeFactory.create(
                    name = "TestAccountAddStore",
                    initialState = AccountAddStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountListStoreFactory(): AccountListStoreFactory =
            AccountListStoreFactory {
                storeFactory.create(
                    name = "TestAccountListStore",
                    initialState = AccountListStore.State(),
                    executorFactory = coroutineExecutorFactory {
                        onIntent<AccountListStore.Intent.OnSearchQueryChange> { intent ->
                            dispatch(AccountListStore.Message.SearchQueryChanged(intent.query))
                        }
                        onIntent<AccountListStore.Intent.OnSearchClear> {
                            dispatch(AccountListStore.Message.SearchQueryChanged(""))
                        }
                    },
                    reducer = AccountListStore.reducer,
                )
            }

        @Provides
        fun testAccountMenuStoreFactory(): AccountMenuStoreFactory =
            AccountMenuStoreFactory {
                storeFactory.create(
                    name = "TestAccountMenuStore",
                    initialState = AccountMenuStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }

        @Provides
        fun testAccountNotificationStoreFactory(): AccountNotificationStoreFactory =
            AccountNotificationStoreFactory {
                storeFactory.create(
                    name = "TestAccountNotificationStore",
                    initialState = AccountNotificationStore.State(),
                    executorFactory = coroutineExecutorFactory { },
                )
            }
    }
}
