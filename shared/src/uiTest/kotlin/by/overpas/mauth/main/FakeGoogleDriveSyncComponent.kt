package by.overpas.mauth.main

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncNavigator
import by.overpas.mauth.feature.sync.GoogleDriveSyncState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeGoogleDriveSyncComponent(private val navigator: GoogleDriveSyncNavigator) :
    GoogleDriveSyncComponent {

    override val state: StateFlow<GoogleDriveSyncState> = MutableStateFlow(GoogleDriveSyncState())

    override fun onBackClick() {
        navigator.close()
    }

    override fun onSwitchClick() =
        Unit

    override fun onSignInAgainClick() =
        Unit

    override fun onConsentShown() =
        Unit

    override fun onConsentResult(result: Result<AccessToken>) =
        Unit

    override fun onKeepBackupClick() =
        Unit

    override fun onDeleteBackupClick() =
        Unit

    override fun onDeleteConfirmClick() =
        Unit

    override fun onDismiss() =
        Unit
}
