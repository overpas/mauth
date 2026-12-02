package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.add.importing.di.ImportFlowDependencies

class FakeImportFlowDependencies(
    override val importNavigator: ImportNavigator = FakeImportNavigator(),
    override val accountResults: AccountResults = FakeAccountResults(),
) : ImportFlowDependencies
