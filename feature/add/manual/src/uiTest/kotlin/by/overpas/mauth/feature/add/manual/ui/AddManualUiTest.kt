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

            typeSecret("secret")

            assertSecretEquals("******")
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
}
