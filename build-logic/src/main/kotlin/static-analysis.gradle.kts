import dev.detekt.gradle.Detekt
import org.gradle.accessors.dm.LibrariesForLibs

plugins {
    id("dev.detekt")
}

val libs = the<LibrariesForLibs>()
val detektConfigDir = providers.gradleProperty("detekt.config.dir")
    .map { rootProject.layout.projectDirectory.dir(it) }
    .getOrElse(rootProject.layout.projectDirectory.dir("config/detekt"))

detekt {
    parallel = true
    buildUponDefaultConfig = true
    basePath = rootProject.layout.projectDirectory
    config.setFrom(detektConfigDir.file("detekt.yml"))
    source.setFrom(layout.projectDirectory.dir("src"), layout.projectDirectory.file("build.gradle.kts"))
}

dependencies {
    detektPlugins(findProject(":detekt-rules") ?: "by.overpas.mauth:detekt-rules")

    detektPlugins(libs.detekt.compose.rules)
    detektPlugins(libs.detekt.ktlint.wrapper)
}

tasks.withType<Detekt>().configureEach {
    autoCorrect = true
    reports {
        html.required = true
        markdown.required = true
        sarif.required = false
        checkstyle.required = false
    }
}

val typeResolutionTasks = tasks.withType<Detekt>().matching {
    it.name != "detekt" && !it.name.endsWith("SourceSet")
}

typeResolutionTasks.configureEach {
    val buildDir = layout.buildDirectory.get().asFile
    autoCorrect = false
    buildUponDefaultConfig = false
    config.setFrom(detektConfigDir.file("detekt-type-resolution.yml"))
    exclude { it.file.startsWith(buildDir) }
}

tasks.named("detekt") {
    dependsOn(typeResolutionTasks)
}
