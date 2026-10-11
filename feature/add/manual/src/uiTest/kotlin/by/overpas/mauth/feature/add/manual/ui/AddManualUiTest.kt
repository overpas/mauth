package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualAppDependencies
import by.overpas.mauth.feature.add.manual.FakeAddManualNavigator
import by.overpas.mauth.feature.add.manual.FakeAddManualRootDependencies
import by.overpas.mauth.feature.add.manual.FakeOtpDb
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddManualUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED))
    private val otpDb = FakeOtpDb()
    private val navigator = FakeAddManualNavigator()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(otpDb = otpDb),
            rootDependencies = FakeAddManualRootDependencies(addManualNavigator = navigator),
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
    fun testSecretErrorWhenSaveClickedWithEmptySecret() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickSave()

                assertSecretErrorIsDisplayed()
            }
        }

    @Test
    fun testSecretErrorWhenSaveClickedWithInvalidSecret() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("Hello, World!")
                clickSave()

                assertSecretErrorIsDisplayed()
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
    fun testNameErrorWhenSaveClickedWithEmptyName() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickSave()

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

                clickSave()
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

                assertPeriodEquals("60")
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
    fun testNoCounterErrorWhenCounterInRangeTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("2147483647")

                assertCounterEquals("2147483647")
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
            }
        }

    @Test
    fun testCounterIsEmptiedWhenCleared() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                clearCounter()

                assertCounterIsEmpty()
            }
        }

    @Test
    fun testCounterErrorWhenSaveClickedWithEmptyCounter() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickAdditionalProperties()
                clickHotpType()
                clearCounter()
                clickSave()

                assertCounterErrorIsDisplayed()
            }
        }

    @Test
    fun testCounterErrorIsClearedWhenDigitTypedAfterClearing() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                clearCounter()
                clickSave()
                assertCounterErrorIsDisplayed()
                typeCounter("5")

                assertCounterEquals("5")
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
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
                assertCounterErrorIsNotDisplayed()
            }
        }

    @Test
    fun testCounterErrorWhenSaveClickedWithCounterTooLargeForInt() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("2147483648")
                clickSave()

                assertCounterErrorIsDisplayed()
                assertCounterErrorMentions("2147483647")
            }
        }

    @Test
    fun testCounterErrorIsClearedWhenCounterBecomesValid() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHotpType()
                typeCounter("2147483648")
                clickSave()
                assertCounterErrorIsDisplayed()
                typeCounter("5")

                assertCounterErrorIsNotDisplayed()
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
    fun testSaveButtonIsEnabledOnOpen() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSaveButtonIsEnabled()
            }
        }

    @Test
    fun testSaveButtonIsEnabledWhenOnlyNameTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")

                assertSaveButtonIsEnabled()
            }
        }

    @Test
    fun testSaveButtonIsEnabledWhenInvalidSecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("Hello, World!")

                assertSaveButtonIsEnabled()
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
    fun testBannerShowsFieldCountWhenSaveClickedWithEmptyForm() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickSave()

                assertBannerIsDisplayed()
                assertBannerTitleEquals("Couldn't save this account")
                assertBannerBodyContains("Two fields need fixing.")
            }
        }

    @Test
    fun testBannerIsRemovedWhenAllErrorsAreFixed() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickSave()
                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")

                assertBannerIsNotDisplayed()
            }
        }

    @Test
    fun testBannerCountFollowsFieldErrors() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickSave()
                typeName("GitHub")

                assertBannerBodyContains("One field needs fixing.")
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

                assertSummaryContains("TOTP · SHA-1 · 6 digits · 30 s")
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

                assertSummaryContains("HOTP · SHA-256 · 8 digits")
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

                otpDb.insertFailure = IllegalStateException("disk full")
                typeName("GitHub")
                typeSecret("JBSWY3DPFQQHO33SNRSCC")
                clickSave()

                assertBannerIsDisplayed()
                assertBannerBodyContains("Something went wrong.")
            }
        }
}
