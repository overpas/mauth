import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.io.StringReader
import java.util.Properties

private const val LOWEST_MACOS_PACKAGE_VERSION = "1.0.0"

fun Project.appVersionName(): Provider<String> = providers
    .gradleProperty("app.version.name")
    .orElse(sharedVersion("MARKETING_VERSION"))

fun Project.appVersionCode(): Provider<Int> = providers
    .gradleProperty("app.version.code")
    .orElse(sharedVersion("CURRENT_PROJECT_VERSION"))
    .map(String::toInt)

fun Project.macOsPackageVersion(): Provider<String> = appVersionName()
    .map { version ->
        if (version.startsWith("0.")) LOWEST_MACOS_PACKAGE_VERSION else version
    }

private fun Project.sharedVersion(key: String): Provider<String> = providers
    .fileContents(rootProject.layout.projectDirectory.file("version.xcconfig"))
    .asText
    .map { text -> Properties().apply { load(StringReader(text)) }.getProperty(key) }
