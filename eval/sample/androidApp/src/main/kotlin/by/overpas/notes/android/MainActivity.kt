package by.overpas.notes.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import by.overpas.notes.App
import by.overpas.notes.android.NotesApplication.Companion.appEntryPoint
import com.arkivanov.decompose.defaultComponentContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val rootComponent = appEntryPoint.rootEntryPointFactory
            .create(defaultComponentContext())
            .rootComponent
        setContent {
            App(
                rootComponent = rootComponent,
            )
        }
    }
}
