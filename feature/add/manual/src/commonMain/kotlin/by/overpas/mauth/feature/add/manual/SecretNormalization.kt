package by.overpas.mauth.feature.add.manual

internal fun String.normalizeSecret(): String =
    filterNot(Char::isWhitespace).uppercase()
