package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_back_description
import by.overpas.mauth.core.strings.sync_cancel_button
import by.overpas.mauth.core.strings.sync_delete_confirm_button
import by.overpas.mauth.core.strings.sync_delete_message
import by.overpas.mauth.core.strings.sync_delete_title
import by.overpas.mauth.core.strings.sync_error_newer_version
import by.overpas.mauth.core.strings.sync_error_no_access
import by.overpas.mauth.core.strings.sync_error_no_connection
import by.overpas.mauth.core.strings.sync_error_storage_full
import by.overpas.mauth.core.strings.sync_intro
import by.overpas.mauth.core.strings.sync_notice_access_not_given
import by.overpas.mauth.core.strings.sync_notice_backup_deleted
import by.overpas.mauth.core.strings.sync_sign_in_again_button
import by.overpas.mauth.core.strings.sync_status_last_good_sync
import by.overpas.mauth.core.strings.sync_status_last_sync
import by.overpas.mauth.core.strings.sync_status_not_synced
import by.overpas.mauth.core.strings.sync_title
import by.overpas.mauth.core.strings.sync_turn_off_delete_button
import by.overpas.mauth.core.strings.sync_turn_off_keep_button
import by.overpas.mauth.core.strings.sync_turn_off_message
import by.overpas.mauth.core.strings.sync_turn_off_title
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.sync.FakeDriveBackupRepository
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncNavigator
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncRootDependencies
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSyncRunner
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.GoogleDriveSyncScreenFactory
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.pause
import com.arkivanov.essenty.lifecycle.resume
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalTestApi::class)
class GoogleDriveSyncUiTest : ComposeUiTestBase() {

    private val now = Instant.fromEpochSeconds(FakeGoogleDriveSyncAppDependencies.NOW_SECONDS)
    private val account = GoogleAccount("me@example.com")
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun backButtonIsNamedBack() =
        runUltronUiTest {
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertBackButtonDescriptionEquals(getString(Res.string.sync_back_description))
            }
        }

    @Test
    fun titleIsGoogleDriveSync() =
        runUltronUiTest {
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertTitleEquals(getString(Res.string.sync_title))
            }
        }

    @Test
    fun introTellsWhatSyncDoes() =
        runUltronUiTest {
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertIntroEquals(getString(Res.string.sync_intro))
            }
        }

    @Test
    fun switchIsOffWithoutAnAccount() =
        runUltronUiTest {
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertSwitchIsOff()
            }
        }

    @Test
    fun turningOnShowsTheSwitchOnTheAccountAndNotSyncedYet() =
        runUltronUiTest {
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                assertSwitchIsOn()
                assertEmailEquals(account.email)
                assertStatusEquals(getString(Res.string.sync_status_not_synced))
            }
        }

    @Test
    fun refusedSignInKeepsTheSwitchOffAndShowsTheNotice() =
        runUltronUiTest {
            val noAccess = GoogleException.NoAccess()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = FakeGoogleSignIn(step = Result.failure(noAccess)),
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                assertNoticeEquals(getString(Res.string.sync_notice_access_not_given))
                assertSwitchIsOff()
            }
        }

    @Test
    fun lastSyncJustNowIsShownForANewSync() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(SyncStatus(lastSync = now, error = null))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertStatusEquals(
                    getString(
                        Res.string.sync_status_last_sync,
                        HumanReadable.timeAgo(instant = now, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun theFirstSyncAfterTurningOnShowsLastSyncJustNow() =
        runUltronUiTest {
            val syncStatusStore = FakeSyncStatusStore()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        syncStatusStore = syncStatusStore,
                        syncRunner = FakeSyncRunner(sync = { syncStatusStore.recordSuccess(now) }),
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                assertStatusEquals(
                    getString(
                        Res.string.sync_status_last_sync,
                        HumanReadable.timeAgo(instant = now, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun aSyncThatEndsWhileTheScreenIsHiddenShowsWhenTheScreenReturns() =
        runUltronUiTest {
            val lifecycle = LifecycleRegistry(initialState = Lifecycle.State.RESUMED)
            val syncStatusStore = FakeSyncStatusStore()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = FakeGoogleAccountStore(account),
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph)
                .create(DefaultComponentContext(lifecycle))

            with(GoogleDriveSyncPage) {
                setContent(screen)

                lifecycle.pause()
                syncStatusStore.syncStatus = SyncStatus(lastSync = now, error = null)
                lifecycle.resume()

                assertStatusEquals(
                    getString(
                        Res.string.sync_status_last_sync,
                        HumanReadable.timeAgo(instant = now, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun lastSyncMinutesAgoIsShownForAnOlderSync() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = now - 5.minutes, error = null),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertStatusEquals(
                    getString(
                        Res.string.sync_status_last_sync,
                        HumanReadable.timeAgo(instant = now - 5.minutes, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun noConnectionShowsTheErrorAndTheLastGoodSync() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = now - 5.minutes, error = SyncError.NoConnection),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_no_connection))
                assertLastGoodSyncEquals(
                    getString(
                        Res.string.sync_status_last_good_sync,
                        HumanReadable.timeAgo(instant = now - 5.minutes, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun noConnectionBeforeAnySyncHasNoLastGoodSync() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.NoConnection),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_no_connection))
                assertLastGoodSyncDoesNotExist()
            }
        }

    @Test
    fun noAccessShowsTheErrorAndSignInAgain() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.NoAccess),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_no_access))
                assertSignInAgainButtonTextEquals(getString(Res.string.sync_sign_in_again_button))
            }
        }

    @Test
    fun signInAgainUsesTheSameAccount() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.NoAccess),
            )
            val signIn = FakeGoogleSignIn()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = signIn,
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSignInAgainButton()
                waitUntil { signIn.hints.isNotEmpty() }

                assertEquals(listOf<GoogleAccount?>(account), signIn.hints)
            }
        }

    @Test
    fun storageFullShowsTheErrorWithoutSignInAgain() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.StorageFull),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_storage_full))
                assertSignInAgainButtonDoesNotExist()
            }
        }

    @Test
    fun newerVersionShowsTheErrorWithoutSignInAgain() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.NewerVersion),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_newer_version))
                assertSignInAgainButtonDoesNotExist()
            }
        }

    @Test
    fun aDeletedBackupShowsTheNoticeWithTheSwitchOff() =
        runUltronUiTest {
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = null, error = SyncError.BackupDeleted),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        syncStatusStore = syncStatusStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertNoticeEquals(getString(Res.string.sync_notice_backup_deleted))
                assertSwitchIsOff()
            }
        }

    @Test
    fun turningOffOpensTheTurnOffSheet() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                GoogleDriveSyncTurnOffPage.assertTitleEquals(
                    getString(Res.string.sync_turn_off_title),
                )
                GoogleDriveSyncTurnOffPage.assertMessageEquals(
                    getString(Res.string.sync_turn_off_message),
                )
                GoogleDriveSyncTurnOffPage.assertKeepButtonTextEquals(
                    getString(Res.string.sync_turn_off_keep_button),
                )
                GoogleDriveSyncTurnOffPage.assertDeleteButtonTextEquals(
                    getString(Res.string.sync_turn_off_delete_button),
                )
                GoogleDriveSyncTurnOffPage.assertCancelButtonTextEquals(
                    getString(Res.string.sync_cancel_button),
                )
            }
        }

    @Test
    fun cancelClosesTheTurnOffSheetAndLeavesTheSwitchOn() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                GoogleDriveSyncTurnOffPage.clickCancelButton()

                GoogleDriveSyncTurnOffPage.assertDoesNotExist()
                assertSwitchIsOn()
            }
        }

    @Test
    fun tapOutsideClosesTheTurnOffSheetAndLeavesTheSwitchOn() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                GoogleDriveSyncTurnOffPage.clickOutside()

                GoogleDriveSyncTurnOffPage.assertDoesNotExist()
                assertSwitchIsOn()
            }
        }

    @Test
    fun keepingTheBackupTurnsSyncOffWithoutDeletingTheBackup() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore()
            val driveBackupRepository = FakeDriveBackupRepository()
            val dependencies = FakeGoogleDriveSyncAppDependencies(
                googleAccountStore = googleAccountStore,
                syncStatusStore = syncStatusStore,
                driveBackupRepository = driveBackupRepository,
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickKeepButton()
                waitUntil { dependencies.syncSwitch.turnOffCount == 1 }

                assertSwitchIsOff()
                assertEquals(0, driveBackupRepository.deleteCount)
            }
        }

    @Test
    fun deletingOpensTheDeleteSheet() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.assertTitleEquals(getString(Res.string.sync_delete_title))
                GoogleDriveSyncDeletePage.assertMessageEquals(
                    getString(Res.string.sync_delete_message),
                )
                GoogleDriveSyncDeletePage.assertConfirmButtonTextEquals(
                    getString(Res.string.sync_delete_confirm_button),
                )
                GoogleDriveSyncDeletePage.assertCancelButtonTextEquals(
                    getString(Res.string.sync_cancel_button),
                )
            }
        }

    @Test
    fun cancellingTheDeleteSheetChangesNothing() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore()
            val driveBackupRepository = FakeDriveBackupRepository()
            val dependencies = FakeGoogleDriveSyncAppDependencies(
                googleAccountStore = googleAccountStore,
                syncStatusStore = syncStatusStore,
                driveBackupRepository = driveBackupRepository,
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.clickCancelButton()

                GoogleDriveSyncDeletePage.assertDoesNotExist()
                assertSwitchIsOn()
                assertEquals(0, driveBackupRepository.deleteCount)
            }
        }

    @Test
    fun confirmingTheDeleteSheetDeletesTheBackupAndTurnsSyncOff() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore()
            val driveBackupRepository = FakeDriveBackupRepository()
            val dependencies = FakeGoogleDriveSyncAppDependencies(
                googleAccountStore = googleAccountStore,
                syncStatusStore = syncStatusStore,
                driveBackupRepository = driveBackupRepository,
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.clickConfirmButton()
                waitUntil { dependencies.syncSwitch.turnOffCount == 1 }

                assertSwitchIsOff()
                assertEquals(1, driveBackupRepository.deleteCount)
            }
        }

    @Test
    fun aFailedDeleteKeepsTheSheetAndTheSwitchOn() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val noConnection = GoogleException.NoConnection()
            val driveBackupRepository = FakeDriveBackupRepository(Result.failure(noConnection))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = googleAccountStore,
                        driveBackupRepository = driveBackupRepository,
                    ),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.clickConfirmButton()
                waitUntil { driveBackupRepository.deleteCount == 1 }

                GoogleDriveSyncDeletePage.assertIsDisplayed()
            }
        }

    @Test
    fun backClickNavigatesBack() =
        runUltronUiTest {
            val navigator = FakeGoogleDriveSyncNavigator()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(),
                    rootDependencies = FakeGoogleDriveSyncRootDependencies(
                        googleDriveSyncNavigator = navigator,
                    ),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickBackButton()
                waitUntil { navigator.isCloseCalled }

                assertTrue(navigator.isCloseCalled)
            }
        }
}
