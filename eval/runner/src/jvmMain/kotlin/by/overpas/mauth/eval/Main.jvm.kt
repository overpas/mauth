package by.overpas.mauth.eval

actual fun String.exec(
    trim: Boolean,
    redirectStderr: Boolean,
): ExecResult {
    val process = ProcessBuilder("sh", "-c", this)
        .redirectErrorStream(redirectStderr)
        .start()
    val stdout = process.inputStream.bufferedReader().use { it.readText() }
    return ExecResult(
        status = process.waitFor(),
        output = if (trim) stdout.trim() else stdout,
    )
}
