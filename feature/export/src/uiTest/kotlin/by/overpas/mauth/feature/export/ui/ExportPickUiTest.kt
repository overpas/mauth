package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_choose_title
import by.overpas.mauth.core.strings.export_pick_close_description
import by.overpas.mauth.core.strings.export_pick_heading
import by.overpas.mauth.core.strings.export_pick_intro
import by.overpas.mauth.core.strings.export_pick_single_description
import by.overpas.mauth.core.strings.export_pick_single_title
import by.overpas.mauth.core.strings.export_pick_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.export.ExportScreenFactory
import by.overpas.mauth.feature.export.FakeExportAppDependencies
import by.overpas.mauth.feature.export.FakeExportFlowDependencies
import by.overpas.mauth.feature.export.FakeExportNavigator
import by.overpas.mauth.feature.export.FakeOtpDb
import by.overpas.mauth.feature.export.di.ExportGraph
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

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ExportPickUiTest : ComposeUiTestBase() {

    private val navigator = FakeExportNavigator()
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())

    @Test
    fun pickShowsTheTitle() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertTitleEquals(getString(Res.string.export_pick_title))
            }
        }

    @Test
    fun pickCloseButtonIsNamedClose() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertCloseDescriptionEquals(
                    getString(Res.string.export_pick_close_description),
                )
            }
        }

    @Test
    fun pickShowsTheIntro() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertIntroEquals(getString(Res.string.export_pick_intro))
            }
        }

    @Test
    fun pickShowsTheHeading() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertHeadingEquals(getString(Res.string.export_pick_heading))
            }
        }

    @Test
    fun pickOffersTheTransferCodes() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertCodesItemContains("Transfer codes")
            }
        }

    @Test
    fun pickDescribesTheTransferCodes() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertCodesItemContains(
                    "QR codes that Google Authenticator and many other apps scan. " +
                        "Many accounts move at once.",
                )
            }
        }

    @Test
    fun pickDescribesTheSingleCodes() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertSingleItemContains(
                    getString(Res.string.export_pick_single_title),
                )
                ExportPickPage.assertSingleItemContains(
                    getString(Res.string.export_pick_single_description),
                )
            }
        }

    @Test
    fun pickShowsTheFileAsComingLater() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.assertFileItemContains("A file of accounts")
                ExportPickPage.assertFileItemContains("Coming later")
            }
        }

    @Test
    fun laterRowDoesNothing() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickFileItem()

                ExportPickPage.assertIsDisplayed()
            }
        }

    @Test
    fun pickCloseButtonClosesTheExport() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCloseButton()

                waitUntil { navigator.closedCount == 1 }

                assertEquals(1, navigator.closedCount)
            }
        }

    @Test
    fun transferCodesItemOpensTheChoice() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()

                ExportChoosePage.assertTitleEquals(getString(Res.string.export_choose_title))
            }
        }

    @Test
    fun singleCodesItemOpensTheChoice() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(emptyList()),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()

                ExportChoosePage.assertTitleEquals(getString(Res.string.export_choose_title))
            }
        }
}
