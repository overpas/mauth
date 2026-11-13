package by.overpas.mauth.eval

private const val USAGE_MESSAGE =
    "usage: runner --project <dir> --golden-set <file> --repetitions <n> " +
        "[--output <dir>] [--baseline <file>] [--write-baseline] " +
        "[--case <id>] [--keep-branches]\n" +
        "--keep-branches keeps the branches with the code changes of each repetition\n" +
        "--case runs the given case one time and ignores --repetitions and --write-baseline"

internal class UsageException(message: String) : Exception(message)

internal fun usageError(): Nothing =
    throw UsageException(USAGE_MESSAGE)

internal fun unknownCaseError(
    id: String,
    cases: List<Case>,
): Nothing =
    throw UsageException(
        "unknown case: $id\nknown cases: ${cases.joinToString(", ") { it.id }}",
    )

internal fun Array<String>.option(name: String): String? {
    val index = indexOf("--$name")
    if (index < 0) return null
    return getOrNull(index + 1)?.takeUnless { it.startsWith("--") } ?: usageError()
}

internal fun String.toAbsolutePath(workingDir: String): String =
    if (startsWith("/")) this else "$workingDir/$this"
