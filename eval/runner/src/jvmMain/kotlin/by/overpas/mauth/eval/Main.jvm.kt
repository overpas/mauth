package by.overpas.mauth.eval

import kotlinx.coroutines.runBlocking
import kotlin.system.exitProcess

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

fun main(args: Array<String>) {
    val status = runBlocking { args.runEvaluation() }
    exitProcess(status)
}
