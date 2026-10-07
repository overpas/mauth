package by.overpas.mauth.eval

private val VARIABLE = Regex("""\$\{?(\w+)}?""")

private val BRACE = Regex("""(?<!\$)\{([^{}]*,[^{}]*)}""")

private val ASSIGNMENT = Regex("""([A-Za-z_]\w*)=(.*)""")

internal fun List<String>.withoutAssignments(variables: MutableMap<String, List<String>>): List<String> =
    dropWhile { word ->
        ASSIGNMENT.matchEntire(word)
            ?.also { match -> variables[match.groupValues[1]] = match.groupValues[2].expand(variables) } != null
    }

internal fun String.withBracesExpanded(): List<String> =
    BRACE.find(this)
        ?.let { match ->
            match.groupValues[1]
                .split(",")
                .flatMap { alternative -> replaceRange(match.range, alternative).withBracesExpanded() }
        }
        ?: listOf(this)

internal fun String.expand(variables: Map<String, List<String>>): List<String> =
    VARIABLE.find(this)
        ?.let { match ->
            variables[match.groupValues[1]]
                .orEmpty()
                .flatMap { value -> replaceRange(match.range, value).expand(variables) }
        }
        ?: listOf(this)
