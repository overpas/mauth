package by.overpas.mauth.eval

private val QUOTES = setOf('\'', '"')

private val SEPARATORS = setOf(';', '|', '&', '\n')

private val HEREDOC = Regex("""(?<!<)<<(?!<)-?\s*(['"]?)([A-Za-z_]\w*)\1""")

private class ShellTokenizer(text: String) {

    private val cursor = TextCursor(text)
    private val buffer = TokenBuffer()
    private val quote = ShellQuote(buffer, cursor)
    private val substitution = CommandSubstitution(buffer, cursor)

    fun segments(): List<List<String>> {
        while (cursor.hasCurrent) {
            read(cursor.current)
            cursor.advance()
        }
        return buffer.segments()
    }

    private fun read(char: Char) {
        when {
            quote.isOpen -> quote.read(char)
            substitution.isOpen -> substitution.read(char)
            char in QUOTES -> quote.start(char)
            char == '$' && cursor.next == '(' -> substitution.start()
            char == '\\' -> buffer.appendEscaped(cursor.takeNext())
            char == '&' && buffer.endsWith(">") -> buffer.append(char)
            char in SEPARATORS -> buffer.endSegment()
            char.isWhitespace() -> buffer.endWord()
            else -> buffer.append(char)
        }
    }
}

internal fun String.segments(): List<List<String>> =
    ShellTokenizer(this).segments()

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
