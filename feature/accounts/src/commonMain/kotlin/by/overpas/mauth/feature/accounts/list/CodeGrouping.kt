package by.overpas.mauth.feature.accounts.list

internal fun groupCode(code: String): String {
    val firstGroupLength = code.length / 2
    return if (firstGroupLength == 0) {
        code
    } else {
        "${code.take(firstGroupLength)} ${code.drop(firstGroupLength)}"
    }
}
