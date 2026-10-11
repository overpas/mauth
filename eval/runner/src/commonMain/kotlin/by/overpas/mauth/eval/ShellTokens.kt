package by.overpas.mauth.eval

internal class ShellTokens(
    private val word: String? = null,
    private val words: List<String> = emptyList(),
    val segments: List<List<String>> = emptyList(),
) {

    fun startWord(): ShellTokens =
        ShellTokens(word = word.orEmpty(), words = words, segments = segments)

    fun append(char: Char): ShellTokens =
        ShellTokens(word = word.orEmpty() + char, words = words, segments = segments)

    fun appendEscaped(char: Char): ShellTokens =
        if (char == '\n') startWord() else append(char)

    fun wordEndsWith(suffix: String): Boolean =
        word.orEmpty().endsWith(suffix)

    fun endWord(): ShellTokens =
        word?.let { ShellTokens(words = words + it, segments = segments) } ?: this

    fun endSegment(): ShellTokens =
        with(endWord()) {
            if (words.isEmpty()) this else ShellTokens(segments = segments + listOf(words))
        }
}
