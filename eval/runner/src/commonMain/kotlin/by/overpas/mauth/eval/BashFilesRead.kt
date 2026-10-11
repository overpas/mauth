package by.overpas.mauth.eval

private val LEADING_KEYWORDS = setOf("do", "then", "else", "{", "(", "!")

internal fun bashFilesRead(
    commands: List<String>,
    worktree: String,
): List<String> =
    commands
        .fold(BashSession(cwd = WorkingDirectory(worktree))) { session, command ->
            command.withoutHeredocBodies()
                .segments()
                .map { words -> words.dropWhile { it in LEADING_KEYWORDS } }
                .fold(session.withoutVariables()) { current, words -> current.run(words) }
        }
        .filesRead
        .distinct()
