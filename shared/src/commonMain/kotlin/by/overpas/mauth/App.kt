package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.ui.RootUi

@Composable
fun App(
    rootComponent: RootComponent,
) {
    MaterialTheme {
        RootUi(
            component = rootComponent,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
