package by.overpas.mauth.eval

private const val CD_COMMAND = "cd"
private const val FOR_COMMAND = "for"
private const val IN_KEYWORD = "in"

private val READ_COMMANDS = setOf("cat", "head", "tail", SED_COMMAND)

private val ASSIGNMENT = Regex("""([A-Za-z_]\w*)=(.*)""")

internal class BashSession(
    private val cwd: WorkingDirectory,
    private val variables: ShellVariables = ShellVariables(),
    val filesRead: List<String> = emptyList(),
) {

    fun withoutVariables(): BashSession =
        BashSession(cwd = cwd, filesRead = filesRead)

    fun run(words: List<String>): BashSession {
        val assignment = words.firstOrNull()?.let(ASSIGNMENT::matchEntire)
        return when {
            assignment != null -> {
                val (name, value) = assignment.destructured
                BashSession(
                    cwd = cwd,
                    variables = variables + (name to variables.expand(value)),
                    filesRead = filesRead,
                ).run(words.drop(1))
            }

            words.isEmpty() -> {
                this
            }

            else -> {
                run(name = words.first(), args = words.drop(1))
            }
        }
    }

    private fun run(
        name: String,
        args: List<String>,
    ): BashSession =
        when (name) {
            CD_COMMAND -> {
                BashSession(
                    cwd = WorkingDirectory(
                        args.singleOrNull()
                            ?.let { arg -> variables.expand(arg).singleOrNull() }
                            ?.let(cwd::resolve),
                    ),
                    variables = variables,
                    filesRead = filesRead,
                )
            }

            FOR_COMMAND if args.getOrNull(1) == IN_KEYWORD -> {
                BashSession(
                    cwd = cwd,
                    variables = variables + (
                        args.first() to args.drop(2).flatMap { arg -> arg.withBracesExpanded() }
                        ),
                    filesRead = filesRead,
                )
            }

            in READ_COMMANDS -> {
                BashSession(
                    cwd = cwd,
                    variables = variables,
                    filesRead = filesRead + args.fileOperands(command = name)
                        .flatMap { arg -> arg.withBracesExpanded().flatMap(variables::expand) }
                        .mapNotNull(cwd::resolve),
                )
            }

            else -> {
                this
            }
        }
}
