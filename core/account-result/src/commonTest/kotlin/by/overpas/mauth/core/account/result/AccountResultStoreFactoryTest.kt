package by.overpas.mauth.core.account.result

import by.overpas.mauth.core.account.result.AccountResultStore.Intent
import by.overpas.mauth.core.account.result.AccountResultStore.Label
import by.overpas.mauth.core.test.collectOnBackground
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AccountResultStoreFactoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val sut = AccountResultStore.Factory(DefaultStoreFactory(), testDispatcher).create()

    @Test
    fun `a posted result reaches a subscriber once`() =
        runTest(testDispatcher) {
            val expected = listOf(Label.Posted(AccountResult.Added("github-id")))

            val actual = sut.labels.collectOnBackground {
                runCurrent()
                sut.accept(Intent.Post(AccountResult.Added("github-id")))
                runCurrent()
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `a result posted before a subscriber is not replayed`() =
        runTest(testDispatcher) {
            val expected = emptyList<Label>()
            sut.accept(Intent.Post(AccountResult.Imported(22)))

            val actual = sut.labels.collectOnBackground {
                runCurrent()
            }

            assertEquals(expected, actual)
        }
}
