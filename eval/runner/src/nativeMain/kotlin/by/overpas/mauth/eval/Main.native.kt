package by.overpas.mauth.eval

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.cinterop.toKString
import kotlinx.coroutines.runBlocking
import platform.posix.fgets
import platform.posix.pclose
import platform.posix.popen
import kotlin.system.exitProcess

private const val WAIT_STATUS_SIGNAL_MASK = 0x7F
private const val WAIT_STATUS_EXIT_SHIFT = 8
private const val WAIT_STATUS_EXIT_MASK = 0xFF

@OptIn(ExperimentalForeignApi::class)
actual fun String.exec(
    trim: Boolean,
    redirectStderr: Boolean,
): ExecResult {
    val commandToExecute = if (redirectStderr) "$this 2>&1" else this
    val fp = popen(commandToExecute, "r") ?: error("Failed to run command: $this")
    val stdout = buildString {
        val buffer = ByteArray(4096)
        while (true) {
            val input = fgets(buffer.refTo(0), buffer.size, fp) ?: break
            append(input.toKString())
        }
    }
    return ExecResult(
        status = pclose(fp).toExitCode(),
        output = if (trim) stdout.trim() else stdout,
    )
}

private fun Int.toExitCode(): Int =
    if (this and WAIT_STATUS_SIGNAL_MASK == 0) {
        (this shr WAIT_STATUS_EXIT_SHIFT) and WAIT_STATUS_EXIT_MASK
    } else {
        this
    }

fun main(args: Array<String>) {
    exitProcess(runBlocking { args.runEvaluation() })
}
