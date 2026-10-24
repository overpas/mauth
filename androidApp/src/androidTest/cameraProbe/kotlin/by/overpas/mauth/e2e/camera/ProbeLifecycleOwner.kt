package by.overpas.mauth.e2e.camera

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

class ProbeLifecycleOwner : LifecycleOwner {

    override val lifecycle: Lifecycle
        field = LifecycleRegistry(this)

    fun resume() {
        lifecycle.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        lifecycle.currentState = Lifecycle.State.DESTROYED
    }
}
