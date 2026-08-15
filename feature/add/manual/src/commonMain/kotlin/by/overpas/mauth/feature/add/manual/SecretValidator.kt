package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.feature.add.manual.di.AddManualScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal interface SecretValidator {

    fun validate(secret: String): SecretError?

    @Inject
    @ContributesBinding(AddManualScope::class)
    class Impl : SecretValidator {

        override fun validate(secret: String): SecretError? {
            return if (secret.isBlank()) {
                SecretError.Empty
            } else if (runCatching { secret.base32DecodeNoPadding() }.isFailure) {
                SecretError.InvalidBase32
            } else {
                null
            }
        }
    }
}
