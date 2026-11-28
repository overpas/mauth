package by.overpas.mauth.feature.add.manual

import dev.zacsweers.metro.Inject

@Inject
internal class AddManualValidator(
    private val nameValidator: NameValidator,
    private val secretValidator: SecretValidator,
) {

    fun isValid(
        name: String,
        secret: String,
    ): Boolean =
        nameValidator.validate(name) == null && secretValidator.validate(secret) == null
}
