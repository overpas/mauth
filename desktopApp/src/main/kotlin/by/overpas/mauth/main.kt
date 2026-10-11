package by.overpas.mauth

import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import by.overpas.mauth.core.platform.di.JvmPlatformGraph
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.app_name
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.extensions.compose.lifecycle.LifecycleController
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.stringResource
import java.io.File
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import javax.swing.SwingUtilities

fun main() {
    val lifecycle = LifecycleRegistry()
    val platformApi = createGraphFactory<JvmPlatformGraph.Factory>()
        .create(
            properties = System.getProperties(),
            savedStateFile = File("saved_state.dat"),
        )
    val entryPoint = platformApi.createAppEntryPoint()
    val rootComponent = runOnUiThread {
        val componentContext = DefaultComponentContext(
            lifecycle = lifecycle,
            stateKeeper = platformApi.stateSaver,
        )
        val rootEntryPoint = entryPoint.rootEntryPointFactory.create(componentContext)
        rootEntryPoint.rootComponent
    }
    application {
        val windowState = rememberWindowState()
        Window(
            onCloseRequest = {
                platformApi.stateSaver()
                exitApplication()
            },
            state = windowState,
            title = stringResource(Res.string.app_name),
        ) {
            LifecycleController(
                lifecycleRegistry = lifecycle,
                windowState = windowState,
                windowInfo = LocalWindowInfo.current,
            )
            App(
                rootComponent = rootComponent,
            )
        }
    }
}

// Anything the block throws on the event dispatch thread has to reach the caller, errors included.
internal fun <T> runOnUiThread(block: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) {
        return block()
    }
    val task = FutureTask(block)
    SwingUtilities.invokeAndWait(task)
    return try {
        task.get()
    } catch (e: ExecutionException) {
        throw e.cause ?: e
    }
}
