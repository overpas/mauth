package by.overpas.mauth.eval

private val HEREDOC = Regex("""(?<!<)<<(?!<)-?\s*(['"]?)([A-Za-z_]\w*)\1""")

internal fun String.segments(): List<List<String>> =
    indices
        .fold(
            ShellLexer(),
        ) { lexer, index -> lexer.read(char = this[index], next = getOrNull(index + 1)) }
        .segments()

internal fun String.withoutHeredocBodies(): String {
    val lines = mutableListOf<String>()
    val terminators = ArrayDeque<String>()
    lines().forEach { line ->
        if (terminators.isEmpty()) {
            lines += line
            HEREDOC.findAll(line).forEach { match -> terminators += match.groupValues[2] }
        } else if (line.trim() == terminators.first()) {
            terminators.removeFirst()
        }
    }
    return lines.joinToString("\n")
}
