package by.overpas.mauth.eval

internal class TextCursor(private val text: String) {

    private var index = 0

    val hasCurrent: Boolean
        get() = index < text.length

    val current: Char
        get() = text[index]

    val next: Char?
        get() = text.getOrNull(index + 1)

    fun advance() {
        index++
    }

    fun takeNext(): Char? {
        index++
        return text.getOrNull(index)
    }
}
