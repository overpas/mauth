package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.FakeSyncRequester
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.settings.GoogleDriveSyncOverview
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import by.overpas.mauth.feature.sync.settings.googleDriveSyncOverviewLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CompleteSignInHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val sync = FakeSync()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `a refused sign in shows that access was not given`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val sut = CompleteSignInHandler(
                syncSwitch = sync,
                syncRequester = FakeSyncRequester(),
                googleDriveSyncOverviewLoader = googleDriveSyncOverviewLoader(sync),
            )
            val expected =
                listOf(Message.SignInFailureChanged(SignInFailure.AccessNotGiven)) to null

            with(scope) { sut.runWith(Action.CompleteSignIn(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to sync.read().account

            assertEquals(expected, actual)
        }

    @Test
    fun `a sign in that fails for another reason shows that it failed`() =
        runTest(testDispatcher) {
            val failure = GoogleException.NoConnection()
            val sut = CompleteSignInHandler(
                syncSwitch = sync,
                syncRequester = FakeSyncRequester(),
                googleDriveSyncOverviewLoader = googleDriveSyncOverviewLoader(sync),
            )
            val expected =
                listOf(Message.SignInFailureChanged(SignInFailure.Unknown)) to null

            with(scope) { sut.runWith(Action.CompleteSignIn(Result.failure(failure))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to sync.read().account

            assertEquals(expected, actual)
        }

    @Test
    fun `the first sync runs after the account is saved`() =
        runTest(testDispatcher) {
            val accountsAtSync = mutableListOf<GoogleAccount?>()
            val sut = CompleteSignInHandler(
                syncSwitch = sync,
                syncRequester = FakeSyncRequester(
                    sync = { accountsAtSync += sync.read().account },
                ),
                googleDriveSyncOverviewLoader = googleDriveSyncOverviewLoader(sync),
            )
            val expected = listOf<GoogleAccount?>(GoogleAccount("me@example.com"))

            with(
                scope,
            ) {
                sut.runWith(
                    Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))),
                )
            }
            testScheduler.advanceUntilIdle()
            val actual = accountsAtSync.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the switch is on before the first sync and its result is shown after it`() =
        runTest(testDispatcher) {
            val now = Instant.fromEpochSeconds(1_800_000_000L)
            val sut = CompleteSignInHandler(
                syncSwitch = sync,
                syncRequester = FakeSyncRequester(
                    sync = {
                        sync.overview = sync.overview.copy(
                            status = SyncStatus(lastSync = now, error = null),
                        )
                    },
                ),
                googleDriveSyncOverviewLoader = googleDriveSyncOverviewLoader(sync, now),
            )
            val expected = listOf(
                Message.SignInFailureChanged(null),
                Message.OverviewLoaded(
                    GoogleDriveSyncOverview(
                        account = GoogleAccount("me@example.com"),
                        lastSync = null,
                        error = null,
                    ),
                ),
                Message.OverviewLoaded(
                    GoogleDriveSyncOverview(
                        account = GoogleAccount("me@example.com"),
                        lastSync = LastSync.Recent(time = now, now = now),
                        error = null,
                    ),
                ),
            )

            with(
                scope,
            ) {
                sut.runWith(
                    Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))),
                )
            }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
