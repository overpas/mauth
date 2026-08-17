package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualDependencies
import by.overpas.mauth.feature.add.manual.FakeOtpDb
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddManualUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val otpDb = FakeOtpDb()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(FakeAddManualDependencies(otpDb = otpDb))
    private val componentFactory = graph.componentFactory
    private val component = componentFactory.create(componentContext)

    @Test
    fun testAddManualContentIsDisplayed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertAddManualRootContainerIsDisplayed()
        }
    }

    @Test
    fun testMainFieldsDisplayed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertNameFieldIsDisplayed()
            assertIssuerFieldIsDisplayed()
            assertSecretFieldIsDisplayed()
            assertNoteFieldIsDisplayed()
        }
    }

    @Test
    fun testNameIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("name")

            assertNameEquals("name")
        }
    }

    @Test
    fun testIssuerIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeIssuer("issuer")

            assertIssuerEquals("issuer")
        }
    }

    @Test
    fun testNoteIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeNote("note")

            assertNoteEquals("note")
        }
    }

    @Test
    fun testSecretIsUpdatedAndHidden() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeSecret("JBSWY3DPFQQHO33SNRSCC")

            assertSecretEquals("*********************")
        }
    }

    @Test
    fun testSecretErrorWhenEmptySecretTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeEmptySecret()

            assertSecretErrorIsDisplayed()
        }
    }

    @Test
    fun testSecretErrorWhenInvalidSecretTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeSecret("Hello, World!")

            assertSecretErrorIsDisplayed()
        }
    }

    @Test
    fun testTotpAdditionalFieldsAreDisplayedWhenAdditionalPropertiesClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()

            assertOnlyTotpAdditionalFieldsAreDisplayed()
        }
    }

    @Test
    fun testOnlyHotpAdditionalFieldsAreDisplayedWhenHotpTypeSelected() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()

            assertOnlyHotpAdditionalFieldsAreDisplayed()
        }
    }

    @Test
    fun testTypeMenuCollapsedBeforeTypeFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()

            assertTypeMenuCollapsed()
        }
    }

    @Test
    fun testTypeMenuExpandedWhenTypeFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()

            assertTypeMenuExpanded()
        }
    }

    @Test
    fun testNameErrorWhenEmptyNameTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeEmptyName()

            assertNameErrorIsDisplayed()
        }
    }

    @Test
    fun testNoNameErrorWhenNameTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("GitHub")

            assertNameEquals("GitHub")
            assertNameErrorIsNotDisplayed()
        }
    }

    @Test
    fun testNameErrorIsClearedWhenNameBecomesValid() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeEmptyName()
            assertNameErrorIsDisplayed()
            typeName("GitHub")

            assertNameErrorIsNotDisplayed()
        }
    }

    @Test
    fun testDigitsIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickDigits()
            clickEightDigits()

            assertDigitsEquals("8")
        }
    }

    @Test
    fun testDigitsMenuCollapsedBeforeDigitsFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()

            assertDigitsMenuCollapsed()
        }
    }

    @Test
    fun testDigitsMenuExpandedWhenDigitsFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickDigits()

            assertDigitsMenuExpanded()
        }
    }

    @Test
    fun testDigitsMenuCollapsedWhenDigitsSelected() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickDigits()
            clickEightDigits()

            assertDigitsMenuCollapsed()
        }
    }

    @Test
    fun testPeriodIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickPeriod()
            clickSixtySecondsPeriod()

            assertPeriodEquals("60")
        }
    }

    @Test
    fun testPeriodMenuCollapsedBeforePeriodFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()

            assertPeriodMenuCollapsed()
        }
    }

    @Test
    fun testPeriodMenuExpandedWhenPeriodFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickPeriod()

            assertPeriodMenuExpanded()
        }
    }

    @Test
    fun testPeriodMenuCollapsedWhenPeriodSelected() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickPeriod()
            clickSixtySecondsPeriod()

            assertPeriodMenuCollapsed()
        }
    }

    @Test
    fun testCounterIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("5")

            assertCounterEquals("5")
        }
    }

    @Test
    fun testNoCounterErrorWhenCounterInRangeTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("2147483647")

            assertCounterEquals("2147483647")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterIsNotUpdatedWhenLettersTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("abc")

            assertCounterEquals("0")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterIsNotUpdatedWhenLetterInserted() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            insertIntoCounter("a")

            assertCounterEquals("0")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterIsEmptiedWhenCleared() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            clearCounter()

            assertCounterIsEmpty()
            assertCounterErrorIsDisplayed()
        }
    }

    @Test
    fun testCounterErrorIsClearedWhenDigitTypedAfterClearing() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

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
    fun testCounterIsNotUpdatedWhenMinusTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("-1")

            assertCounterEquals("0")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterIsNotUpdatedWhenDecimalFractionTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("1.5")

            assertCounterEquals("0")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterLeadingZeroesAreAbsorbed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("007")

            assertCounterEquals("7")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterIsUpdatedWhenDigitInsertedBeforeLeadingZero() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            insertIntoCounter("5")

            assertCounterEquals("50")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterZeroIsReplacedWhenDigitAppendedAfterIt() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            insertAtEndOfCounter("5")

            assertCounterEquals("5")
            assertCounterErrorIsNotDisplayed()
        }
    }

    @Test
    fun testCounterErrorWhenCounterTooLargeForIntTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickType()
            clickHotpType()
            typeCounter("2147483648")

            assertCounterErrorIsDisplayed()
            assertCounterErrorMentions("2147483647")
        }
    }

    @Test
    fun testCounterErrorIsClearedWhenCounterBecomesValid() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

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
    fun testSaveButtonIsDisplayed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertSaveButtonIsDisplayed()
        }
    }

    @Test
    fun testSaveButtonIsDisabledOnOpen() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertSaveButtonIsDisabled()
        }
    }

    @Test
    fun testSaveButtonIsDisabledWhenOnlyNameTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("GitHub")

            assertSaveButtonIsDisabled()
        }
    }

    @Test
    fun testSaveButtonIsDisabledWhenInvalidSecretTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("GitHub")
            typeSecret("Hello, World!")

            assertSaveButtonIsDisabled()
        }
    }

    @Test
    fun testSaveButtonIsEnabledWhenNameAndValidSecretTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("GitHub")
            typeSecret("JBSWY3DPFQQHO33SNRSCC")

            assertSaveButtonIsEnabled()
        }
    }

    @Test
    fun testOtpIsSavedWhenSaveButtonClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            typeName("GitHub")
            typeSecret("JBSWY3DPFQQHO33SNRSCC")
            assertSaveButtonIsEnabled()
            clickSave()

            waitUntil { otpDb.otpInfos.size == 1 }
        }
    }

    @Test
    fun testHashingAlgorithmMenuCollapsedBeforeHashingAlgorithmFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()

            assertHashingAlgorithmMenuCollapsed()
        }
    }

    @Test
    fun testHashingAlgorithmMenuExpandedWhenHashingAlgorithmFieldClicked() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickHashingAlgorithm()

            assertHashingAlgorithmMenuExpanded()
        }
    }

    @Test
    fun testHashingAlgorithmMenuCollapsedWhenHashingAlgorithmSelected() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clickHashingAlgorithm()
            clickSha256HashingAlgorithm()

            assertHashingAlgorithmMenuCollapsed()
        }
    }
}
