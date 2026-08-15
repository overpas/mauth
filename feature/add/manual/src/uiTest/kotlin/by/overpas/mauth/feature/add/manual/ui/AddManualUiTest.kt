package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddManualUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(FakeAddManualDependencies())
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
    fun testDigitsIsUpdated() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            typeDigits("8")

            assertDigitsEquals("8")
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
            typePeriod("60")

            assertPeriodEquals("60")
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
    fun testDigitsIsNotUpdatedWhenLettersTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            typeDigits("abc")

            assertDigitsEquals("6")
        }
    }

    @Test
    fun testDigitsIsNotUpdatedWhenLetterInserted() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            insertIntoDigits("a")

            assertDigitsEquals("6")
        }
    }

    @Test
    fun testDigitsIsNotUpdatedWhenCleared() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clearDigits()

            assertDigitsEquals("6")
        }
    }

    @Test
    fun testDigitsIsNotUpdatedWhenNumberTooLargeForIntTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            typeDigits("99999999999")

            assertDigitsEquals("6")
        }
    }

    @Test
    fun testDigitsIsUpdatedAfterRejectedInput() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            typeDigits("abc")
            typeDigits("8")

            assertDigitsEquals("8")
        }
    }

    @Test
    fun testPeriodIsNotUpdatedWhenLettersTyped() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            typePeriod("abc")

            assertPeriodEquals("30")
        }
    }

    @Test
    fun testPeriodIsNotUpdatedWhenCleared() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAdditionalProperties()
            clearPeriod()

            assertPeriodEquals("30")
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
        }
    }

    @Test
    fun testCounterIsNotUpdatedWhenCleared() = runComposeUiTest {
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

            assertCounterEquals("0")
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
