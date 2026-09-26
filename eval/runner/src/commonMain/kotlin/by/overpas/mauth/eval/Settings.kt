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
    val rules = protectedPaths(project.toPath())
        .flatMap { path -> DENIED_TOOLS.map { tool -> "$tool(/$path)".quoted() } }
        .joinToString(",")
    return """{"permissions":{"deny":[$rules]},"worktree":{"baseRef":"head"}}"""
}

private fun protectedPaths(project: Path): List<String> {
    val claudeDir = project / CLAUDE_DIR
    val projectEntries = systemFileSystem.list(project).filter { it != claudeDir }
    val claudeEntries = systemFileSystem.listOrNull(claudeDir)
        .orEmpty()
        .filter { it.name != WORKTREES_DIR }
    return (projectEntries + claudeEntries).map { path -> path.rule() }
}

private fun Path.rule(): String =
    if (systemFileSystem.metadata(this).isDirectory) "$this/**" else toString()
