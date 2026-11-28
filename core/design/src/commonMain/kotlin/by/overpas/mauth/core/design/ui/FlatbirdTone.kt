package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import by.overpas.mauth.core.design.theme.FlatbirdTheme

enum class FlatbirdTone {

    Default,
    Secondary,
    Muted,
    Ember,
    Error,
    Warning,
    Info,
    Inverse,
    OnError,
}

@Composable
@ReadOnlyComposable
internal fun FlatbirdTone.color(): Color =
    when (this) {
        FlatbirdTone.Default -> FlatbirdTheme.colors.ink
        FlatbirdTone.Secondary -> FlatbirdTheme.colors.inkSecondary
        FlatbirdTone.Muted -> FlatbirdTheme.colors.inkMuted
        FlatbirdTone.Ember -> FlatbirdTheme.colors.ember
        FlatbirdTone.Error -> FlatbirdTheme.colors.error
        FlatbirdTone.Warning -> FlatbirdTheme.colors.warning
        FlatbirdTone.Info -> FlatbirdTheme.colors.info
        FlatbirdTone.Inverse -> FlatbirdTheme.colors.inkInverse
        FlatbirdTone.OnError -> FlatbirdTheme.colors.onError
    }
