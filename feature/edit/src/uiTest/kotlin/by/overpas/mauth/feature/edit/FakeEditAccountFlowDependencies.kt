package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.edit.di.EditAccountFlowDependencies

class FakeEditAccountFlowDependencies(
    override val editAccountNavigator: EditAccountNavigator = FakeEditAccountNavigator(),
    override val accountResults: AccountResults = FakeAccountResults(),
) : EditAccountFlowDependencies
