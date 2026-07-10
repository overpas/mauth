package by.overpass.mauth.feature.codes

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CodesUi(
    component: CodesComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    CodesContent(
        state = state,
        modifier = modifier,
    )
}

@Composable
private fun CodesContent(
    state: CodesState,
    modifier: Modifier = Modifier,
) {
    Text(
        text = state.code,
        modifier = modifier.testTag("code"),
    )
}
