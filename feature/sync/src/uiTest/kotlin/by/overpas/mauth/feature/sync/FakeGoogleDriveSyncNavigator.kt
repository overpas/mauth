package by.overpas.mauth.feature.sync

import kotlinx.coroutines.flow.MutableStateFlow

class FakeGoogleDriveSyncNavigator : GoogleDriveSyncNavigator {

    private val closed = MutableStateFlow(false)

    val isCloseCalled: Boolean
        get() = closed.value

    override fun close() {
        closed.value = true
    }
}
