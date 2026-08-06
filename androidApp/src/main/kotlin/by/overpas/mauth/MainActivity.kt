package by.overpas.mauth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import by.overpas.mauth.App.Companion.appEntryPoint
import com.arkivanov.decompose.defaultComponentContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val rootComponent = appEntryPoint.rootComponentFactory
            .create(defaultComponentContext())
        setContent {
            App(
                rootComponent = rootComponent,
            )
        }
    }
}
