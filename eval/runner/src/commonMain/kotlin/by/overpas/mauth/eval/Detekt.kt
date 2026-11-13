package by.overpas.mauth.eval

import okio.Path.Companion.toPath

private const val INIT_SCRIPT_NAME = "detekt-init.gradle"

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
        val counts = KotlinChanges(worktree).filesByBuildDir(base).map { (buildDir, files) ->
            sarifReports(buildDir)
                ?.sumOf { sarif -> countSarifResults(sarif = sarif, files = files) }
        }
        return if (counts.any { it == null }) null else counts.sumOf { it ?: 0L }
    }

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
