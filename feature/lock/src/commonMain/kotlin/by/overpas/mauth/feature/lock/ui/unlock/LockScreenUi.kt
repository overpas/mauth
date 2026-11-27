package by.overpas.mauth.feature.lock.ui.unlock

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.rememberDeviceAuthPrompt
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.app_name
import by.overpas.mauth.core.strings.lock_prompt_unlock_title
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.lock.LockScreenState
import by.overpas.mauth.feature.lock.ui.LockTags
import org.jetbrains.compose.resources.stringResource

@Composable
fun LockScreenUi(
    component: LockScreenComponent,
    modifier: Modifier = Modifier,
    rememberPrompt: @Composable (
        onResult: (DeviceAuthResult) -> Unit,
    ) -> (title: String) -> Unit = { onResult ->
        rememberDeviceAuthPrompt(onResult)
    },
) {
    val state by component.state.collectAsStateWithLifecycle()
    val promptTitle = stringResource(Res.string.lock_prompt_unlock_title)
    val showPrompt = rememberPrompt(component::onPromptResult)
    val isPromptRequested = state.isPromptRequested
    LaunchedEffect(isPromptRequested) {
        if (isPromptRequested) {
            showPrompt(promptTitle)
        }
    }
    val actions = remember(component) {
        LockScreenActions(
            onUnlockClick = component::onUnlockClick,
            onOpenSettingsClick = component::onOpenSettingsClick,
        )
    }
    LockScreenContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
private fun LockScreenContent(
    state: LockScreenState,
    actions: LockScreenActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier.testTag(LockTags.SCREEN_ROOT_CONTAINER)) {
        if (!state.isChecking) {
            FlatbirdText(
                text = stringResource(Res.string.app_name),
                modifier = Modifier
                    .padding(
                        start = Dimens.space4,
                        top = Dimens.space6,
                        end = Dimens.space4,
                        bottom = Dimens.space3,
                    )
                    .testTag(LockTags.SCREEN_NAME),
                style = FlatbirdTheme.typography.title1,
            )
            LockScreenMessage(
                hasScreenLock = state.hasScreenLock,
                modifier = Modifier.weight(1f),
            )
            LockScreenActionBar(
                hasScreenLock = state.hasScreenLock,
                actions = actions,
            )
        }
    }
}
