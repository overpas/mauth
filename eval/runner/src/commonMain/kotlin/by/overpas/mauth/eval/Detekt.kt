package by.overpas.mauth.eval

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import okio.Path.Companion.toPath

private const val SETTINGS_FILE = "settings.gradle.kts"
private const val BASE_WORKTREE_PREFIX = "eval-base-"
private const val INIT_SCRIPT_NAME = "detekt-init.gradle"

private val KOTLIN_EXTENSIONS = listOf(".kt", ".kts")

private val INIT_SCRIPT = """
    allprojects {
        afterEvaluate {
            tasks.configureEach { task ->
                if (task.class.name.startsWith("dev.detekt.gradle.Detekt_")) {
                    task.reports.sarif.required.set(true)
                    task.ignoreFailures.set(true)
                    task.autoCorrect.set(false)
                }
            }
        }
    }
""".trimIndent()

private val json = Json

internal class Detekt(
    private val project: String,
    logDir: String,
) {

    private val initScript = "$logDir/$INIT_SCRIPT_NAME"

    private val baseWorktreesByCommit = mutableMapOf<String, String>()

    private val baseIssuesByBuild = mutableMapOf<Pair<String, String>, Long?>()

    private val baseMutex = Mutex()

    init {
        "mkdir -p ${logDir.quoted()}".execOrThrow()
        systemFileSystem.write(initScript.toPath()) { writeUtf8(INIT_SCRIPT) }
    }

    fun addedIssues(
        worktree: String,
        base: String,
    ): Long? {
        val counts = changedBuilds(worktree, base).map { build ->
            val issues = issues(worktree.dir(build))
            val baseIssues = baseIssues(base, build)
            if (issues == null || baseIssues == null) null else issues - baseIssues
        }
        return if (counts.any { it == null }) null else counts.sumOf { it ?: 0L }
    }

    fun close() {
        baseWorktreesByCommit.values.forEach { path -> removeDetachedWorktree(project, path) }
        baseWorktreesByCommit.clear()
    }

    @Suppress("RunBlockingOutsideMain")
    private fun baseIssues(
        base: String,
        build: String,
    ): Long? =
        runBlocking {
            baseMutex.withLock {
                baseIssuesByBuild.getOrPut(base to build) {
                    val baseWorktree = baseWorktreesByCommit.getOrPut(base) {
                        addDetachedWorktree(
                            project = project,
                            name = "$BASE_WORKTREE_PREFIX${base.take(8)}",
                            base = base,
                        )
                    }
                    if (hasSettings(baseWorktree.dir(build))) issues(baseWorktree.dir(build)) else 0L
                }
            }
        }

    private fun changedBuilds(
        worktree: String,
        base: String,
    ): Set<String> {
        val result = "git -C ${worktree.quoted()} diff --name-only $base HEAD".exec()
        if (result.status != 0) return emptySet()
        return result.output.lines()
            .filter { path -> KOTLIN_EXTENSIONS.any(path::endsWith) }
            .mapNotNull { path -> buildOf(worktree, path) }
            .toSet()
    }

    private fun buildOf(
        worktree: String,
        path: String,
    ): String? =
        generateSequence(path.substringBeforeLast("/", "")) { dir ->
            if (dir.isEmpty()) null else dir.substringBeforeLast("/", "")
        }.firstOrNull { dir -> hasSettings(worktree.dir(dir)) }

    private fun hasSettings(buildDir: String): Boolean =
        systemFileSystem.exists("$buildDir/$SETTINGS_FILE".toPath())

    private fun issues(buildDir: String): Long? {
        val gradle = "cd ${buildDir.quoted()} && ./gradlew detekt --continue --no-daemon " +
            "--init-script ${initScript.quoted()}"
        if (gradle.exec().status != 0) {
            printLine("detekt: the run in $buildDir failed, the warnings are not counted")
            return null
        }
        val reports = "find ${buildDir.quoted()} -path '*/build/reports/detekt/*.sarif'".exec()
        return reports.output.lines()
            .filter { it.isNotBlank() }
            .sumOf { report -> countSarifResults(systemFileSystem.read(report.toPath()) { readUtf8() }) }
    }
}

internal fun countSarifResults(sarif: String): Long =
    (json.parseToJsonElement(sarif) as? JsonObject)
        ?.array("runs")
        ?.sumOf { run ->
            (run as? JsonObject)
                ?.array("results")
                .orEmpty()
                .count { result -> (result as? JsonObject)?.array("suppressions").isNullOrEmpty() }
                .toLong()
        }
        ?: 0L

private fun JsonObject.array(name: String): JsonArray? =
    this[name] as? JsonArray

private fun String.dir(relative: String): String =
    if (relative.isEmpty()) this else "$this/$relative"
