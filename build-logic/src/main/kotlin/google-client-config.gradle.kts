val localProperties = localProperties()

tasks.register<GenerateGoogleClientConfig>(
    "generateGoogleClientConfig",
) {
    description = "Generates the Google client ids from local.properties"
    iosClientId.set(localProperties.map { it.getProperty("google.clientId.ios", "") })
    desktopClientId.set(localProperties.map { it.getProperty("google.clientId.desktop", "") })
    desktopClientSecret.set(
        localProperties.map { it.getProperty("google.clientSecret.desktop", "") },
    )
    outputDirectory.set(layout.buildDirectory.dir("generated/googleClientConfig"))
}
