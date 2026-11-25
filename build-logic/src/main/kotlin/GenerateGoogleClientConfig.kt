import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class GenerateGoogleClientConfig : DefaultTask() {

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val iosClientId: Property<String>

    @get:Input
    abstract val desktopClientId: Property<String>

    @get:Input
    abstract val desktopClientSecret: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val directory = outputDirectory.get().asFile.resolve(packageName.get().replace('.', '/'))
        directory.mkdirs()
        directory.resolve("GoogleClientConfig.kt").writeText(
            """
                package ${packageName.get()}

                internal object GoogleClientConfig {

                    const val IOS_CLIENT_ID = "${iosClientId.get()}"

                    const val DESKTOP_CLIENT_ID = "${desktopClientId.get()}"

                    const val DESKTOP_CLIENT_SECRET = "${desktopClientSecret.get()}"
                }
            """.trimIndent() + "\n",
        )
    }
}
