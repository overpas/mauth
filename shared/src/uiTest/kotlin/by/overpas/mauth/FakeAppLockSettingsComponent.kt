package by.overpas.mauth

import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.AppLockSettingsNavigator
import by.overpas.mauth.feature.lock.AppLockSettingsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAppLockSettingsComponent(private val navigator: AppLockSettingsNavigator) :
    AppLockSettingsComponent {

    override val state: StateFlow<AppLockSettingsState> = MutableStateFlow(AppLockSettingsState())

    override fun onBackClick() {
        navigator.close()
    }

    override fun onSwitchClick() =
        Unit

    override fun onPromptResult(result: DeviceAuthResult) =
        Unit

    override fun onSetUpScreenLockClick() =
        Unit
}
