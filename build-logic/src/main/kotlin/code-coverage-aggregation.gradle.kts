import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    id("org.jetbrains.kotlinx.kover")
}

val noTestCoverageModules = setOf("tags", "ui-test")
val noTestCoveragePaths = setOf(":core:ui-test:camera")

dependencies {
    subprojects
        .filter { it.buildFile.exists() }
        .filterNot { it.name in noTestCoverageModules }
        .filterNot { it.path in noTestCoveragePaths }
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
                    "by.overpas.mauth.core.db.RemovedOtpEntry",
                    "by.overpas.mauth.core.db.RemovedOtpEntry\$*",
                    "by.overpas.mauth.core.db.db.*",
                    "by.overpas.mauth.core.strings.Res",
                    "by.overpas.mauth.core.strings.Res\$*",
                    "by.overpas.mauth.core.strings.String0*",
                    "by.overpas.mauth.core.strings.*ResourceCollectors*",
                    "by.overpas.notes.core.db.NotesDatabase",
                    "by.overpas.notes.core.db.NotesDatabase\$*",
                    "by.overpas.notes.core.db.NoteEntriesQueries",
                    "by.overpas.notes.core.db.NoteEntry",
                    "by.overpas.notes.core.db.NoteEntry\$*",
                    "by.overpas.notes.core.db.db.*",
                    "by.overpas.notes.core.strings.Res",
                    "by.overpas.notes.core.strings.Res\$*",
                    "by.overpas.notes.core.strings.String0*",
                    "by.overpas.notes.core.strings.*ResourceCollectors*",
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
