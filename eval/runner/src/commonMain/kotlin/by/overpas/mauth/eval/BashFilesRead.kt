package by.overpas.mauth.eval

private const val CD_COMMAND = "cd"
private const val FOR_COMMAND = "for"
private const val IN_KEYWORD = "in"
private const val SED_COMMAND = "sed"

private val READ_COMMANDS = setOf("cat", "head", "tail", SED_COMMAND)

private val VALUE_OPTIONS = mapOf(
    "head" to setOf("-n", "-c"),
    "tail" to setOf("-n", "-c"),
    SED_COMMAND to setOf("-e", "-f"),
)

private val SED_SCRIPT_OPTIONS = setOf("-e", "-f")

private val LEADING_KEYWORDS = setOf("do", "then", "else", "{", "(", "!")

private val HEREDOC = Regex("""(?<!<)<<(?!<)-?\s*(['"]?)([A-Za-z_]\w*)\1""")

private val REDIRECT_WITH_TARGET = Regex("""\d*(>>?|<<?-?)""")

private val REDIRECT = Regex("""^\d*[<>]""")

private val VARIABLE = Regex("""\$\{?(\w+)}?""")

private val BRACE = Regex("""(?<!\$)\{([^{}]*,[^{}]*)}""")

private val ASSIGNMENT = Regex("""([A-Za-z_]\w*)=(.*)""")

private val NON_LITERAL = Regex("""[$*?\[~`(]""")

private class BashSession(worktree: String) {

    private var cwd: String? = worktree

    val filesRead = mutableListOf<String>()

    fun run(command: String) {
        val variables = mutableMapOf<String, List<String>>()
        command.withoutHeredocBodies()
            .segments()
            .map { words -> words.dropWhile { it in LEADING_KEYWORDS }.withoutAssignments(variables) }
            .filter { words -> words.isNotEmpty() }
            .forEach { words -> run(name = words.first(), args = words.drop(1), variables = variables) }
    }

    private fun run(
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
): List<String> =
    BashSession(worktree)
        .apply { commands.forEach(::run) }
        .filesRead
        .distinct()

private fun List<String>.withoutAssignments(variables: MutableMap<String, List<String>>): List<String> =
    dropWhile { word ->
        ASSIGNMENT.matchEntire(word)
            ?.also { match -> variables[match.groupValues[1]] = match.groupValues[2].expand(variables) } != null
    }

private fun String.withBracesExpanded(): List<String> =
    BRACE.find(this)
        ?.let { match ->
            match.groupValues[1]
                .split(",")
                .flatMap { alternative -> replaceRange(match.range, alternative).withBracesExpanded() }
        }
        ?: listOf(this)

private fun String.expand(variables: Map<String, List<String>>): List<String> =
    VARIABLE.find(this)
        ?.let { match ->
            variables[match.groupValues[1]]
                .orEmpty()
                .flatMap { value -> replaceRange(match.range, value).expand(variables) }
        }
        ?: listOf(this)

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

private fun fileOperands(
    command: String,
    args: List<String>,
): List<String> {
    val options = mutableListOf<String>()
    val operands = mutableListOf<String>()
    val valueOptions = VALUE_OPTIONS[command].orEmpty()
    var index = 0
    while (index < args.size) {
        val arg = args[index]
        when {
            REDIRECT_WITH_TARGET.matches(arg) -> {
                index++
            }

            arg.startsWith("-") && arg.length > 1 -> {
                options += arg
                if (arg in valueOptions) index++
            }

            !REDIRECT.containsMatchIn(arg) -> {
                operands += arg
            }
        }
        index++
    }
    return when {
        command != SED_COMMAND -> operands
        options.any { it.startsWith("-i") || it == "--in-place" } -> emptyList()
        options.any { it in SED_SCRIPT_OPTIONS } -> operands
        else -> operands.drop(1)
    }
}

private fun String.withoutHeredocBodies(): String {
    val lines = mutableListOf<String>()
    val terminators = ArrayDeque<String>()
    lines().forEach { line ->
        if (terminators.isEmpty()) {
            lines += line
            HEREDOC.findAll(line).forEach { match -> terminators += match.groupValues[2] }
        } else if (line.trim() == terminators.first()) {
            terminators.removeFirst()
        }
    }
    return lines.joinToString("\n")
}
