package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.feature.add.manual.di.AddManualScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal interface NameValidator {

    fun validate(name: String): NameError?

    @Inject
    @ContributesBinding(AddManualScope::class)
    class Impl : NameValidator {

        override fun validate(name: String): NameError? {
            return if (name.isBlank()) {
                NameError.Empty
            } else {
                null
            }
        }
    }
}
