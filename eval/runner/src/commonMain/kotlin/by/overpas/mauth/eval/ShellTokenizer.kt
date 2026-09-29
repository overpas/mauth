package by.overpas.mauth.eval

private val QUOTES = setOf('\'', '"')

private val SEPARATORS = setOf(';', '|', '&', '\n')

private class ShellTokenizer(private val text: String) {

    private val segments = mutableListOf<List<String>>()
    private val words = mutableListOf<String>()
    private val word = StringBuilder()
    private var isInWord = false
    private var quote: Char? = null
    private var depth = 0
    private var index = 0

    fun segments(): List<List<String>> {
        while (index < text.length) {
            read(text[index])
            index++
        }
        endSegment()
        return segments
    }

    private fun read(char: Char) {
        val openQuote = quote
        when {
            openQuote != null -> readQuoted(char, openQuote)
            depth > 0 -> readSubstitution(char)
            char in QUOTES -> startQuote(char)
            char == '$' && text.getOrNull(index + 1) == '(' -> startSubstitution()
            char == '\\' -> escape()
            char == '&' && word.endsWith(">") -> append(char)
            char in SEPARATORS -> endSegment()
            char.isWhitespace() -> endWord()
            else -> append(char)
        }
    }

    private fun readQuoted(
        char: Char,
        openQuote: Char,
    ) {
        when {
            char == openQuote -> quote = null
            char == '\\' && openQuote == '"' && index + 1 < text.length -> escape()
            else -> word.append(char)
        }
    }

    private fun readSubstitution(char: Char) {
        word.append(char)
        when (char) {
            '(' -> depth++
            ')' -> depth--
        }
    }

    private fun startQuote(char: Char) {
        quote = char
        isInWord = true
    }

    private fun startSubstitution() {
        append('$')
        append('(')
        depth = 1
        index++
    }

    private fun escape() {
        text.getOrNull(index + 1)?.takeIf { it != '\n' }?.let(word::append)
        isInWord = true
        index++
    }

    private fun append(char: Char) {
        word.append(char)
        isInWord = true
    }

    private fun endWord() {
        if (isInWord) {
            words += word.toString()
            word.clear()
            isInWord = false
        }
    }

    private fun endSegment() {
        endWord()
        if (words.isNotEmpty()) {
            segments += words.toList()
            words.clear()
        }
    }
}

internal fun String.segments(): List<List<String>> =
    ShellTokenizer(this).segments()
