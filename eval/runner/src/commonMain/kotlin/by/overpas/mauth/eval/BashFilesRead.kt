package by.overpas.mauth.eval

private const val CD_COMMAND = "cd"
private const val FOR_COMMAND = "for"
private const val IN_KEYWORD = "in"

private val READ_COMMANDS = setOf("cat", "head", "tail", SED_COMMAND)

private val LEADING_KEYWORDS = setOf("do", "then", "else", "{", "(", "!")

private val NON_LITERAL = Regex("""[$*?\[~`(]""")

private class BashSession(worktree: String) {

    private var cwd: String? = worktree

    val filesRead = mutableListOf<String>()

    fun run(
        name: String,
        args: List<String>,
        variables: MutableMap<String, List<String>>,
    ) {
        when {
            name == CD_COMMAND -> {
                cwd = args.singleOrNull()?.expand(variables)?.singleOrNull()?.let(::resolve)
            }

            name == FOR_COMMAND && args.getOrNull(1) == IN_KEYWORD -> {
                variables[args.first()] = args.drop(2).flatMap { arg -> arg.withBracesExpanded() }
            }

            name in READ_COMMANDS -> {
                filesRead += fileOperands(command = name, args = args)
                    .flatMap { arg -> arg.withBracesExpanded().flatMap { word -> word.expand(variables) } }
                    .mapNotNull(::resolve)
            }
        }
    }

    private fun resolve(path: String): String? =
        path
            .takeUnless { it.isEmpty() || NON_LITERAL.containsMatchIn(it) }
            ?.let { if (it.startsWith("/")) it else cwd?.let { dir -> "$dir/$it" } }
            ?.normalized()
}

internal fun bashFilesRead(
    commands: List<String>,
    worktree: String,
): List<String> {
    val session = BashSession(worktree)
    commands.forEach { command ->
        val variables = mutableMapOf<String, List<String>>()
        command.withoutHeredocBodies()
            .segments()
            .map { words -> words.dropWhile { it in LEADING_KEYWORDS }.withoutAssignments(variables) }
            .filter { words -> words.isNotEmpty() }
            .forEach { words -> session.run(name = words.first(), args = words.drop(1), variables = variables) }
    }
    return session.filesRead.distinct()
}

private fun String.normalized(): String =
    split("/")
        .fold(emptyList<String>()) { parts, part ->
            when (part) {
                "", "." -> parts
                ".." -> parts.dropLast(1)
                else -> parts + part
            }
        }
        .joinToString(separator = "/", prefix = "/")
