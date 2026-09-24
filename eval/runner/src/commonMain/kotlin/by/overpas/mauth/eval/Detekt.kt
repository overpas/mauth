package by.overpas.mauth.eval

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import okio.Path.Companion.toPath

private const val HEAD = "HEAD"
private const val SETTINGS_FILE = "settings.gradle.kts"
private const val DETEKT_WORKTREE_PREFIX = "mauth-eval-detekt-"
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

    private val headIssuesByBuild = mutableMapOf<String, Long?>()

    private val headMutex = Mutex()

    init {
        "mkdir -p ${logDir.quoted()}".execOrThrow()
        systemFileSystem.write(initScript.toPath()) { writeUtf8(INIT_SCRIPT) }
    }

    fun addedIssues(branch: String): Long? {
        val counts = changedBuilds(branch).map { build ->
            val branchIssues = issues(treeish = branch, build = build, label = branch)
            val headIssues = headIssues(build)
            if (branchIssues == null || headIssues == null) null else branchIssues - headIssues
        }
        return if (counts.any { it == null }) null else counts.sumOf { it ?: 0L }
    }

    private fun headIssues(build: String): Long? = runBlocking {
        headMutex.withLock {
            headIssuesByBuild.getOrPut(build) {
                if (hasSettings(HEAD, build)) issues(treeish = HEAD, build = build, label = HEAD) else 0L
            }
        }
    }

    private fun changedBuilds(branch: String): Set<String> {
        val result = "git -C ${project.quoted()} diff --name-only HEAD...$branch".exec()
        if (result.status != 0) return emptySet()
        return result.output.lines()
            .filter { path -> KOTLIN_EXTENSIONS.any(path::endsWith) }
            .mapNotNull { path -> buildOf(branch, path) }
            .toSet()
    }

    private fun buildOf(
        branch: String,
        path: String,
    ): String? = generateSequence(path.substringBeforeLast("/", "")) { dir ->
        if (dir.isEmpty()) null else dir.substringBeforeLast("/", "")
    }.firstOrNull { dir -> hasSettings(branch, dir) }

    private fun hasSettings(
        treeish: String,
        dir: String,
    ): Boolean = "git -C ${project.quoted()} cat-file -e $treeish:${dir.child(SETTINGS_FILE)}".exec().status == 0

    private fun issues(
        treeish: String,
        build: String,
        label: String,
    ): Long? {
        val worktree = "${project.parentDir()}/$DETEKT_WORKTREE_PREFIX${"$label-$build".replace('/', '_')}"
        "git -C ${project.quoted()} worktree add --detach ${worktree.quoted()} $treeish".exec()
        return try {
            detektIssues(build = build, buildDir = "$worktree/$build".removeSuffix("/"))
        } finally {
            "git -C ${project.quoted()} worktree remove --force ${worktree.quoted()}".exec()
        }
    }

    private fun detektIssues(
        build: String,
        buildDir: String,
    ): Long? {
        val localProperties = "$project/${build.child("local.properties")}"
        "[ -f ${localProperties.quoted()} ] && cp ${localProperties.quoted()} ${buildDir.quoted()}/".exec()
        val gradle = "cd ${buildDir.quoted()} && ./gradlew detekt --continue --no-daemon " +
            "--init-script ${initScript.quoted()}"
        if (gradle.exec().status != 0) {
            printLine("detekt: the run in ${build.ifEmpty { "." }} failed, the warnings are not counted")
            return null
        }
        val reports = "find ${buildDir.quoted()} -path '*/build/reports/detekt/*.sarif'".exec()
        return reports.output.lines()
            .filter { it.isNotBlank() }
            .sumOf { report -> countSarifResults(systemFileSystem.read(report.toPath()) { readUtf8() }) }
    }
}

internal fun countSarifResults(sarif: String): Long = (json.parseToJsonElement(sarif) as? JsonObject)
    ?.array("runs")
    ?.sumOf { run ->
        (run as? JsonObject)
            ?.array("results")
            .orEmpty()
            .count { result -> (result as? JsonObject)?.array("suppressions").isNullOrEmpty() }
            .toLong()
    }
    ?: 0L

private fun JsonObject.array(name: String): JsonArray? = this[name] as? JsonArray

private fun String.child(name: String): String = if (isEmpty()) name else "$this/$name"
