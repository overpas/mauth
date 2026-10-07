package by.overpas.mauth.eval

internal class CommandSubstitution(
    private val buffer: TokenBuffer,
    private val cursor: TextCursor,
) {

    private var depth = 0

    val isOpen: Boolean
        get() = depth > 0

    fun start() {
        buffer.append('$')
        buffer.append('(')
        depth = 1
        cursor.advance()
    }

    fun read(char: Char) {
        buffer.append(char)
        when (char) {
            '(' -> depth++
            ')' -> depth--
        }
    }
}
