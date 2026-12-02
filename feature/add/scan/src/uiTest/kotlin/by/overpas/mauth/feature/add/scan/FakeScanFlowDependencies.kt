package by.overpas.mauth.feature.add.scan

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.add.scan.di.ScanFlowDependencies

class FakeScanFlowDependencies(
    override val scanNavigator: ScanNavigator = FakeScanNavigator(),
    override val accountResults: AccountResults = FakeAccountResults(),
) : ScanFlowDependencies
