package by.overpas.mauth.core.google.url

import by.overpas.mauth.core.kotlinx.text.percentDecoded

internal fun String.queryParameters(): Map<String, String> =
    substringAfter('?', "")
        .substringBefore('#')
        .split('&')
        .filter(String::isNotEmpty)
        .associate { pair ->
            pair.substringBefore('=').percentDecoded(plusAsSpace = true) to
                pair.substringAfter('=', "").percentDecoded(plusAsSpace = true)
        }
