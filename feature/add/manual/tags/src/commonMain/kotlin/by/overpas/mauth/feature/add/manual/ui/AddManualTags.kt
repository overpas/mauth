package by.overpas.mauth.feature.add.manual.ui

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlin.time.Duration

object AddManualTags {

    private const val TAG_PREFIX = "add-manual"

    const val ROOT_CONTAINER = "$TAG_PREFIX-root-container"

    const val NAME_FIELD = "$TAG_PREFIX-name-field"
    const val NAME_FIELD_ERROR = "$TAG_PREFIX-name-field-error"
    const val ISSUER_FIELD = "$TAG_PREFIX-issuer-field"
    const val SECRET_FIELD = "$TAG_PREFIX-secret-field"
    const val SECRET_FIELD_ERROR = "$TAG_PREFIX-secret-field-error"
    const val NOTE_FIELD = "$TAG_PREFIX-note-field"

    const val ADDITIONAL_PROPERTIES_LABEL = "$TAG_PREFIX-additional-properties-label"
    const val ADDITIONAL_PROPERTIES_CONTAINER = "$TAG_PREFIX-additional-properties-container"

    const val TYPE_FIELD = "$TAG_PREFIX-type-field"
    const val TYPE_MENU = "$TAG_PREFIX-type-menu"
    const val TYPE_MENU_ITEM_HOTP = "$TAG_PREFIX-type-menu-item-HOTP"

    const val HASHING_ALGORITHM_FIELD = "$TAG_PREFIX-hashing-algorithm-field"
    const val HASHING_ALGORITHM_MENU = "$TAG_PREFIX-hashing-algorithm-menu"

    const val PERIOD_FIELD = "$TAG_PREFIX-period-field"
    const val PERIOD_MENU = "$TAG_PREFIX-period-menu"

    const val COUNTER_FIELD = "$TAG_PREFIX-counter-field"
    const val COUNTER_FIELD_ERROR = "$TAG_PREFIX-counter-field-error"

    const val DIGITS_FIELD = "$TAG_PREFIX-digits-field"
    const val DIGITS_MENU = "$TAG_PREFIX-digits-menu"

    const val SAVE_BUTTON = "$TAG_PREFIX-save-button"

    fun typeMenuItem(type: OtpType) =
        "$TAG_PREFIX-type-menu-item-${type.name}"

    fun hashingAlgorithmMenuItem(hashingAlgorithm: HashingAlgorithm) =
        "$TAG_PREFIX-hashing-algorithm-menu-item-${hashingAlgorithm.name}"

    fun periodMenuItem(period: Duration) =
        "$TAG_PREFIX-period-menu-item-${period.inWholeSeconds}"

    fun digitsMenuItem(digits: Int) =
        "$TAG_PREFIX-digits-menu-item-$digits"
}
