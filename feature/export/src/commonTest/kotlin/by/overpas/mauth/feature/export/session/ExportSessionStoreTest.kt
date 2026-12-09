package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.QrCodeText
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ExportSessionStoreTest {

    private val config = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("AAAAAAAAAA".encodeToByteArray()),
        period = 30.seconds,
    )
    private val alice = ExportAccount(
        id = "a",
        issuer = "Alpha",
        name = "alice",
        config = config,
        isTransferExportable = true,
    )
    private val bob = alice.copy(id = "b", name = "bob")
    private val slow = alice.copy(id = "s", name = "slow", isTransferExportable = false)
    private val sut = ExportSessionStore.reducer

    @Test
    fun `loaded accounts are kept`() {
        val state = State()
        val expected = listOf(alice)

        val actual = sut(state, Message.AccountsLoaded(listOf(alice))).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `loaded exportable accounts are ticked`() {
        val state = State()
        val expected = setOf("a", "b")

        val actual = sut(state, Message.AccountsLoaded(listOf(alice, slow, bob))).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `all loaded accounts are ticked for single codes`() {
        val state = State(way = Way.SingleCodes)
        val expected = setOf("a", "s", "b")

        val actual = sut(state, Message.AccountsLoaded(listOf(alice, slow, bob))).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `ticked account is unticked`() {
        val state = State(
            accounts = listOf(alice, bob),
            tickedIds = setOf("a", "b"),
        )
        val expected = setOf("b")

        val actual = sut(state, Message.TickToggled("a")).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `unticked account is ticked`() {
        val state = State(
            accounts = listOf(alice, bob),
            tickedIds = setOf("b"),
        )
        val expected = setOf("a", "b")

        val actual = sut(state, Message.TickToggled("a")).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `all accounts are unticked when all are ticked`() {
        val state = State(
            accounts = listOf(alice, bob, slow),
            tickedIds = setOf("a", "b"),
        )
        val expected = emptySet<String>()

        val actual = sut(state, Message.AllTickToggled).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `all exportable accounts are ticked when some are unticked`() {
        val state = State(
            accounts = listOf(alice, bob, slow),
            tickedIds = setOf("a"),
        )
        val expected = setOf("a", "b")

        val actual = sut(state, Message.AllTickToggled).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes start at the first code`() {
        val codes = listOf(
            ExportCode.Transfer(QrCodeText("one"), 1),
            ExportCode.Transfer(QrCodeText("two"), 1),
        )
        val state = State(codeIndex = 1)
        val expected = 0

        val actual = sut(state, Message.CodesBuilt(codes)).codeIndex

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes open the codes`() {
        val state = State(step = Step.Choose)
        val message = Message.CodesBuilt(listOf(ExportCode.Transfer(QrCodeText("one"), 1)))
        val expected = Step.Codes

        val actual = sut(state, message).step

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes close the warning`() {
        val state = State(isWarningShown = true)
        val isWarningShown = sut(
            state,
            Message.CodesBuilt(listOf(ExportCode.Transfer(QrCodeText("one"), 1))),
        ).isWarningShown

        assertFalse(isWarningShown)
    }

    @Test
    fun `step changes`() {
        val state = State()
        val expected = Step.Choose

        val actual = sut(state, Message.StepChanged(Step.Choose)).step

        assertEquals(expected, actual)
    }

    @Test
    fun `warning opens`() {
        val state = State()
        val isWarningShown = sut(state, Message.WarningOpened).isWarningShown

        assertTrue(isWarningShown)
    }

    @Test
    fun `warning closes`() {
        val state = State(isWarningShown = true)
        val isWarningShown = sut(state, Message.WarningClosed).isWarningShown

        assertFalse(isWarningShown)
    }

    @Test
    fun `code index moves`() {
        val state = State(
            codes = listOf(
                ExportCode.Transfer(QrCodeText("one"), 1),
                ExportCode.Transfer(QrCodeText("two"), 1),
            ),
        )
        val expected = 1

        val actual = sut(state, Message.CodeMoved(1)).codeIndex

        assertEquals(expected, actual)
    }

    @Test
    fun `chosen way is kept and the choice opens`() {
        val state = State(accounts = listOf(alice, slow))
        val expected = Way.SingleCodes to Step.Choose

        val actual = sut(state, Message.WayChosen(Way.SingleCodes)).let { it.way to it.step }

        assertEquals(expected, actual)
    }

    @Test
    fun `single codes tick every account`() {
        val state = State(accounts = listOf(alice, slow, bob), tickedIds = setOf("a"))
        val expected = setOf("a", "s", "b")

        val actual = sut(state, Message.WayChosen(Way.SingleCodes)).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `transfer codes tick only the exportable accounts`() {
        val state = State(
            accounts = listOf(alice, slow, bob),
            tickedIds = setOf("a", "s", "b"),
            way = Way.SingleCodes,
        )
        val expected = setOf("a", "b")

        val actual = sut(state, Message.WayChosen(Way.TransferCodes)).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `tick all in single codes ticks every account`() {
        val state = State(
            accounts = listOf(alice, slow, bob),
            tickedIds = emptySet(),
            way = Way.SingleCodes,
        )
        val expected = setOf("a", "s", "b")

        val actual = sut(state, Message.AllTickToggled).tickedIds

        assertEquals(expected, actual)
    }
}
