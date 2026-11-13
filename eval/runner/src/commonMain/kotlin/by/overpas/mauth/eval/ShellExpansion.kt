package by.overpas.mauth.eval

private val BRACE = Regex("""(?<!\$)\{([^{}]*,[^{}]*)}""")

internal fun String.withBracesExpanded(): List<String> =
    BRACE.find(this)
        ?.let { match ->
            match.groupValues[1]
                .split(",")
                .flatMap { alternative ->
                    replaceRange(
                        match.range,
                        alternative,
                    ).withBracesExpanded()
                }
        }
        ?: listOf(this)
