package by.overpas.mauth.core.otp

internal fun String?.toHashingAlgorithm(): HashingAlgorithm? =
    if (this == null) {
        HashingAlgorithm.SHA1
    } else {
        HashingAlgorithm.entries.find { it.name.equals(trim(), ignoreCase = true) }
    }
