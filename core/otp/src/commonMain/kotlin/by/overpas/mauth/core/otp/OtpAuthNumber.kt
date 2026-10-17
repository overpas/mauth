package by.overpas.mauth.core.otp

internal fun String?.toBoundedNumber(
    default: Long,
    range: LongRange,
): Long? =
    if (this == null) default else trim().toLongOrNull()?.takeIf { it in range }
