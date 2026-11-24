package by.overpas.mauth.core.google.url

internal fun String.queryParameters(): Map<String, String> =
    substringAfter('?', "")
        .substringBefore('#')
        .split('&')
        .filter(String::isNotEmpty)
        .associate { pair ->
            pair.substringBefore(
                '=',
            ).percentDecode() to pair.substringAfter('=', "").percentDecode()
        }
