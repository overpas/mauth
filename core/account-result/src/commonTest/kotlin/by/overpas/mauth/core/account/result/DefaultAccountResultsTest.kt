package by.overpas.mauth.core.account.result

import by.overpas.mauth.core.account.result.handlers.PostResultHandler
import by.overpas.mauth.core.test.collectOnBackground
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAccountResultsTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val executorFactory = AccountResultExecutorFactory(
        mainDispatcher = testDispatcher,
        intentHandlers = mapOf(AccountResultStore.Intent.Post::class to PostResultHandler()),
    )
    private val sut = DefaultAccountResults(
        AccountResultStore.Factory(DefaultStoreFactory(), executorFactory).create(),
    )

    @Test
    fun `a posted result reaches a subscriber once`() =
        runTest(testDispatcher) {
            val expected = listOf<AccountResult>(AccountResult.Added("github-id"))

            val actual = sut.results.collectOnBackground {
                runCurrent()
                sut.post(AccountResult.Added("github-id"))
                runCurrent()
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `a result posted before a subscriber is not replayed`() =
        runTest(testDispatcher) {
            val expected = emptyList<AccountResult>()
            sut.post(AccountResult.Imported(22))

            val actual = sut.results.collectOnBackground {
                runCurrent()
            }

            assertEquals(expected, actual)
        }
}
