package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualAppDependencies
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
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(otpDb = otpDb),
            rootDependencies = FakeAddManualRootDependencies(),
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

                assertSecretEquals("*********************")
            }
        }

    @Test
    fun testSecretErrorWhenEmptySecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeEmptySecret()

                assertSecretErrorIsDisplayed()
            }
        }

    @Test
    fun testSecretErrorWhenInvalidSecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("Hello, World!")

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
                clickType()
                clickHotpType()

                assertOnlyHotpAdditionalFieldsAreDisplayed()
            }
        }

    @Test
    fun testTypeMenuCollapsedBeforeTypeFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertTypeMenuCollapsed()
            }
        }

    @Test
    fun testTypeMenuExpandedWhenTypeFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickType()

                assertTypeMenuExpanded()
            }
        }

    @Test
    fun testNameErrorWhenEmptyNameTyped() =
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
                clickType()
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
                clickType()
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
                clickType()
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
                clickType()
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
                clickType()
                clickHotpType()
                clearCounter()

                assertCounterIsEmpty()
                assertCounterErrorIsDisplayed()
            }
        }

    @Test
    fun testCounterErrorIsClearedWhenDigitTypedAfterClearing() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickType()
                clickHotpType()
                clearCounter()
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
                clickType()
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
                clickType()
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
                clickType()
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
                clickType()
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
                clickType()
                clickHotpType()
                insertAtEndOfCounter("5")

                assertCounterEquals("5")
                assertCounterErrorIsNotDisplayed()
            }
        }

    @Test
    fun testCounterErrorWhenCounterTooLargeForIntTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickType()
                clickHotpType()
                typeCounter("2147483648")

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
                clickType()
                clickHotpType()
                typeCounter("2147483648")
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
    fun testSaveButtonIsDisabledOnOpen() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                assertSaveButtonIsDisabled()
            }
        }

    @Test
    fun testSaveButtonIsDisabledWhenOnlyNameTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")

                assertSaveButtonIsDisabled()
            }
        }

    @Test
    fun testSaveButtonIsDisabledWhenInvalidSecretTyped() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeName("GitHub")
                typeSecret("Hello, World!")

                assertSaveButtonIsDisabled()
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
                assertSaveButtonIsEnabled()
                clickSave()

                waitUntil { otpDb.otpInfos.size == 1 }
            }
        }

    @Test
    fun testHashingAlgorithmMenuCollapsedBeforeHashingAlgorithmFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()

                assertHashingAlgorithmMenuCollapsed()
            }
        }

    @Test
    fun testHashingAlgorithmMenuExpandedWhenHashingAlgorithmFieldClicked() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHashingAlgorithm()

                assertHashingAlgorithmMenuExpanded()
            }
        }

    @Test
    fun testHashingAlgorithmMenuCollapsedWhenHashingAlgorithmSelected() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                clickAdditionalProperties()
                clickHashingAlgorithm()
                clickSha256HashingAlgorithm()

                assertHashingAlgorithmMenuCollapsed()
            }
        }
}
