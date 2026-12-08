package by.overpas.mauth.e2e

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import by.overpas.mauth.App
import by.overpas.mauth.EscapeAsBack
import by.overpas.mauth.core.platform.di.JvmPlatformGraph
import by.overpas.mauth.createRootComponent
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.nio.file.Path
import java.util.Properties

private const val DATA_DIR_PROPERTY = "mauth.data.dir"
private const val SAVED_STATE_FILE_NAME = "saved_state.dat"

@Composable
fun DesktopApp(
    appDataDir: Path,
    ioDispatcher: CoroutineDispatcher,
) {
    val backDispatcher = remember(appDataDir) { BackDispatcher() }
    val lifecycle = remember(appDataDir) { LifecycleRegistry() }
    DisposableEffect(lifecycle) {
        onDispose { lifecycle.destroy() }
    }
    val platformApi = remember(appDataDir) {
        val properties = Properties().apply {
            putAll(System.getProperties())
            setProperty(DATA_DIR_PROPERTY, appDataDir.toString())
        }
        createGraphFactory<JvmPlatformGraph.Factory>()
            .create(
                properties = properties,
                savedStateFile = appDataDir.resolve(SAVED_STATE_FILE_NAME).toFile(),
            )
    }
    val appEntryPoint = remember(platformApi) {
        platformApi.createAppEntryPoint(ioDispatcher = ioDispatcher)
    }
    val rootComponent = remember(appEntryPoint) {
        appEntryPoint
            .createRootComponent(
                lifecycle = lifecycle,
                stateKeeper = platformApi.stateSaver,
                backHandler = backDispatcher,
            )
            .also { lifecycle.resume() }
    }
    LaunchedEffect(appEntryPoint) {
        withContext(appEntryPoint.computationDispatcher) {
            appEntryPoint.workScheduler.runWith(lifecycle)
        }
    }
    EscapeAsBack(backDispatcher = backDispatcher) {
        App(rootComponent = rootComponent)
    }
}
