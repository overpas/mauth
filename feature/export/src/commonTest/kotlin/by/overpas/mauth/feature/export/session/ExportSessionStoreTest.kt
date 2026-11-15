package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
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
        isExportable = true,
    )
    private val bob = alice.copy(id = "b", name = "bob")
    private val slow = alice.copy(id = "s", name = "slow", isExportable = false)
    private val sut = ExportSessionStore.reducer

    @Test
    fun `loaded accounts are kept`() {
        val state = State(accountsPerCode = 10)
        val expected = listOf(alice)

        val actual = sut(state, Message.AccountsLoaded(listOf(alice))).accounts

        assertEquals(expected, actual)
    }

    @Test
    fun `loaded exportable accounts are ticked`() {
        val state = State(accountsPerCode = 10)
        val expected = setOf("a", "b")

        val actual = sut(state, Message.AccountsLoaded(listOf(alice, slow, bob))).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `ticked account is unticked`() {
        val state = State(
            accountsPerCode = 10,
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
            accountsPerCode = 10,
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
            accountsPerCode = 10,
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
            accountsPerCode = 10,
            accounts = listOf(alice, bob, slow),
            tickedIds = setOf("a"),
        )
        val expected = setOf("a", "b")

        val actual = sut(state, Message.AllTickToggled).tickedIds

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes start at the first code`() {
        val codes = listOf(ExportCode("one", 1), ExportCode("two", 1))
        val state = State(accountsPerCode = 10, codeIndex = 1)
        val expected = 0

        val actual = sut(state, Message.CodesBuilt(codes)).codeIndex

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes open the codes`() {
        val state = State(accountsPerCode = 10, step = Step.Choose)
        val expected = Step.Codes

        val actual = sut(state, Message.CodesBuilt(listOf(ExportCode("one", 1)))).step

        assertEquals(expected, actual)
    }

    @Test
    fun `built codes close the warning`() {
        val state = State(accountsPerCode = 10, isWarningShown = true)
        val isWarningShown = sut(
            state,
            Message.CodesBuilt(listOf(ExportCode("one", 1))),
        ).isWarningShown

        assertFalse(isWarningShown)
    }

    @Test
    fun `step changes`() {
        val state = State(accountsPerCode = 10)
        val expected = Step.Choose

        val actual = sut(state, Message.StepChanged(Step.Choose)).step

        assertEquals(expected, actual)
    }

    @Test
    fun `warning opens`() {
        val state = State(accountsPerCode = 10)
        val isWarningShown = sut(state, Message.WarningOpened).isWarningShown

        assertTrue(isWarningShown)
    }

    @Test
    fun `warning closes`() {
        val state = State(accountsPerCode = 10, isWarningShown = true)
        val isWarningShown = sut(state, Message.WarningClosed).isWarningShown

        assertFalse(isWarningShown)
    }

    @Test
    fun `code index moves`() {
        val state = State(
            accountsPerCode = 10,
            codes = listOf(ExportCode("one", 1), ExportCode("two", 1)),
        )
        val expected = 1

        val actual = sut(state, Message.CodeMoved(1)).codeIndex

        assertEquals(expected, actual)
    }

    @Test
    fun `clearing forgets the accounts and codes`() {
        val state = State(
            accountsPerCode = 10,
            accounts = listOf(alice),
            tickedIds = setOf("a"),
            codes = listOf(ExportCode("one", 1)),
            codeIndex = 0,
        )
        val expected = State(accountsPerCode = 10)

        val actual = sut(state, Message.Cleared)

        assertEquals(expected, actual)
    }
}
