package by.overpas.mauth.feature.export

import by.overpas.mauth.feature.export.di.ExportRootDependencies

class FakeExportRootDependencies(
    override val exportNavigator: ExportNavigator = FakeExportNavigator(),
) : ExportRootDependencies
