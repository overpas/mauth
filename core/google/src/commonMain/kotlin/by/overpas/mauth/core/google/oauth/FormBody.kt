package by.overpas.mauth.core.google.oauth

internal fun Map<String, String>.toFormBody(): String =
    entries.joinToString(
        "&",
    ) { (name, value) -> "${name.percentEncode()}=${value.percentEncode()}" }
