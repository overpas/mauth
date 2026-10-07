package by.overpas.mauth.eval

private val KOTLIN_EXTENSIONS = listOf(".kt", ".kts")

internal class KotlinChanges(private val worktree: String) {

    fun filesByBuildDir(base: String): Map<String, Set<String>> {
        val result = "git -C ${worktree.quoted()} diff --name-only $base HEAD".exec()
        if (result.status != 0) return emptyMap()
        return result.output.lines()
            .filter { path -> KOTLIN_EXTENSIONS.any(path::endsWith) }
            .mapNotNull { path -> buildOf(path)?.let { build -> build.dir to build.file(path) } }
            .groupBy(keySelector = { it.first }, valueTransform = { it.second })
            .mapValues { (_, files) -> files.toSet() }
    }

    private fun buildOf(path: String): GradleBuild? =
        generateSequence(path.substringBeforeLast("/", "")) { dir ->
            if (dir.isEmpty()) null else dir.substringBeforeLast("/", "")
        }
            .map { dir -> GradleBuild(worktree = worktree, relativeDir = dir) }
            .firstOrNull { build -> build.hasWrapper() }
}
