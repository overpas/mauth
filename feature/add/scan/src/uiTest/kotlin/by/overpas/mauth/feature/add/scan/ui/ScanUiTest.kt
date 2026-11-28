package by.overpas.mauth.feature.add.scan.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.scan_hint
import by.overpas.mauth.core.strings.scan_notice_camera_error_message
import by.overpas.mauth.core.strings.scan_notice_camera_error_title
import by.overpas.mauth.core.strings.scan_notice_duplicate_account_label
import by.overpas.mauth.core.strings.scan_notice_duplicate_message
import by.overpas.mauth.core.strings.scan_notice_duplicate_title
import by.overpas.mauth.core.strings.scan_notice_not_account_message
import by.overpas.mauth.core.strings.scan_notice_not_account_title
import by.overpas.mauth.core.strings.scan_notice_save_error_message
import by.overpas.mauth.core.strings.scan_notice_save_error_title
import by.overpas.mauth.core.strings.scan_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.scan.FakeCameraAccess
import by.overpas.mauth.feature.add.scan.FakeOtpDb
import by.overpas.mauth.feature.add.scan.FakeScanAppDependencies
import by.overpas.mauth.feature.add.scan.FakeScanNavigator
import by.overpas.mauth.feature.add.scan.FakeScanRootDependencies
import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.add.scan.di.ScanGraph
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
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ScanUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val githubSecret = Secret("JBSWY3DPEHPK3PXP".base32DecodeNoPadding())
    private val githubEntry = OtpInfo(
        id = "github-id",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = githubSecret,
            period = 30.seconds,
        ),
    )
    private val otpDb = FakeOtpDb()
    private val navigator = FakeScanNavigator()
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())
    private val component: ScanComponent = createGraphFactory<ScanGraph.Factory>()
        .create(
            dependencies = FakeScanAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = otpDb,
                cameraAccess = FakeCameraAccess(),
            ),
            rootDependencies = FakeScanRootDependencies(scanNavigator = navigator),
        )
        .componentFactory
        .create(componentContext)

    @Test
    fun scannerIsDisplayed() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                assertRootContainerIsDisplayed()
            }
        }

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                assertTitleEquals(getString(Res.string.scan_title))
            }
        }

    @Test
    fun hintIsDisplayed() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                assertHintEquals(getString(Res.string.scan_hint))
            }
        }

    @Test
    fun enterManuallyButtonIsDisplayed() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                assertEnterManuallyButtonIsDisplayed()
            }
        }

    @Test
    fun closeButtonIsDisplayed() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                assertCloseButtonIsDisplayed()
            }
        }

    @Test
    fun torchButtonIsHiddenWhenTheDeviceHasNoTorch() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)
                component.onTorchAvailabilityChange(false)

                assertTorchButtonDoesNotExist()
            }
        }

    @Test
    fun torchButtonIsDisplayedWhenTheDeviceHasATorch() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)
                component.onTorchAvailabilityChange(true)

                assertTorchButtonIsDisplayed()
            }
        }

    @Test
    fun torchButtonIsOffByDefault() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)
                component.onTorchAvailabilityChange(true)

                assertTorchButtonIsOff()
            }
        }

    @Test
    fun torchButtonTurnsOnAfterAClick() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)
                component.onTorchAvailabilityChange(true)

                clickTorchButton()

                assertTorchButtonIsOn()
            }
        }

    @Test
    fun codeThatIsNotAnAccountShowsTheWarning() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                component.onCodeRead("https://example.com")

                assertNoticeEquals(
                    getString(Res.string.scan_notice_not_account_title) +
                        " " +
                        getString(Res.string.scan_notice_not_account_message),
                )
            }
        }

    @Test
    fun duplicateCodeShowsTheInfoWithTheIssuerAndName() =
        runUltronUiTest {
            otpDb.add(githubEntry)
            with(ScanPage) {
                setContent(component)

                component.onCodeRead(
                    "otpauth://totp/GitHub:octocat%40example.com?secret=JBSWY3DPEHPK3PXP",
                )

                assertNoticeEquals(
                    getString(
                        Res.string.scan_notice_duplicate_title,
                        getString(
                            Res.string.scan_notice_duplicate_account_label,
                            "GitHub",
                            "octocat@example.com",
                        ),
                    ) +
                        " " +
                        getString(Res.string.scan_notice_duplicate_message),
                )
            }
        }

    @Test
    fun duplicateCodeWithoutIssuerShowsTheName() =
        runUltronUiTest {
            otpDb.add(githubEntry.copy(issuer = null))
            with(ScanPage) {
                setContent(component)

                component.onCodeRead("otpauth://totp/octocat?secret=JBSWY3DPEHPK3PXP")

                assertNoticeEquals(
                    getString(Res.string.scan_notice_duplicate_title, "octocat") +
                        " " +
                        getString(Res.string.scan_notice_duplicate_message),
                )
            }
        }

    @Test
    fun cameraErrorShowsTheWarning() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                component.onCameraError()

                assertNoticeEquals(
                    getString(Res.string.scan_notice_camera_error_title) +
                        " " +
                        getString(Res.string.scan_notice_camera_error_message),
                )
            }
        }

    @Test
    fun failedSaveShowsTheWarning() =
        runUltronUiTest {
            otpDb.rejectInserts()
            with(ScanPage) {
                setContent(component)

                component.onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")

                assertNoticeEquals(
                    getString(Res.string.scan_notice_save_error_title) +
                        " " +
                        getString(Res.string.scan_notice_save_error_message),
                )
            }
        }

    @Test
    fun goodCodeIsSavedAndReported() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                component.onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
                waitUntil { navigator.addedAccountIds.isNotEmpty() }

                assertEquals(listOf("test_id"), navigator.addedAccountIds)
            }
        }

    @Test
    fun closeButtonReportsToTheNavigator() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                clickCloseButton()
                waitUntil { navigator.closedCount > 0 }

                assertEquals(1, navigator.closedCount)
            }
        }

    @Test
    fun enterManuallyButtonReportsToTheNavigator() =
        runUltronUiTest {
            with(ScanPage) {
                setContent(component)

                clickEnterManuallyButton()
                waitUntil { navigator.navigatedToAddManuallyCount > 0 }

                assertEquals(1, navigator.navigatedToAddManuallyCount)
            }
        }
}
