import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.cinterop.toKString
import platform.posix.fgets
import platform.posix.pclose
import platform.posix.popen

@OptIn(ExperimentalForeignApi::class)
actual fun String.exec(trim: Boolean, redirectStderr: Boolean): String {
    val commandToExecute = if (redirectStderr) "$this 2>&1" else this
    val fp = popen(commandToExecute, "r") ?: error("Failed to run command: $this")
    val stdout = buildString {
        val buffer = ByteArray(4096)
        while (true) {
            val input = fgets(buffer.refTo(0), buffer.size, fp) ?: break
            append(input.toKString())
        }
    }
    val status = pclose(fp)
    if (status != 0) {
        error("Command `$this` failed with status $status${if (redirectStderr) ": $stdout" else ""}")
    }
    return if (trim) stdout.trim() else stdout
}
