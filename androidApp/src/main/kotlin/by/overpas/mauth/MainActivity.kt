package by.overpas.mauth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.platform.di.AndroidPlatformApiGraph
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.decompose.defaultComponentContext
import dev.zacsweers.metro.createGraphFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val entryPoint = createAppEntryPoint(
            componentContext = defaultComponentContext(),
            platformApi = createGraphFactory<AndroidPlatformApiGraph.Factory>()
                .create(applicationContext),
        )
        setContent {
            App(
                rootComponent = entryPoint.rootComponent,
            )
        }
    }
}
