import com.android.build.api.variant.ApplicationAndroidComponentsExtension

val localProperties = localProperties()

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
            android.signingConfigs.getByName("debug")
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
