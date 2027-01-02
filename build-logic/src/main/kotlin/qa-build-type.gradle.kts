import com.android.build.api.variant.ApplicationAndroidComponentsExtension

val localProperties = localProperties()

pluginManager.withPlugin("com.android.application") {
    extensions.getByType<ApplicationAndroidComponentsExtension>().finalizeDsl { android ->
        val qaSigningConfig = createSigningConfig(android, "qa", localProperties.get())
            ?: android.signingConfigs.getByName("debug")

        android.buildTypes.create("qa") {
            initWith(android.buildTypes.getByName("release"))
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            matchingFallbacks += "release"
            signingConfig = qaSigningConfig
        }
    }
}
