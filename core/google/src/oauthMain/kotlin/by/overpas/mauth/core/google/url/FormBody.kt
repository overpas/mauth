package by.overpas.mauth.core.google.url

import by.overpas.mauth.core.kotlinx.text.percentEncoded

internal fun Map<String, String>.formEncoded(): String =
    entries.joinToString(
        "&",
    ) { (name, value) -> "${name.percentEncoded()}=${value.percentEncoded()}" }
