package by.overpas.mauth.e2e

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import kotlinx.coroutines.asCoroutineDispatcher
import java.nio.file.Path
import java.util.concurrent.Executors

@ExperimentalTestApi
fun runDesktopE2eTest(
    appDataDir: Path,
    block: suspend DesktopComposeUiTest.() -> Unit,
) {
    Executors.newCachedThreadPool().use { ioExecutor ->
        ioExecutor.asCoroutineDispatcher().use { ioDispatcher ->
            runE2eTest(
                content = { DesktopApp(appDataDir, ioDispatcher) },
                block = block,
            )
        }
    }
}
