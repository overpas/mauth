package by.overpas.mauth.core.google.oauth.request

import by.overpas.mauth.core.google.percentEncode

internal fun Map<String, String>.formEncoded(): String =
    entries.joinToString(
        "&",
    ) { (name, value) -> "${name.percentEncode()}=${value.percentEncode()}" }
