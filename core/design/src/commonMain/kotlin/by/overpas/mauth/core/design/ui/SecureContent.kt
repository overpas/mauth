package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
fun SecureContent(
    modifier: Modifier = Modifier,
    cover: @Composable () -> Unit = { SecureCover() },
    content: @Composable () -> Unit,
) {
    val windowSecurity = rememberWindowSecurity()
    DisposableEffect(windowSecurity) {
        windowSecurity?.secure()
        onDispose { windowSecurity?.release() }
    }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    Box(modifier = modifier) {
        if (lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            content()
        } else {
            cover()
        }
    }
}

@Composable
fun SecureCover(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(FlatbirdTheme.shapes.large)
            .background(FlatbirdTheme.colors.surfaceSunken),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdIcon(
            icon = DesignRes.drawable.ic_lock,
            size = Dimens.iconLarge,
        )
    }
}
