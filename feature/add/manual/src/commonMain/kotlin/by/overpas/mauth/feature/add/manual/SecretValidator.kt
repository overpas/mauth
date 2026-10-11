package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.base32DecodeNoPadding
import dev.zacsweers.metro.Inject

@Inject
internal class SecretValidator {

    fun validate(secret: String): SecretError? {
        val normalized = secret.normalizeSecret()
        return if (normalized.isEmpty()) {
            SecretError.Empty
        } else if (runCatching { normalized.base32DecodeNoPadding() }.isSuccess) {
            null
        } else if (normalized.any { char -> char !in BASE32_LETTERS && char !in BASE32_DIGITS }) {
            SecretError.InvalidBase32
        } else {
            SecretError.Incomplete
        }
    }

    private companion object {

        val BASE32_LETTERS = 'A'..'Z'
        val BASE32_DIGITS = '2'..'7'
    }
}
