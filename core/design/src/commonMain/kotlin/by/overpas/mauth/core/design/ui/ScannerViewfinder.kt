package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun ScannerViewfinder(
    hint: String,
    hintTag: String,
    feed: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    banner: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val colors = FlatbirdTheme.colors
    val windowRadius = Dimens.space3
    Box(modifier = modifier.fillMaxSize().background(colors.surfaceSunken)) {
        feed()
        Canvas(modifier = Modifier.fillMaxSize()) {
            val window = scannerWindow()
            drawScannerScrim(color = colors.scrim, window = window, radius = windowRadius.toPx())
            drawScannerCornerMarks(
                color = colors.ink,
                window = window,
                radius = windowRadius.toPx(),
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(Dimens.scannerWindow))
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                FlatbirdText(
                    text = hint,
                    modifier = Modifier.padding(
                        horizontal = Dimens.space8,
                        vertical = Dimens.space6,
                    ).testTag(hintTag),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(modifier = Modifier.align(Alignment.TopCenter)) {
            topBar()
            banner()
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            bottomBar()
        }
    }
}
