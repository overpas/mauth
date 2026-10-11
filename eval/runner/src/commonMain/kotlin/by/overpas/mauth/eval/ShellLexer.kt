package by.overpas.mauth.eval

internal class ShellLexer(
    private val mode: LexerMode = LexerMode.Plain,
    private val tokens: ShellTokens = ShellTokens(),
) {

    fun read(
        char: Char,
        next: Char?,
    ): ShellLexer =
        mode.read(char = char, next = next, tokens = tokens)

    fun segments(): List<List<String>> =
        tokens.endSegment().segments
}
