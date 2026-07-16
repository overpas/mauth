package by.overpass.mauth.feature.otp

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CodesUi(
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
    Text(
        text = state.code,
        modifier = modifier.testTag("otp"),
    )
}
