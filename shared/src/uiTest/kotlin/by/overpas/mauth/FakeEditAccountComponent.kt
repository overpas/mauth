package by.overpas.mauth

import by.overpas.mauth.feature.edit.EditAccountComponent
import by.overpas.mauth.feature.edit.EditAccountNavigator
import by.overpas.mauth.feature.edit.EditAccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeEditAccountComponent(private val navigator: EditAccountNavigator) :
    EditAccountComponent {

    override val state: StateFlow<EditAccountState> = MutableStateFlow(EditAccountState())

    override fun onNameChanged(name: String) =
        Unit

    override fun onIssuerChanged(issuer: String) =
        Unit

    override fun onNoteChanged(note: String) =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onBackClick() {
        navigator.navigateBack()
    }
}
