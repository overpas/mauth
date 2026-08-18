package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.otp.OtpComponent
import by.overpas.mauth.feature.otp.OtpState

@Composable
fun OtpUi(
    component: OtpComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    OtpContent(
        state = state,
        modifier = modifier,
    )
}

@Composable
private fun OtpContent(
    state: OtpState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
    ) {
        Text(
            text = state.otp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .testTag(OtpTags.OTP_TEXT),
        )
    }
}
