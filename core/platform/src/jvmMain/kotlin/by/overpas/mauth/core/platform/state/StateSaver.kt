package by.overpas.mauth.core.platform.state

import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.File

interface StateSaver : StateKeeperDispatcher {

    operator fun invoke(): Result<Unit>
}

@Inject
@SingleIn(AppScope::class)
internal class FileStateSaver(
    private val file: File,
    private val savedStateFileSerializer: SavedStateFileSerializer,
) : StateSaver,
    StateKeeperDispatcher by StateKeeperDispatcher(savedStateFileSerializer.deserialize(file)) {

    override operator fun invoke(): Result<Unit> =
        runCatching {
            savedStateFileSerializer.serialize(save(), file)
        }
}
