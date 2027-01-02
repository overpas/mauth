package by.overpas.mauth

import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import by.overpas.mauth.core.design.ic_app_icon
import by.overpas.mauth.core.platform.di.JvmPlatformGraph
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.app_name
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.decompose.extensions.compose.lifecycle.LifecycleController
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.io.File
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import javax.swing.SwingUtilities
import by.overpas.mauth.core.design.Res as DesignRes

fun main() {
    val lifecycle = LifecycleRegistry()
    val backDispatcher = BackDispatcher()
    val platformApi = createGraphFactory<JvmPlatformGraph.Factory>()
        .create(
            properties = System.getProperties(),
            savedStateFile = File("saved_state.dat"),
        )
    val appEntryPoint = platformApi.createAppEntryPoint()
    val workScope = CoroutineScope(appEntryPoint.computationDispatcher)
    workScope.launch { appEntryPoint.workScheduler.runWith(lifecycle) }
    val rootComponent = runOnUiThread {
        appEntryPoint.createRootComponent(
            lifecycle = lifecycle,
            stateKeeper = platformApi.stateSaver,
            backHandler = backDispatcher,
        )
    }.getOrThrow()
    application {
        val windowState = rememberWindowState()
        Window(
            onCloseRequest = {
                platformApi.stateSaver()
                exitApplication()
            },
            state = windowState,
            title = stringResource(Res.string.app_name),
            icon = painterResource(DesignRes.drawable.ic_app_icon),
        ) {
            LifecycleController(
                lifecycleRegistry = lifecycle,
                windowState = windowState,
                windowInfo = LocalWindowInfo.current,
            )
            EscapeAsBack(backDispatcher = backDispatcher) {
                App(
                    rootComponent = rootComponent,
                )
            }
        }
    }
}

// Anything the block throws on the event dispatch thread has to reach the caller, errors included.
internal fun <T> runOnUiThread(block: () -> T): Result<T> {
    if (SwingUtilities.isEventDispatchThread()) {
        return runCatching(block)
    }
    val task = FutureTask(block)
    SwingUtilities.invokeAndWait(task)
    return try {
        Result.success(task.get())
    } catch (e: ExecutionException) {
        Result.failure(e.cause ?: e)
    }
}
