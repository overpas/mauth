package by.overpas.mauth.eval

internal class TokenBuffer {

    private val segments = mutableListOf<List<String>>()
    private val words = mutableListOf<String>()
    private val word = StringBuilder()
    private var isInWord = false

    fun start() {
        isInWord = true
    }

    fun append(char: Char) {
        word.append(char)
        isInWord = true
    }

    fun appendEscaped(char: Char?) {
        char?.takeIf { it != '\n' }?.let(word::append)
        isInWord = true
    }

    fun endsWith(suffix: String): Boolean =
        word.endsWith(suffix)

    fun endWord() {
        if (isInWord) {
            words += word.toString()
            word.clear()
            isInWord = false
        }
    }

    fun endSegment() {
        endWord()
        if (words.isNotEmpty()) {
            segments += words.toList()
            words.clear()
        }
    }

    fun segments(): List<List<String>> {
        endSegment()
        return segments
    }
}
