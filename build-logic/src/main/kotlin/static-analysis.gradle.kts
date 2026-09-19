import dev.detekt.gradle.Detekt
import org.gradle.accessors.dm.LibrariesForLibs

plugins {
    id("dev.detekt")
}

val libs = the<LibrariesForLibs>()

detekt {
    parallel = true
    buildUponDefaultConfig = true
    basePath = rootProject.layout.projectDirectory
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    source.setFrom(layout.projectDirectory.dir("src"))
}

dependencies {
    detektPlugins(libs.detekt.compose.rules)
}

tasks.withType<Detekt>().configureEach {
    reports {
        html.required = true
        markdown.required = true
        sarif.required = false
        checkstyle.required = false
    }
}
