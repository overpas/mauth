package by.overpas.mauth.feature.export

import by.overpas.mauth.feature.export.di.ExportFlowDependencies

class FakeExportFlowDependencies(
    override val exportNavigator: ExportNavigator = FakeExportNavigator(),
) : ExportFlowDependencies
