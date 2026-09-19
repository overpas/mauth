package by.overpas.mauth.core.platform.state

import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import java.io.File

interface StateSaver : StateKeeperDispatcher {

    fun saveState()
}

internal class FileStateSaver(
    private val file: File,
    private val savedStateFileSerializer: SavedStateFileSerializer,
) : StateSaver,
    StateKeeperDispatcher by StateKeeperDispatcher(savedStateFileSerializer.deserialize(file)) {

    override fun saveState() {
        savedStateFileSerializer.serialize(save(), file)
    }
}
