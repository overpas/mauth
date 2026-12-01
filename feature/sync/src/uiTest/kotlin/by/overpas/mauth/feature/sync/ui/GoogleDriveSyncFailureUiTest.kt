package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_delete_error
import by.overpas.mauth.core.strings.sync_error_backup_damaged
import by.overpas.mauth.core.strings.sync_error_failed
import by.overpas.mauth.core.strings.sync_error_no_access
import by.overpas.mauth.core.strings.sync_notice_access_not_given
import by.overpas.mauth.core.strings.sync_notice_sign_in_failed
import by.overpas.mauth.core.strings.sync_sign_in_again_button
import by.overpas.mauth.core.strings.sync_status_last_good_sync
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.sync.FakeDriveBackupEraser
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncFlowDependencies
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.GoogleDriveSyncScreenFactory
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalTestApi::class)
class GoogleDriveSyncFailureUiTest : ComposeUiTestBase() {

    private val now = Instant.fromEpochSeconds(FakeSync.NOW_SECONDS)
    private val account = GoogleAccount("me@example.com")
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun unknownFailureShowsTheErrorAndTheLastGoodSync() =
        runUltronUiTest {
            val sync = FakeSync(
                account = account,
                status = SyncStatus(lastSync = now - 5.minutes, error = SyncError.Unknown),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_failed))
                assertLastGoodSyncEquals(
                    getString(
                        Res.string.sync_status_last_good_sync,
                        HumanReadable.timeAgo(instant = now - 5.minutes, baseInstant = now),
                    ),
                )
            }
        }

    @Test
    fun aSignInWithNoConnectionKeepsTheSwitchOffAndShowsTheNotice() =
        runUltronUiTest {
            val noConnection = GoogleException.NoConnection()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = FakeGoogleSignIn(step = Result.failure(noConnection)),
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()

                assertNoticeEquals(getString(Res.string.sync_notice_sign_in_failed))
                assertSwitchIsOff()
            }
        }

    @Test
    fun aFailedSignInAgainShowsTheNoticeAndKeepsTheButton() =
        runUltronUiTest {
            val noAccess = GoogleException.NoAccess()
            val sync = FakeSync(
                account = account,
                status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = FakeGoogleSignIn(step = Result.failure(noAccess)),
                        sync = sync,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSignInAgainButton()

                assertNoticeEquals(getString(Res.string.sync_notice_access_not_given))
                assertErrorEquals(getString(Res.string.sync_error_no_access))
                assertSignInAgainButtonTextEquals(getString(Res.string.sync_sign_in_again_button))
                assertSwitchIsOn()
            }
        }

    @Test
    fun aFailedSignInAgainShowsNoNoticeAfterKeepingTheBackup() =
        runUltronUiTest {
            val noConnection = GoogleException.NoConnection()
            val googleSignIn = FakeGoogleSignIn(step = Result.failure(noConnection))
            val sync = FakeSync(
                account = account,
                status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = googleSignIn,
                        sync = sync,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSignInAgainButton()
                assertNoticeEquals(getString(Res.string.sync_notice_sign_in_failed))
                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickKeepButton()

                assertSwitchIsOff()
                assertNoticeDoesNotExist()
            }
        }

    @Test
    fun aFailedSignInAgainShowsNoNoticeAfterDeletingTheBackup() =
        runUltronUiTest {
            val noConnection = GoogleException.NoConnection()
            val googleSignIn = FakeGoogleSignIn(step = Result.failure(noConnection))
            val sync = FakeSync(
                account = account,
                status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleSignIn = googleSignIn,
                        sync = sync,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSignInAgainButton()
                assertNoticeEquals(getString(Res.string.sync_notice_sign_in_failed))
                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()
                GoogleDriveSyncDeletePage.clickConfirmButton()

                assertSwitchIsOff()
                assertNoticeDoesNotExist()
            }
        }

    @Test
    fun aDamagedBackupShowsTheErrorAndCanBeDeleted() =
        runUltronUiTest {
            val sync = FakeSync(
                account = account,
                status = SyncStatus(lastSync = null, error = SyncError.BackupDamaged),
            )
            val driveBackupEraser = FakeDriveBackupEraser(sync)
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                        driveBackupEraser = driveBackupEraser,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertErrorEquals(getString(Res.string.sync_error_backup_damaged))
                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()
                GoogleDriveSyncDeletePage.clickConfirmButton()
                waitUntil { driveBackupEraser.deleteCount == 1 && sync.turnOffCount == 1 }

                assertSwitchIsOff()
                assertErrorDoesNotExist()
            }
        }

    @Test
    fun aFailedDeletionShowsTheErrorInTheSheetAndKeepsSyncOn() =
        runUltronUiTest {
            val failure = GoogleException.Unknown()
            val sync = FakeSync(account = account)
            val driveBackupEraser = FakeDriveBackupEraser(sync, Result.failure(failure))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                        driveBackupEraser = driveBackupEraser,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.clickConfirmButton()
                waitUntil { driveBackupEraser.deleteCount == 1 }

                GoogleDriveSyncDeletePage.assertErrorEquals(
                    getString(Res.string.sync_delete_error),
                )
                GoogleDriveSyncDeletePage.assertConfirmButtonIsEnabled()
                assertSwitchIsOn()
            }
        }

    @Test
    fun aClosedDeleteSheetForgetsTheFailedDeletion() =
        runUltronUiTest {
            val failure = GoogleException.Unknown()
            val sync = FakeSync(account = account)
            val driveBackupEraser = FakeDriveBackupEraser(sync, Result.failure(failure))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                        driveBackupEraser = driveBackupEraser,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.clickConfirmButton()
                waitUntil { driveBackupEraser.deleteCount == 1 }
                GoogleDriveSyncDeletePage.assertErrorEquals(
                    getString(Res.string.sync_delete_error),
                )
                GoogleDriveSyncDeletePage.clickCancelButton()
                GoogleDriveSyncDeletePage.assertDoesNotExist()
                clickSwitch()
                GoogleDriveSyncTurnOffPage.clickDeleteButton()

                GoogleDriveSyncDeletePage.assertIsDisplayed()
                GoogleDriveSyncDeletePage.assertErrorDoesNotExist()
            }
        }
}
