package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.testTagsAsResourceId
import by.overpas.mauth.ui.RootUi

@Composable
fun App(
    rootComponent: RootComponent,
    modifier: Modifier = Modifier,
) {
    MaterialTheme {
        FlatbirdTheme {
            RootUi(
                component = rootComponent,
                modifier = modifier.testTagsAsResourceId().fillMaxSize(),
            )
        }
    }
}
