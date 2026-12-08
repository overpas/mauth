import com.android.build.api.dsl.ApplicationExtension
import java.io.StringReader
import java.util.Properties

val localProperties = Properties().apply {
    val file = rootProject.layout.projectDirectory.file("local.properties").asFile
    if (file.exists()) {
        load(StringReader(file.readText()))
    }
}

pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension> {
        val storeFile = localProperties.getProperty("qa.storeFile")
        val storePassword = localProperties.getProperty("qa.storePassword")
        val keyAlias = localProperties.getProperty("qa.keyAlias")
        val keyPassword = localProperties.getProperty("qa.keyPassword")
        val isSigned = listOf(storeFile, storePassword, keyAlias, keyPassword).all { it != null }

        if (isSigned) {
            signingConfigs.create("qa") {
                this.storeFile = file(storeFile)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }

        buildTypes.create("qa") {
            initWith(buildTypes.getByName("release"))
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            matchingFallbacks += "release"
            if (isSigned) {
                signingConfig = signingConfigs.getByName("qa")
            }
        }
    }
}
