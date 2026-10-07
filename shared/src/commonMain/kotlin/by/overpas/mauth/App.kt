package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.FlatbirdMaterialTheme
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.ui.RootUi

@Composable
fun App(
    rootComponent: RootComponent,
    modifier: Modifier = Modifier,
) {
    FlatbirdTheme {
        FlatbirdMaterialTheme {
            RootUi(
                component = rootComponent,
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}
