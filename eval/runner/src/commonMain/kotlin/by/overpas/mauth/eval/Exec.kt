package by.overpas.mauth.eval

expect fun String.exec(
    trim: Boolean = true,
    redirectStderr: Boolean = true,
): ExecResult

internal fun String.execOrThrow(): String {
    val result = exec()
    if (result.status != 0) {
        error("Command `$this` failed with status ${result.status}: ${result.output}")
    }
    return result.output
}

internal fun String.parentDir(): String =
    "dirname ${quoted()}".execOrThrow()

internal fun String.quoted(): String =
    "\"$this\""
