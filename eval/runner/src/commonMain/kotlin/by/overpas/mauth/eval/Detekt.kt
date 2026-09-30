package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import okio.Path.Companion.toPath

private const val WRAPPER_FILE = "gradlew"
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

internal class Detekt(logDir: String) {

    private val initScript = "$logDir/$INIT_SCRIPT_NAME"

    init {
        "mkdir -p ${logDir.quoted()}".execOrThrow()
        systemFileSystem.write(initScript.toPath()) { writeUtf8(INIT_SCRIPT) }
    }

    fun issues(
        worktree: String,
        base: String,
    ): Long? {
        val counts = changedFilesByBuild(worktree, base).map { (build, files) ->
            sarifReports(worktree.dir(build))?.sumOf { sarif -> countSarifResults(sarif = sarif, files = files) }
        }
        return if (counts.any { it == null }) null else counts.sumOf { it ?: 0L }
    }

    private fun changedFilesByBuild(
        worktree: String,
        base: String,
    ): Map<String, Set<String>> {
        val result = "git -C ${worktree.quoted()} diff --name-only $base HEAD".exec()
        if (result.status != 0) return emptyMap()
        return result.output.lines()
            .filter { path -> KOTLIN_EXTENSIONS.any(path::endsWith) }
            .mapNotNull { path -> buildOf(worktree, path)?.let { build -> build to path.relativeTo(build) } }
            .groupBy(keySelector = { it.first }, valueTransform = { it.second })
            .mapValues { (_, files) -> files.toSet() }
    }

    private fun buildOf(
        worktree: String,
        path: String,
    ): String? =
        generateSequence(path.substringBeforeLast("/", "")) { dir ->
            if (dir.isEmpty()) null else dir.substringBeforeLast("/", "")
        }.firstOrNull { dir -> hasWrapper(worktree.dir(dir)) }

    private fun hasWrapper(buildDir: String): Boolean =
        systemFileSystem.exists("$buildDir/$WRAPPER_FILE".toPath())

    private fun sarifReports(buildDir: String): List<String>? {
        val gradle = "cd ${buildDir.quoted()} && ./gradlew detekt --continue --no-daemon " +
            "--init-script ${initScript.quoted()}"
        if (gradle.exec().status != 0) {
            printLine("detekt: the run in $buildDir failed, the warnings are not counted")
            return null
        }
        val reports = "find ${buildDir.quoted()} -path '*/build/reports/detekt/*.sarif'".exec()
        return reports.output.lines()
            .filter { it.isNotBlank() }
            .map { report -> systemFileSystem.read(report.toPath()) { readUtf8() } }
    }
}

internal fun countSarifResults(
    sarif: String,
    files: Set<String>,
): Long =
    json.parseToJsonElement(sarif).objectOrNull
        ?.array("runs")
        ?.sumOf { run ->
            run.objectOrNull
                ?.array("results")
                .orEmpty()
                .mapNotNull { it.objectOrNull }
                .count { result -> result.array("suppressions").isNullOrEmpty() && result.uri() in files }
                .toLong()
        }
        ?: 0L

private fun JsonObject.uri(): String? =
    array("locations")
        ?.firstOrNull()
        .objectOrNull
        ?.get("physicalLocation")
        .objectOrNull
        ?.get("artifactLocation")
        .objectOrNull
        ?.get("uri")
        .primitiveOrNull
        ?.contentOrNull

private fun JsonObject.array(name: String): JsonArray? =
    this[name].arrayOrNull

private fun String.dir(relative: String): String =
    if (relative.isEmpty()) this else "$this/$relative"

private fun String.relativeTo(build: String): String =
    if (build.isEmpty()) this else removePrefix("$build/")
