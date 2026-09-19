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
    detektPlugins(libs.detekt.ktlint.wrapper)
}

tasks.register<Detekt>("detektFormat") {
    description = "Rewrites the sources with the auto-correctable detekt rules."
    group = "formatting"
    source(layout.projectDirectory.dir("src"))
    setIncludes(listOf("**/*.kt", "**/*.kts"))
    setExcludes(listOf("build/"))
    autoCorrect = true
    ignoreFailures = true
}

tasks.withType<Detekt>().configureEach {
    reports {
        html.required = true
        markdown.required = true
        sarif.required = false
        checkstyle.required = false
    }
}
