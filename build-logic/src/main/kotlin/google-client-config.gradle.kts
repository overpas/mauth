import java.io.StringReader
import java.util.Properties

val localProperties = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orElse("")
    .map { text -> Properties().apply { load(StringReader(text)) } }

tasks.register<GenerateGoogleClientConfig>(
    "generateGoogleClientConfig",
) {
    description = "Generates the Google client ids from local.properties"
    packageName.set("by.overpas.mauth.core.google.signin.oauth")
    iosClientId.set(localProperties.map { it.getProperty("google.clientId.ios", "") })
    desktopClientId.set(localProperties.map { it.getProperty("google.clientId.desktop", "") })
    desktopClientSecret.set(
        localProperties.map { it.getProperty("google.clientSecret.desktop", "") },
    )
    outputDirectory.set(layout.buildDirectory.dir("generated/googleClientConfig"))
}
