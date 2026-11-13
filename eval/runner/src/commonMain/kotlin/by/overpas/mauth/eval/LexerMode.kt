package by.overpas.mauth.eval

private val QUOTES = setOf('\'', '"')

private val SEPARATORS = setOf(';', '|', '&', '\n')

internal sealed interface LexerMode {

    fun read(
        char: Char,
        next: Char?,
        tokens: ShellTokens,
    ): ShellLexer

    object Plain : LexerMode {

        override fun read(
            char: Char,
            next: Char?,
            tokens: ShellTokens,
        ): ShellLexer =
            when {
                char in QUOTES -> ShellLexer(Quoted(char), tokens.startWord())

                char == '$' && next == '(' -> ShellLexer(
                    Substitution(depth = 0),
                    tokens.append(char),
                )

                char == '\\' -> ShellLexer(Escaped(after = this), tokens.startWord())

                char == '&' && tokens.wordEndsWith(">") -> ShellLexer(this, tokens.append(char))

                char in SEPARATORS -> ShellLexer(this, tokens.endSegment())

                char.isWhitespace() -> ShellLexer(this, tokens.endWord())

                else -> ShellLexer(this, tokens.append(char))
            }
    }

    class Quoted(private val quote: Char) : LexerMode {

        override fun read(
            char: Char,
            next: Char?,
            tokens: ShellTokens,
        ): ShellLexer =
            when (char) {
                quote -> ShellLexer(Plain, tokens)
                '\\' if quote == '"' && next != null -> ShellLexer(Escaped(after = this), tokens)
                else -> ShellLexer(this, tokens.append(char))
            }
    }

    class Substitution(private val depth: Int) : LexerMode {

        override fun read(
            char: Char,
            next: Char?,
            tokens: ShellTokens,
        ): ShellLexer {
            val depthAfter = when (char) {
                '(' -> depth + 1
                ')' -> depth - 1
                else -> depth
            }
            return ShellLexer(
                if (depthAfter > 0) Substitution(depthAfter) else Plain,
                tokens.append(char),
            )
        }
    }

    class Escaped(private val after: LexerMode) : LexerMode {

        override fun read(
            char: Char,
            next: Char?,
            tokens: ShellTokens,
        ): ShellLexer =
            ShellLexer(after, tokens.appendEscaped(char))
    }
}
