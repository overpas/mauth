package by.overpas.mauth.feature.add.manual.ui

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlin.time.Duration

object AddManualTags {

    private const val TAG_PREFIX = "add-manual"

    const val ROOT_CONTAINER = "$TAG_PREFIX-root-container"

    const val BACK_BUTTON = "$TAG_PREFIX-back-button"

    const val BANNER = "$TAG_PREFIX-banner"
    const val BANNER_TITLE = "$TAG_PREFIX-banner-title"
    const val BANNER_BODY = "$TAG_PREFIX-banner-body"

    const val NAME_FIELD = "$TAG_PREFIX-name-field"
    const val NAME_FIELD_ERROR = "$TAG_PREFIX-name-field-error"
    const val ISSUER_FIELD = "$TAG_PREFIX-issuer-field"
    const val SECRET_FIELD = "$TAG_PREFIX-secret-field"
    const val SECRET_FIELD_ERROR = "$TAG_PREFIX-secret-field-error"
    const val SECRET_REVEAL_BUTTON = "$TAG_PREFIX-secret-reveal-button"
    const val NOTE_FIELD = "$TAG_PREFIX-note-field"

    const val ADDITIONAL_PROPERTIES_LABEL = "$TAG_PREFIX-additional-properties-label"

    const val PERIOD_FIELD = "$TAG_PREFIX-period-field"

    const val COUNTER_FIELD = "$TAG_PREFIX-counter-field"
    const val COUNTER_FIELD_ERROR = "$TAG_PREFIX-counter-field-error"

    const val DIGITS_FIELD = "$TAG_PREFIX-digits-field"

    const val TYPE_OPTION_HOTP = "$TAG_PREFIX-type-option-HOTP"

    const val SAVE_BUTTON = "$TAG_PREFIX-save-button"

    fun typeOption(type: OtpType) =
        "$TAG_PREFIX-type-option-${type.name}"

    fun hashingAlgorithmOption(hashingAlgorithm: HashingAlgorithm) =
        "$TAG_PREFIX-hashing-algorithm-option-${hashingAlgorithm.name}"

    fun periodMenuItem(period: Duration) =
        "$TAG_PREFIX-period-menu-item-${period.inWholeSeconds}"

    fun digitsMenuItem(digits: Int) =
        "$TAG_PREFIX-digits-menu-item-$digits"
}
