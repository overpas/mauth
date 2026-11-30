package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_additional_properties_summary_hotp
import by.overpas.mauth.core.strings.add_manual_additional_properties_summary_totp
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha1_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha256_label
import by.overpas.mauth.core.strings.add_manual_notice_store_error
import by.overpas.mauth.core.strings.add_manual_notice_title
import by.overpas.mauth.core.strings.add_manual_period_option_label
import by.overpas.mauth.core.strings.add_manual_secret_error_empty_message
import by.overpas.mauth.core.strings.add_manual_secret_error_incomplete_message
import by.overpas.mauth.core.strings.add_manual_secret_error_invalid_message
import by.overpas.mauth.core.strings.add_manual_type_hotp_label
import by.overpas.mauth.core.strings.add_manual_type_totp_label
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualAppDependencies
import by.overpas.mauth.feature.add.manual.FakeAddManualFlowDependencies
import by.overpas.mauth.feature.add.manual.FakeAddManualNavigator
import by.overpas.mauth.feature.add.manual.FakeOtpDb
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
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

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class AddManualUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val otpDb = FakeOtpDb()
    private val scheduler = TestCoroutineScheduler()
    private val testDispatcher = UnconfinedTestDispatcher(scheduler)
    private val navigator = FakeAddManualNavigator()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = otpDb,
            ),
            flowDependencies = FakeAddManualFlowDependencies(addManualNavigator = navigator),
        )
    private val componentFactory = graph.componentFactory
    private val component = componentFactory.create(componentContext)

    @Test
    fun testAddManualContentIsDisplayed() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertAddManualRootContainerIsDisplayed()
            }
        }

    @Test
    fun testMainFieldsDisplayed() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertNameFieldIsDisplayed()
                assertIssuerFieldIsDisplayed()
                assertSecretFieldIsDisplayed()
                assertNoteFieldIsDisplayed()
            }
        }

    @Test
    fun testNameIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("name")

                assertNameEquals("name")
            }
        }

    @Test
    fun testIssuerIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeIssuer("issuer")

                assertIssuerEquals("issuer")
            }
        }

    @Test
    fun testNoteIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeNote("note")

                assertNoteEquals("note")
            }
        }

    @Test
    fun testSecretIsUpdatedAndHidden() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBSWY3DPFQQHO33SNRSCC")

                assertSecretIsHidden()
            }
        }

    @Test
    fun testSecretErrorWhenSecretIsEmptied() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeEmptySecret()

                assertSecretErrorEquals(getString(Res.string.add_manual_secret_error_empty_message))
            }
        }

    @Test
    fun testSecretErrorWhenSecretHasBadCharacter() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("Hello, World!")

                assertSecretErrorEquals(
                    getString(Res.string.add_manual_secret_error_invalid_message),
                )
            }
        }

    @Test
    fun testNoSecretErrorWhenSecretIsComplete() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBSWY3DPFQQHO33SNRSCC")

                assertSecretErrorIsNotDisplayed()
            }
        }

    @Test
    fun testTotpAdditionalFieldsAreDisplayedWhenAdditionalPropertiesClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertOnlyTotpAdditionalFieldsAreDisplayed()
            }
        }

    @Test
    fun testOnlyHotpAdditionalFieldsAreDisplayedWhenHotpTypeSelected() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()

                assertOnlyHotpAdditionalFieldsAreDisplayed()
            }
        }

    @Test
    fun testTotpTypeIsSelectedByDefault() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertTotpTypeIsSelected()
            }
        }

    @Test
    fun testHotpTypeIsSelectedWhenHotpClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()

                assertHotpTypeIsSelected()
            }
        }

    @Test
    fun testNameErrorWhenNameIsEmptied() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeEmptyName()

                assertNameErrorIsDisplayed()
            }
        }

    @Test
    fun testNoNameErrorWhenNameTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")

                assertNameEquals("GitHub")
                assertNameErrorIsNotDisplayed()
            }
        }

    @Test
    fun testNameErrorIsClearedWhenNameBecomesValid() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeEmptyName()
                assertNameErrorIsDisplayed()
                typeName("GitHub")

                assertNameErrorIsNotDisplayed()
            }
        }

    @Test
    fun testDigitsIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickDigits()
                clickEightDigits()

                assertDigitsEquals("8")
            }
        }

    @Test
    fun testDigitsMenuCollapsedBeforeDigitsFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertDigitsMenuCollapsed()
            }
        }

    @Test
    fun testDigitsMenuExpandedWhenDigitsFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickDigits()

                assertDigitsMenuExpanded()
            }
        }

    @Test
    fun testDigitsMenuCollapsedWhenDigitsSelected() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickDigits()
                clickEightDigits()

                assertDigitsMenuCollapsed()
            }
        }

    @Test
    fun testPeriodIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickPeriod()
                clickSixtySecondsPeriod()

                assertPeriodEquals(getString(Res.string.add_manual_period_option_label, 60))
            }
        }

    @Test
    fun testPeriodMenuCollapsedBeforePeriodFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertPeriodMenuCollapsed()
            }
        }

    @Test
    fun testPeriodMenuExpandedWhenPeriodFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickPeriod()

                assertPeriodMenuExpanded()
            }
        }

    @Test
    fun testPeriodMenuCollapsedWhenPeriodSelected() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickPeriod()
                clickSixtySecondsPeriod()

                assertPeriodMenuCollapsed()
            }
        }

    @Test
    fun testCounterIsUpdated() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("5")

                assertCounterEquals("5")
            }
        }

    @Test
    fun testLargestCounterIsAccepted() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("2147483647")

                assertCounterEquals("2147483647")
            }
        }

    @Test
    fun testCounterIsNotUpdatedWhenAboveLargestTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("2147483648")

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterIsNotUpdatedWhenLettersTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("abc")

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterIsNotUpdatedWhenLetterInserted() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                insertIntoCounter("a")

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterShowsZeroWhenCleared() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("5")
                clearCounter()

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterIsNotUpdatedWhenMinusTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("-1")

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterIsNotUpdatedWhenDecimalFractionTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("1.5")

                assertCounterEquals("0")
            }
        }

    @Test
    fun testCounterLeadingZeroesAreAbsorbed() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("007")

                assertCounterEquals("7")
            }
        }

    @Test
    fun testCounterIsUpdatedWhenDigitInsertedBeforeLeadingZero() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                insertIntoCounter("5")

                assertCounterEquals("50")
            }
        }

    @Test
    fun testCounterZeroIsReplacedWhenDigitAppendedAfterIt() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                insertAtEndOfCounter("5")

                assertCounterEquals("5")
            }
        }

    @Test
    fun testSaveButtonIsDisplayed() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSaveButtonIsDisplayed()
            }
        }

    @Test
    fun testSaveButtonIsNotEnabledOnOpen() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSaveButtonIsNotEnabled()
            }
        }

    @Test
    fun testSaveHintIsDisplayedOnOpenWithNoErrors() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSaveHintIsDisplayed()
                assertNameErrorIsNotDisplayed()
                assertSecretErrorIsNotDisplayed()
            }
        }

    @Test
    fun testSaveButtonIsNotEnabledWhenOnlyNameTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")

                assertSaveButtonIsNotEnabled()
                assertSaveHintIsDisplayed()
            }
        }

    @Test
    fun testSaveButtonIsNotEnabledWhenInvalidSecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("Hello, World!")

                assertSaveButtonIsNotEnabled()
            }
        }

    @Test
    fun testSaveButtonIsNotEnabledWhenNameIsEmptied() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                typeEmptyName()

                assertSaveButtonIsNotEnabled()
                assertNameErrorIsDisplayed()
            }
        }

    @Test
    fun testSaveButtonIsEnabledWhenNameAndValidSecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")

                assertSaveButtonIsEnabled()
                assertSaveHintIsNotDisplayed()
            }
        }

    @Test
    fun testOtpIsSavedWhenSaveButtonClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickSave()

                waitUntil { otpDb.otpInfos.size == 1 }
            }
        }

    @Test
    fun testSha1HashingAlgorithmIsSelectedByDefault() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertSha1HashingAlgorithmIsSelected()
            }
        }

    @Test
    fun testSha256HashingAlgorithmIsSelectedWhenClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickSha256HashingAlgorithm()

                assertSha256HashingAlgorithmIsSelected()
            }
        }

    @Test
    fun testBannerIsNotDisplayedOnOpen() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertBannerIsNotDisplayed()
            }
        }

    @Test
    fun testHotpTypeShowsCounterFieldAndHint() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()

                assertCounterFieldDisplayed()
                assertTextIsDisplayed("Counter-based: a new code each time you ask for one.")
            }
        }

    @Test
    fun testSummaryShowsDefaultProperties() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSummaryContains(
                    getString(
                        Res.string.add_manual_additional_properties_summary_totp,
                        getString(Res.string.add_manual_type_totp_label),
                        getString(Res.string.add_manual_hashing_algorithm_sha1_label),
                        6,
                        30,
                    ),
                )
            }
        }

    @Test
    fun testSummaryFollowsSelectedProperties() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                clickSha256HashingAlgorithm()
                clickDigits()
                clickEightDigits()

                assertSummaryContains(
                    getString(
                        Res.string.add_manual_additional_properties_summary_hotp,
                        getString(Res.string.add_manual_type_hotp_label),
                        getString(Res.string.add_manual_hashing_algorithm_sha256_label),
                        8,
                    ),
                )
            }
        }

    @Test
    fun testSecretIsRevealedWhenRevealButtonClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickRevealSecret()

                assertSecretIsRevealed()
            }
        }

    @Test
    fun testSecretIsHiddenWhenRevealButtonClickedTwice() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickRevealSecret()
                clickRevealSecret()

                assertSecretIsHidden()
            }
        }

    @Test
    fun testBackClickNavigatesBack() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickBack()

                waitUntil { navigator.isNavigateBackCalled }
            }
        }

    @Test
    fun testOtpIsSavedWhenSecretHasSpacesAndLowercase() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("jbsw y3dp ehpk 3pxp")
                clickSave()

                waitUntil { otpDb.otpInfos.size == 1 }
            }
        }

    @Test
    fun testStoreErrorBannerIsDisplayedWhenInsertFails() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                otpDb.rejectInserts()
                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickSave()

                assertBannerIsDisplayed()
                assertBannerTitleEquals(getString(Res.string.add_manual_notice_title))
                assertBannerBodyContains(getString(Res.string.add_manual_notice_store_error))
            }
        }

    @Test
    fun testIncompleteSecretErrorIsDisplayedAfterOneSecond() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBS")
                scheduler.advanceTimeBy(1_001L)

                assertSecretErrorEquals(
                    getString(Res.string.add_manual_secret_error_incomplete_message),
                )
            }
        }

    @Test
    fun testIncompleteSecretErrorIsNotDisplayedBeforeOneSecond() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBS")
                scheduler.advanceTimeBy(500L)

                assertSecretErrorIsNotDisplayed()
            }
        }
}
