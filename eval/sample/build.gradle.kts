import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.multiplatform.library) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.sqldelight) apply false
    alias(mauthLibs.plugins.detekt) apply false
}

val detektConfigDir = rootProject.layout.projectDirectory.dir("../../config/detekt")
val detektComposeRules = mauthLibs.detekt.compose.rules
val detektKtlintWrapper = mauthLibs.detekt.ktlint.wrapper

subprojects {
    apply(plugin = "dev.detekt")

    configure<DetektExtension> {
        parallel = true
        buildUponDefaultConfig = true
        basePath = rootProject.layout.projectDirectory
        config.setFrom(detektConfigDir.file("detekt.yml"))
        source.setFrom(layout.projectDirectory.dir("src"))
    }

    dependencies {
        "detektPlugins"(detektComposeRules)
        "detektPlugins"(detektKtlintWrapper)
        "detektPlugins"("by.overpas.mauth:detekt-rules")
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
}
