import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import java.io.StringReader
import java.util.Properties

val localProperties = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orElse("")
    .map { text -> Properties().apply { load(StringReader(text)) } }

pluginManager.withPlugin("com.android.application") {
    extensions.getByType<ApplicationAndroidComponentsExtension>().finalizeDsl { android ->
        val properties = localProperties.get()
        val storeFile = properties.getProperty("qa.storeFile")
        val storePassword = properties.getProperty("qa.storePassword")
        val keyAlias = properties.getProperty("qa.keyAlias")
        val keyPassword = properties.getProperty("qa.keyPassword")
        val qaSigningConfig = if (
            storeFile != null && storePassword != null && keyAlias != null && keyPassword != null
        ) {
            android.signingConfigs.create("qa") {
                this.storeFile = file(storeFile)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        } else {
            null
        }

        android.buildTypes.create("qa") {
            initWith(android.buildTypes.getByName("release"))
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            matchingFallbacks += "release"
            signingConfig = qaSigningConfig
        }
    }
}
