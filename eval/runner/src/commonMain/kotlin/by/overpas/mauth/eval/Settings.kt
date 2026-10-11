package by.overpas.mauth.eval

import okio.Path
import okio.Path.Companion.toPath

private const val CLAUDE_DIR = ".claude"
private const val WORKTREES_DIR = "worktrees"

private val DENIED_TOOLS = listOf(
    "Edit",
    "Write",
    "NotebookEdit",
)

internal fun agentSettings(project: String): String {
    val rules = project.toPath().protectedPaths()
        .flatMap { path -> DENIED_TOOLS.map { tool -> "$tool(/$path)".quoted() } }
        .joinToString(",")
    return """{"permissions":{"deny":[$rules]},"worktree":{"baseRef":"head"}}"""
}

private fun Path.protectedPaths(): List<String> {
    val claudeDir = this / CLAUDE_DIR
    val projectEntries = systemFileSystem.list(this).filter { it != claudeDir }
    val claudeEntries = systemFileSystem.listOrNull(claudeDir)
        .orEmpty()
        .filter { it.name != WORKTREES_DIR }
    return (projectEntries + claudeEntries).map { path ->
        if (systemFileSystem.metadata(path).isDirectory) "$path/**" else path.toString()
    }
}
