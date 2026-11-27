package by.overpas.mauth.feature.lock.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.FlatbirdTopBar
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.rememberDeviceAuthPrompt
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_prompt_confirm_title
import by.overpas.mauth.core.strings.lock_settings_back_description
import by.overpas.mauth.core.strings.lock_settings_intro
import by.overpas.mauth.core.strings.lock_settings_title
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.AppLockSettingsState
import by.overpas.mauth.feature.lock.ui.LockTags
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppLockSettingsUi(
    component: AppLockSettingsComponent,
    modifier: Modifier = Modifier,
    rememberPrompt: @Composable (
        onResult: (DeviceAuthResult) -> Unit,
    ) -> (title: String) -> Unit = { onResult ->
        rememberDeviceAuthPrompt(onResult)
    },
) {
    val state by component.state.collectAsStateWithLifecycle()
    val promptTitle = stringResource(Res.string.lock_prompt_confirm_title)
    val showPrompt = rememberPrompt(component::onPromptResult)
    val isPromptRequested = state.isPromptRequested
    LaunchedEffect(isPromptRequested) {
        if (isPromptRequested) {
            showPrompt(promptTitle)
        }
    }
    val actions = remember(component) {
        AppLockSettingsActions(
            onBackClick = component::onBackClick,
            onSwitchClick = component::onSwitchClick,
            onOpenSettingsClick = component::onSetUpScreenLockClick,
        )
    }
    AppLockSettingsContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
private fun AppLockSettingsContent(
    state: AppLockSettingsState,
    actions: AppLockSettingsActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.lock_settings_title),
            backDescription = stringResource(Res.string.lock_settings_back_description),
            onBackClick = actions.onBackClick,
            backTag = LockTags.SETTINGS_BACK_BUTTON,
            titleTag = LockTags.SETTINGS_TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space8)
                .testTag(LockTags.SETTINGS_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space6),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.lock_settings_intro),
                modifier = Modifier
                    .padding(top = Dimens.space2)
                    .testTag(LockTags.SETTINGS_INTRO),
                tone = FlatbirdTone.Secondary,
            )
            AppLockSettingsCard(state = state, actions = actions)
        }
    }
}
