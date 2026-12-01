package by.overpas.mauth.feature.add.scan.di

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.add.scan.ScanNavigator

interface ScanFlowDependencies {

    val scanNavigator: ScanNavigator

    val accountResults: AccountResults
}
