package by.overpas.mauth.feature.add.manual

import dev.zacsweers.metro.Inject

@Inject
internal class NameValidator {

    fun validate(name: String): NameError? {
        return if (name.isBlank()) {
            NameError.Empty
        } else {
            null
        }
    }
}
