package by.overpas.mauth

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import by.overpas.mauth.core.platform.di.JvmPlatformApiGraph
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.statekeeper.SerializableContainer
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import dev.zacsweers.metro.createGraphFactory
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.File
import javax.swing.SwingUtilities

fun main() {
    val lifecycle = LifecycleRegistry()
    val stateKeeper = StateKeeperDispatcher(
        savedState = File("saved_state.dat").readSerializableContainer(),
    )
    val entryPoint = createAppEntryPoint(
        platformApi = createGraphFactory<JvmPlatformApiGraph.Factory>()
            .create(
                properties = System.getProperties(),
            ),
    )
    val rootComponent = runOnUiThread {
        val componentContext = DefaultComponentContext(
            lifecycle = lifecycle,
            stateKeeper = stateKeeper,
        )
        entryPoint.rootComponentFactory.create(context = componentContext)
    }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "mAuth",
        ) {
            App(
                rootComponent = rootComponent,
            )
        }
    }
}

internal fun <T> runOnUiThread(block: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) {
        return block()
    }
    var error: Throwable? = null
    var result: T? = null
    SwingUtilities.invokeAndWait {
        try {
            result = block()
        } catch (e: Throwable) {
            error = e
        }
    }
    error?.also { throw it }
    @Suppress("UNCHECKED_CAST")
    return result as T
}

@OptIn(ExperimentalSerializationApi::class)
fun File.readSerializableContainer(): SerializableContainer? =
    takeIf(File::exists)?.inputStream()?.use { input ->
        try {
            Json.decodeFromStream(SerializableContainer.serializer(), input)
        } catch (e: Exception) {
            null
        }
    }
