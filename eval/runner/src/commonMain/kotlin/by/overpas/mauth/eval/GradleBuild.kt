package by.overpas.mauth.eval

import okio.Path.Companion.toPath

private const val WRAPPER_FILE = "gradlew"

internal class GradleBuild(
    worktree: String,
    private val relativeDir: String,
) {

    val dir = if (relativeDir.isEmpty()) worktree else "$worktree/$relativeDir"

    fun hasWrapper(): Boolean =
        systemFileSystem.exists("$dir/$WRAPPER_FILE".toPath())

    fun file(path: String): String =
        if (relativeDir.isEmpty()) path else path.removePrefix("$relativeDir/")
}
