package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_month_december_short
import by.overpas.mauth.core.strings.sync_status_last_sync
import by.overpas.mauth.core.strings.sync_time_date_at
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.FakeGoogleDriveSyncFlowDependencies
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.GoogleDriveSyncScreenFactory
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GoogleDriveSyncLastSyncUiTest : ComposeUiTestBase() {

    private val lastSync = LocalDateTime.parse("2026-12-06T09:07")
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @Test
    fun aSyncOnAnEarlierDayShowsTheDateAndTheTime() =
        runUltronUiTest {
            val sync = FakeSync(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(
                    lastSync = lastSync.toInstant(TimeZone.currentSystemDefault()),
                    error = null,
                ),
            )
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(sync = sync),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val screen = GoogleDriveSyncScreenFactory(graph).create(componentContext)

            with(GoogleDriveSyncPage) {
                setContent(screen)

                assertStatusEquals(
                    getString(
                        Res.string.sync_status_last_sync,
                        getString(
                            Res.string.sync_time_date_at,
                            6,
                            getString(Res.string.sync_month_december_short),
                            "09:07",
                        ),
                    ),
                )
            }
        }
}
