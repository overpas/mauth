package by.overpas.mauth.core.google.url

internal fun Map<String, String>.formEncoded(): String =
    entries.joinToString(
        "&",
    ) { (name, value) -> "${name.percentEncode()}=${value.percentEncode()}" }
