package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.base32DecodeNoPadding
import dev.zacsweers.metro.Inject

@Inject
internal class SecretValidator {

    fun validate(secret: String): SecretError? {
        val normalized = secret.normalizeSecret()
        return if (normalized.isEmpty()) {
            SecretError.Empty
        } else if (runCatching { normalized.base32DecodeNoPadding() }.isFailure) {
            SecretError.InvalidBase32
        } else {
            null
        }
    }
}
