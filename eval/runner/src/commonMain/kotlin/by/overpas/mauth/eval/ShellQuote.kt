package by.overpas.mauth.eval

internal class ShellQuote(
    private val buffer: TokenBuffer,
    private val cursor: TextCursor,
) {

    private var openQuote: Char? = null

    val isOpen: Boolean
        get() = openQuote != null

    fun start(char: Char) {
        openQuote = char
        buffer.start()
    }

    fun read(char: Char) {
        when {
            char == openQuote -> openQuote = null
            char == '\\' && openQuote == '"' && cursor.next != null -> buffer.appendEscaped(cursor.takeNext())
            else -> buffer.append(char)
        }
    }
}
