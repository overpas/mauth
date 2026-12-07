package by.overpas.mauth.feature.edit.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_notice_store_error
import by.overpas.mauth.core.strings.add_manual_notice_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.edit.FakeEditAccountAppDependencies
import by.overpas.mauth.feature.edit.FakeEditAccountFlowDependencies
import by.overpas.mauth.feature.edit.FakeEditAccountNavigator
import by.overpas.mauth.feature.edit.FakeOtpDb
import by.overpas.mauth.feature.edit.di.EditAccountGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class EditAccountUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val otpDb = FakeOtpDb(
        listOf(
            OtpInfo(
                id = "github-id",
                name = "octocat",
                issuer = "GitHub",
                note = "work",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1, 2, 3)),
                    period = 30.seconds,
                ),
            ),
        ),
    )
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())
    private val navigator = FakeEditAccountNavigator()
    private val graph = createGraphFactory<EditAccountGraph.Factory>()
        .create(
            accountId = "github-id",
            dependencies = FakeEditAccountAppDependencies(
                mainDispatcher = testDispatcher,
                otpDb = otpDb,
            ),
            flowDependencies = FakeEditAccountFlowDependencies(
                editAccountNavigator = navigator,
            ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun testEditAccountContentIsDisplayed() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertEditAccountRootContainerIsDisplayed()
            }
        }

    @Test
    fun testNameShowsTheStoredValue() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertNameEquals("octocat")
            }
        }

    @Test
    fun testIssuerShowsTheStoredValue() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertIssuerEquals("GitHub")
            }
        }

    @Test
    fun testNoteShowsTheStoredValue() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertNoteEquals("work")
            }
        }

    @Test
    fun testSaveIsDisabledOnOpen() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertSaveButtonIsNotEnabled()
            }
        }

    @Test
    fun testSaveIsEnabledAfterAChange() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                replaceName("octo")

                assertSaveButtonIsEnabled()
            }
        }

    @Test
    fun testNameErrorIsDisplayedAfterTheNameIsCleared() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                clearName()

                assertNameErrorIsDisplayed()
            }
        }

    @Test
    fun testNameErrorIsNotDisplayedOnOpen() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertNameErrorIsNotDisplayed()
            }
        }

    @Test
    fun testBannerIsNotDisplayedOnOpen() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)

                assertBannerIsNotDisplayed()
            }
        }

    @Test
    fun testBannerTitleIsDisplayedWhenTheStoreFailsToSave() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)
                otpDb.rejectUpdates()
                replaceName("octo")

                clickSave()

                assertBannerTitleEquals(getString(Res.string.add_manual_notice_title))
            }
        }

    @Test
    fun testBannerBodyIsDisplayedWhenTheStoreFailsToSave() =
        runUltronUiTest {
            with(EditAccountPage) {
                setContent(component)
                otpDb.rejectUpdates()
                replaceName("octo")

                clickSave()

                assertBannerBodyContains(getString(Res.string.add_manual_notice_store_error))
            }
        }
}
