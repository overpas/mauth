import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    id("org.jetbrains.kotlinx.kover")
}

val noTestCoverageModules = setOf("tags", "ui-test")

dependencies {
    subprojects
        .filter { it.buildFile.exists() }
        .filterNot { it.name in noTestCoverageModules }
        .forEach { kover(it) }
}

kover {
    reports {
        filters {
            excludes {
                androidGeneratedClasses()
                packages("*.di")
                classes(
                    "by.overpas.mauth.core.db.OtpEntriesDatabase",
                    "by.overpas.mauth.core.db.OtpEntriesDatabase\$*",
                    "by.overpas.mauth.core.db.OtpEntriesQueries",
                    "by.overpas.mauth.core.db.OtpEntry",
                    "by.overpas.mauth.core.db.OtpEntry\$*",
                    "by.overpas.mauth.core.db.db.*",
                    "by.overpas.mauth.core.strings.Res",
                    "by.overpas.mauth.core.strings.Res\$*",
                    "by.overpas.mauth.core.strings.String0*",
                    "by.overpas.mauth.core.strings.*ResourceCollectors*",
                    "*.ComposableSingletons\$*",
                    "*.Preview*Component",
                    "*.generated.resources.*",
                    "*\$MetroFactory",
                    "*\$MetroFactory\$*",
                    "*\$MetroContribution*",
                    "*\$BindsMirror",
                    "*\$DefaultImpls",
                )
            }
        }
        total {
            html {
                title = "mauth coverage"
            }
            verify {
                rule {
                    minBound(80, CoverageUnit.LINE)
                }
            }
        }
    }
}
