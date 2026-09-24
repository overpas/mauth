package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
    Column(
        modifier = modifier.testTag(OtpTags.LIST),
    ) {
        state.otps.forEachIndexed { index, otp ->
            Text(
                text = otp.code,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag(OtpTags.code(index)),
            )
        }
    }
}
