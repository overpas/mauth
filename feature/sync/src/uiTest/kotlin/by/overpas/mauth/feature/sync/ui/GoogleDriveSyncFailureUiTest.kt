package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_delete_error
import by.overpas.mauth.core.strings.sync_error_failed
import by.overpas.mauth.core.strings.sync_status_last_good_sync
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.sync.FakeDriveBackupRepository
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncRootDependencies
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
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

    private val now = Instant.fromEpochSeconds(FakeGoogleDriveSyncAppDependencies.NOW_SECONDS)
    private val account = GoogleAccount("me@example.com")
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun unknownFailureShowsTheErrorAndTheLastGoodSync() =
        runUltronUiTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val syncStatusStore = FakeSyncStatusStore(
                SyncStatus(lastSync = now - 5.minutes, error = SyncError.Unknown),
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
    fun aFailedDeletionShowsTheErrorInTheSheetAndKeepsSyncOn() =
        runUltronUiTest {
            val failure = GoogleException.Unknown()
            val driveBackupRepository = FakeDriveBackupRepository(Result.failure(failure))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = FakeGoogleAccountStore(account),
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
            val driveBackupRepository = FakeDriveBackupRepository(Result.failure(failure))
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        googleAccountStore = FakeGoogleAccountStore(account),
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
