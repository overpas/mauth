package by.overpas.mauth.eval

import kotlin.system.exitProcess

private const val USAGE_MESSAGE =
    "usage: runner --project <dir> --golden-set <file> --repetitions <n> " +
        "[--output <dir>] [--baseline <file>] [--write-baseline] [--case <id>]\n" +
        "--case runs the given case one time and ignores --repetitions and --write-baseline"

internal fun usageError(): Nothing {
    println(USAGE_MESSAGE)
    exitProcess(1)
}

internal fun unknownCaseError(
    id: String,
    cases: List<Case>,
): Nothing {
    println("unknown case: $id")
    println("known cases: ${cases.joinToString(", ") { it.id }}")
    exitProcess(1)
}

internal fun Array<String>.option(name: String): String? {
    val index = indexOf("--$name")
    if (index < 0) return null
    return getOrNull(index + 1)?.takeUnless { it.startsWith("--") } ?: usageError()
}

internal fun String.toAbsolutePath(workingDir: String): String = if (startsWith("/")) this else "$workingDir/$this"
