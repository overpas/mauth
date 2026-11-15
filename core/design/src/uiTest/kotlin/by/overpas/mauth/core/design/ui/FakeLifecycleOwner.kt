package by.overpas.mauth.core.design.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

class FakeLifecycleOwner(initialState: Lifecycle.State) : LifecycleOwner {

    override val lifecycle: Lifecycle
        field = LifecycleRegistry.createUnsafe(this)

    init {
        lifecycle.currentState = initialState
    }

    fun moveTo(state: Lifecycle.State) {
        lifecycle.currentState = state
    }
}
