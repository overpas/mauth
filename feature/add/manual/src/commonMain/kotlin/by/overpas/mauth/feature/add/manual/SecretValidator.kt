package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.base32DecodeNoPadding
import dev.zacsweers.metro.Inject

@Inject
internal class SecretValidator {

    fun validate(secret: String): SecretError? {
        return if (secret.isBlank()) {
            SecretError.Empty
        } else if (runCatching { secret.base32DecodeNoPadding() }.isFailure) {
            SecretError.InvalidBase32
        } else {
            null
        }
    }
}
