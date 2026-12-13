val mirror = uri("https://maven-central.storage-download.googleapis.com/maven2/")

fun RepositoryHandler.useMavenCentralMirror() {
    withType<MavenArtifactRepository>().configureEach {
        if (url.host == "repo.maven.apache.org") {
            url = mirror
        }
    }
}

beforeSettings {
    pluginManagement.repositories.useMavenCentralMirror()
    dependencyResolutionManagement.repositories.useMavenCentralMirror()
}
