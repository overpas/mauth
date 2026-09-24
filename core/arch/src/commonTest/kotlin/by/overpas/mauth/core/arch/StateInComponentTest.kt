package by.overpas.mauth.core.arch

import by.overpas.mauth.core.test.collectCurrentOnBackground
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals

@OptIn(ExperimentalCoroutinesApi::class)
class StateInComponentTest {

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state flow created`() =
        runTest {
            with(DefaultComponentContext(LifecycleRegistry())) {
                val sut = flow {
                    emit(1)
                }.stateInComponent(initial = 0)
                val expected = listOf(0, 1)

                val actual = sut.collectCurrentOnBackground()

                assertContentEquals(expected, actual)
            }
        }
}
