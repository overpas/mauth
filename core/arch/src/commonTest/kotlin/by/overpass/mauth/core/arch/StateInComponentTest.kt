package by.overpass.mauth.core.arch

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals

class StateInComponentTest {

    @Test
    fun testStateFlowCreated() = runTest {
        with(DefaultComponentContext(LifecycleRegistry())) {
            val stateFlow = flow {
                emit(1)
            }.stateInComponent(initial = 0)
            val expected = listOf(0, 1)

            backgroundScope.launch {
                val values = mutableListOf<Int>()
                stateFlow.toCollection(values)

                assertContentEquals(expected, values)
            }
        }
    }
}
