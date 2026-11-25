package by.overpas.mauth.feature.sync.ui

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
import by.overpas.mauth.core.google.signin.rememberGoogleConsentLauncher
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_back_description
import by.overpas.mauth.core.strings.sync_intro
import by.overpas.mauth.core.strings.sync_title
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncState
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.ui.card.CardContent
import by.overpas.mauth.feature.sync.ui.delete.DeleteActions
import by.overpas.mauth.feature.sync.ui.delete.DeleteContent
import by.overpas.mauth.feature.sync.ui.turnoff.TurnOffActions
import by.overpas.mauth.feature.sync.ui.turnoff.TurnOffContent
import org.jetbrains.compose.resources.stringResource

@Composable
fun GoogleDriveSyncUi(
    component: GoogleDriveSyncComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val launchConsent = rememberGoogleConsentLauncher(onResult = component::onConsentResult)
    LaunchedEffect(state.signInRequest) {
        state.signInRequest?.let { request ->
            launchConsent(request.loginHint)
            component.onConsentShown()
        }
    }
    val actions = remember(component) {
        GoogleDriveSyncActions(
            onBackClick = component::onBackClick,
            onSwitchClick = component::onSwitchClick,
            onSignInAgainClick = component::onSignInAgainClick,
            turnOff = TurnOffActions(
                onKeepClick = component::onKeepBackupClick,
                onDeleteClick = component::onDeleteBackupClick,
                onDismiss = component::onDismiss,
            ),
            delete = DeleteActions(
                onConfirmClick = component::onDeleteConfirmClick,
                onDismiss = component::onDismiss,
            ),
        )
    }
    GoogleDriveSyncContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
    when (state.turnOffStep) {
        TurnOffStep.ChooseBackupFate -> TurnOffContent(actions = actions.turnOff)

        TurnOffStep.ConfirmDeletion -> DeleteContent(
            isDeleting = state.isDeleting,
            isDeletionFailed = state.isDeletionFailed,
            actions = actions.delete,
        )

        null -> Unit
    }
}

@Composable
private fun GoogleDriveSyncContent(
    state: GoogleDriveSyncState,
    actions: GoogleDriveSyncActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.sync_title),
            backDescription = stringResource(Res.string.sync_back_description),
            onBackClick = actions.onBackClick,
            backTag = GoogleDriveSyncTags.BACK_BUTTON,
            titleTag = GoogleDriveSyncTags.TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space8)
                .testTag(GoogleDriveSyncTags.ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space6),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.sync_intro),
                modifier = Modifier
                    .padding(top = Dimens.space2)
                    .testTag(GoogleDriveSyncTags.INTRO),
                tone = FlatbirdTone.Secondary,
            )
            CardContent(state = state, actions = actions)
        }
    }
}
