package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FabMenuTest : ComposeUiTestBase() {

    @Test
    fun buttonShowsTheLabelWhenClosedAndExtended() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = false,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasText("Add account").assertIsDisplayed()
        }

    @Test
    fun itemsDoNotExistWhenClosed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = false,
                        isExtended = true,
                        items = listOf(
                            FabMenuItem(
                                label = "Scan QR code",
                                icon = Res.drawable.ic_qr_code,
                                tag = "scan",
                                onSelect = {},
                            ),
                        ),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("scan").assertDoesNotExist()
        }

    @Test
    fun scrimDoesNotExistWhenClosed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = false,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("scrim").assertDoesNotExist()
        }

    @Test
    fun itemsAreDisplayedWhenOpen() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = true,
                        isExtended = true,
                        items = listOf(
                            FabMenuItem(
                                label = "Enter manually",
                                icon = Res.drawable.ic_key,
                                tag = "manual",
                                onSelect = {},
                            ),
                            FabMenuItem(
                                label = "Scan QR code",
                                icon = Res.drawable.ic_qr_code,
                                tag = "scan",
                                onSelect = {},
                            ),
                        ),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasText("Scan QR code").assertIsDisplayed()
        }

    @Test
    fun buttonIsNamedAsCloseWhenOpen() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = true,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasContentDescription("Close menu").assertIsDisplayed()
        }

    @Test
    fun buttonClickRequestsOpenWhenClosed() =
        runUltronUiTest {
            val requests = mutableListOf<Boolean>()
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = false,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = { requests += it },
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("button").click()

            assertEquals(listOf(true), requests)
        }

    @Test
    fun buttonClickRequestsCloseWhenOpen() =
        runUltronUiTest {
            val requests = mutableListOf<Boolean>()
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = true,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = { requests += it },
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("button").click()

            assertEquals(listOf(false), requests)
        }

    @Test
    fun scrimClickRequestsClose() =
        runUltronUiTest {
            val requests = mutableListOf<Boolean>()
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = true,
                        isExtended = true,
                        items = emptyList(),
                        onOpenChange = { requests += it },
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("scrim").click()

            assertEquals(listOf(false), requests)
        }

    @Test
    fun itemClickIsReported() =
        runUltronUiTest {
            val selections = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = true,
                        isExtended = true,
                        items = listOf(
                            FabMenuItem(
                                label = "Scan QR code",
                                icon = Res.drawable.ic_qr_code,
                                tag = "scan",
                                onSelect = { selections += "scan" },
                            ),
                        ),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            hasTestTag("scan").click()

            assertEquals(listOf("scan"), selections)
        }

    @Test
    fun menuLeavesWhenOpenIsTurnedOff() =
        runUltronUiTest {
            val open = mutableStateOf(true)
            setContent {
                FlatbirdTheme {
                    FabMenu(
                        label = "Add account",
                        closeLabel = "Close menu",
                        isOpen = open.value,
                        isExtended = true,
                        items = listOf(
                            FabMenuItem(
                                label = "Scan QR code",
                                icon = Res.drawable.ic_qr_code,
                                tag = "scan",
                                onSelect = {},
                            ),
                        ),
                        onOpenChange = {},
                        buttonTag = "button",
                        scrimTag = "scrim",
                    )
                }
            }

            open.value = false

            hasTestTag("scan").assertDoesNotExist()
        }
}
