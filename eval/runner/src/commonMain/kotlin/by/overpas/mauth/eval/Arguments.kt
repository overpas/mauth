package by.overpas.mauth.eval

import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

private const val WRITE_BASELINE_FLAG = "--write-baseline"
private const val KEEP_BRANCHES_FLAG = "--keep-branches"
private const val DEFAULT_OUTPUT_DIR = "build/eval"
private const val SINGLE_REPETITION = 1
private const val DEFAULT_BASELINE_FILE = "baseline.csv"

private val json = Json

internal data class Arguments(
    val project: String,
    val caseId: String?,
    val reps: Int,
    val outputDir: String,
    val baselineFile: String,
    val isBaselineUpdate: Boolean,
    val areBranchesKept: Boolean,
    val selectedCases: List<Case>,
)

internal fun Array<String>.toArgumentsOrNull(): Arguments? =
    try {
        toArguments()
    } catch (exception: UsageException) {
        printLine(exception.message.orEmpty())
        null
    }

private fun Array<String>.toArguments(): Arguments {
    val workingDir = "pwd".execOrThrow()
    val project = option("project")?.toAbsolutePath(workingDir) ?: usageError()
    val goldenSet = option("golden-set")?.toAbsolutePath(workingDir) ?: usageError()
    val caseId = option("case")
    val reps = if (caseId == null) {
        option("repetitions")?.toIntOrNull()?.takeIf { it > 0 } ?: usageError()
    } else {
        SINGLE_REPETITION
    }
    val outputDir = (option("output") ?: "$project/$DEFAULT_OUTPUT_DIR")
        .toAbsolutePath(workingDir)
    val cases: List<Case> = systemFileSystem
        .read(goldenSet.toPath()) {
            readUtf8()
        }
        .let(json::decodeFromString)
    return Arguments(
        project = project,
        caseId = caseId,
        reps = reps,
        outputDir = outputDir,
        baselineFile = (option("baseline") ?: "$outputDir/$DEFAULT_BASELINE_FILE").toAbsolutePath(workingDir),
        isBaselineUpdate = caseId == null && WRITE_BASELINE_FLAG in toSet(),
        areBranchesKept = KEEP_BRANCHES_FLAG in toSet(),
        selectedCases = caseId
            ?.let { id -> cases.filter { it.id == id }.ifEmpty { unknownCaseError(id, cases) } }
            ?: cases,
    )
}
