package by.overpas.mauth.eval

import kotlinx.cinterop.ExperimentalForeignApi
import platform.posix.fflush
import platform.posix.stdout

@OptIn(ExperimentalForeignApi::class)
internal actual fun printLine(message: String) {
    println(message)
    fflush(stdout)
}
