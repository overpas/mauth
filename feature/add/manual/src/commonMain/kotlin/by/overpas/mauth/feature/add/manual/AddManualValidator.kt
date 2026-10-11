package by.overpas.mauth.feature.add.manual

import dev.zacsweers.metro.Inject

@Inject
internal class AddManualValidator(
    private val nameValidator: NameValidator,
    private val secretValidator: SecretValidator,
) {

    fun isValid(state: AddManualStore.State): Boolean =
        nameValidator.validate(state.name) == null && secretValidator.validate(state.secret) == null
}
