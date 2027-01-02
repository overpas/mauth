import com.android.build.api.variant.ApplicationAndroidComponentsExtension

val localProperties = localProperties()

pluginManager.withPlugin("com.android.application") {
    extensions.getByType<ApplicationAndroidComponentsExtension>().finalizeDsl { android ->
        android.buildTypes.getByName("release").signingConfig =
            createSigningConfig(android, "release", localProperties.get())
    }
}
