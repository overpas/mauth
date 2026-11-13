package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.di.ImportRootDependencies

class FakeImportRootDependencies(
    override val importNavigator: ImportNavigator = FakeImportNavigator(),
) : ImportRootDependencies
